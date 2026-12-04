package com.enspd.soutenances.auth.domain;

import com.enspd.soutenances.auth.api.AuthDtos;
import com.enspd.soutenances.auth.infra.JetonReinitialisationRepository;
import com.enspd.soutenances.auth.infra.RefreshTokenRepository;
import com.enspd.soutenances.common.domain.BusinessRuleException;
import com.enspd.soutenances.utilisateur.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class AuthService {
    private final UtilisateurService utilisateurService;
    private final RefreshTokenRepository refreshTokens;
    private final JetonReinitialisationRepository jetons;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;

    public AuthService(UtilisateurService utilisateurService, RefreshTokenRepository refreshTokens, JetonReinitialisationRepository jetons,
                       PasswordEncoder passwordEncoder, JwtService jwtService, EmailService emailService) {
        this.utilisateurService = utilisateurService;
        this.refreshTokens = refreshTokens;
        this.jetons = jetons;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
    }

    public AuthDtos.ConnexionReponse connexion(AuthDtos.ConnexionRequest request) {
        Utilisateur utilisateur = utilisateurService.trouverParEmail(request.email()).orElse(null);
        if (utilisateur == null || utilisateur.estVerrouille() ||
                !passwordEncoder.matches(request.motDePasse(), utilisateur.getMotDePasseHash())) {
            if (utilisateur != null) utilisateur.enregistrerEchec();
            throw new BusinessRuleException("IDENTIFIANTS_INVALIDES", "Email ou mot de passe incorrect", HttpStatus.UNAUTHORIZED);
        }
        if (utilisateur.getStatut() != StatutCompte.ACTIF) {
            throw new BusinessRuleException("COMPTE_NON_ACTIF", "Votre compte n'est pas actif", HttpStatus.UNAUTHORIZED);
        }
        utilisateur.reinitialiserEchecs();
        return connexionReponse(utilisateur);
    }

    public AuthDtos.ConnexionReponse connexionReponse(Utilisateur utilisateur) {
        return new AuthDtos.ConnexionReponse(jwtService.generer(utilisateur), 900,
                new AuthDtos.UtilisateurReponse(utilisateur.getId(), utilisateur.getNom(), utilisateur.getPrenom(),
                        utilisateur.getEmail(), utilisateur.getRoles()));
    }

    public String creerRefreshToken(Utilisateur utilisateur) {
        String opaque = UUID.randomUUID().toString();
        refreshTokens.save(new RefreshToken(utilisateur, HashUtil.sha256(opaque), Instant.now().plusSeconds(604800)));
        return opaque;
    }

    public AuthDtos.ConnexionReponse rafraichir(String refreshOpaque) {
        if (refreshOpaque == null || refreshOpaque.isBlank()) {
            throw new BusinessRuleException("REFRESH_TOKEN_INVALIDE", "Session invalide", HttpStatus.UNAUTHORIZED);
        }
        RefreshToken ancien = refreshTokens.findByTokenHash(HashUtil.sha256(refreshOpaque))
                .orElseThrow(() -> new BusinessRuleException("REFRESH_TOKEN_INVALIDE", "Session invalide", HttpStatus.UNAUTHORIZED));
        if (ancien.estRevoque() || ancien.getExpireLe().isBefore(Instant.now())) {
            throw new BusinessRuleException("REFRESH_TOKEN_INVALIDE", "Session invalide", HttpStatus.UNAUTHORIZED);
        }
        ancien.revoquer();
        Utilisateur utilisateur = anciensUtilisateurActif(ancien.getUtilisateur());
        return connexionReponse(utilisateur);
    }

    public String nouveauRefreshApresRotation(Utilisateur utilisateur) {
        return creerRefreshToken(utilisateur);
    }

    private Utilisateur anciensUtilisateurActif(Utilisateur utilisateur) {
        if (utilisateur.getStatut() != StatutCompte.ACTIF) {
            throw new BusinessRuleException("COMPTE_NON_ACTIF", "Votre compte n'est pas actif", HttpStatus.UNAUTHORIZED);
        }
        return utilisateur;
    }

    public void deconnexion(String refreshOpaque) {
        if (refreshOpaque == null) return;
        refreshTokens.findByTokenHash(HashUtil.sha256(refreshOpaque)).ifPresent(RefreshToken::revoquer);
    }

    public AuthDtos.ConnexionReponse inscription(AuthDtos.InscriptionRequest request) {
        if (utilisateurService.trouverParEmail(request.email()).isPresent() || utilisateurService.matriculeExiste(request.matricule())) {
            throw new BusinessRuleException("UTILISATEUR_EXISTANT", "Un compte existe déjà avec ces informations", HttpStatus.CONFLICT);
        }
        if (request.motDePasse().length() < 8) {
            throw new BusinessRuleException("MOT_DE_PASSE_INVALIDE", "Le mot de passe doit contenir au moins 8 caractères", HttpStatus.BAD_REQUEST);
        }
        Etudiant etudiant = new Etudiant();
        etudiant.initialiser(request.nom(), request.prenom(), request.email(), null,
                passwordEncoder.encode(request.motDePasse()), StatutCompte.EN_ATTENTE,
                Set.of(RoleUtilisateur.ETUDIANT));
        etudiant.initialiserEtudiant(request.matricule(), request.filiere(), "À préciser");
        utilisateurService.sauvegarderEtudiant(etudiant);
        return connexionReponse(etudiant);
    }

    public void motDePasseOublie(String email) {
        utilisateurService.trouverParEmail(email).ifPresent(utilisateur -> {
            String opaque = UUID.randomUUID().toString();
            jetons.save(new JetonReinitialisation(utilisateur, HashUtil.sha256(opaque), Instant.now().plusSeconds(1800)));
            emailService.envoyerLienReinitialisation(email, "http://localhost:5173/reinitialisation?jeton=" + opaque);
        });
    }

    public void reinitialiser(String jeton, String motDePasse) {
        if (motDePasse == null || motDePasse.length() < 8) {
            throw new BusinessRuleException("MOT_DE_PASSE_INVALIDE", "Le mot de passe doit contenir au moins 8 caractères", HttpStatus.UNPROCESSABLE_ENTITY);
        }
        JetonReinitialisation enregistrement = jetons.findByTokenHash(HashUtil.sha256(jeton))
                .orElseThrow(() -> new BusinessRuleException("JETON_REINITIALISATION_INVALIDE", "Jeton invalide ou expiré", HttpStatus.UNPROCESSABLE_ENTITY));
        if (enregistrement.estUtilise() || enregistrement.getExpireLe().isBefore(Instant.now())) {
            throw new BusinessRuleException("JETON_REINITIALISATION_INVALIDE", "Jeton invalide ou expiré", HttpStatus.UNPROCESSABLE_ENTITY);
        }
        enregistrement.getUtilisateur().changerMotDePasse(passwordEncoder.encode(motDePasse));
        enregistrement.utiliser();
    }
}
