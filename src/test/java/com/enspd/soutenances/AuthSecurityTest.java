package com.enspd.soutenances;

import com.enspd.soutenances.auth.api.AuthDtos;
import com.enspd.soutenances.auth.domain.*;
import com.enspd.soutenances.auth.infra.JetonReinitialisationRepository;
import com.enspd.soutenances.auth.infra.RefreshTokenRepository;
import com.enspd.soutenances.common.domain.BusinessRuleException;
import com.enspd.soutenances.utilisateur.api.UtilisateurController;
import com.enspd.soutenances.utilisateur.domain.*;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthSecurityTest {

    @Test
    void verrouilleApresCinqEchecsPuisReinitialise() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        Etudiant etudiant = new Etudiant();
        etudiant.initialiser("Test", "Étudiant", "etudiant@enspd.cm", null,
                encoder.encode("MotDePasse1"), StatutCompte.ACTIF, java.util.Set.of(RoleUtilisateur.ETUDIANT));

        UtilisateurService utilisateurService = mock(UtilisateurService.class);
        RefreshTokenRepository refreshRepo = mock(RefreshTokenRepository.class);
        JetonReinitialisationRepository resetRepo = mock(JetonReinitialisationRepository.class);
        EmailService email = mock(EmailService.class);
        JwtService jwt = new JwtService("0123456789abcdef0123456789abcdef");

        when(utilisateurService.trouverParEmail("etudiant@enspd.cm")).thenReturn(Optional.of(etudiant));
        AuthService service = new AuthService(utilisateurService, refreshRepo, resetRepo, encoder, jwt, email);

        for (int i = 0; i < 5; i++) {
            assertThrows(BusinessRuleException.class,
                    () -> service.connexion(new AuthDtos.ConnexionRequest("etudiant@enspd.cm", "mauvais")));
        }
        assertTrue(etudiant.estVerrouille());

        assertThrows(BusinessRuleException.class,
                () -> service.connexion(new AuthDtos.ConnexionRequest("etudiant@enspd.cm", "MotDePasse1")));
    }

    @Test
    void compteEnAttenteRefuseConnexion() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        Etudiant etudiant = new Etudiant();
        etudiant.initialiser("Test", "Étudiant", "attente@enspd.cm", null,
                encoder.encode("MotDePasse1"), StatutCompte.EN_ATTENTE, java.util.Set.of(RoleUtilisateur.ETUDIANT));

        UtilisateurService utilisateurService = mock(UtilisateurService.class);
        when(utilisateurService.trouverParEmail("attente@enspd.cm")).thenReturn(Optional.of(etudiant));
        AuthService service = new AuthService(utilisateurService, mock(RefreshTokenRepository.class),
                mock(JetonReinitialisationRepository.class), encoder,
                new JwtService("0123456789abcdef0123456789abcdef"), mock(EmailService.class));

        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> service.connexion(new AuthDtos.ConnexionRequest("attente@enspd.cm", "MotDePasse1")));
        assertEquals("COMPTE_NON_ACTIF", exception.getCode());
    }

    @Test
    void refreshRevoqueApresPremiereRotation() {
        UtilisateurService utilisateurService = mock(UtilisateurService.class);
        RefreshTokenRepository refreshRepo = mock(RefreshTokenRepository.class);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        Etudiant etudiant = new Etudiant();
        etudiant.initialiser("Test", "Étudiant", "rotation@enspd.cm", null,
                encoder.encode("MotDePasse1"), StatutCompte.ACTIF, java.util.Set.of(RoleUtilisateur.ETUDIANT));

        String opaque = java.util.UUID.randomUUID().toString();
        RefreshToken ancien = new RefreshToken(etudiant, HashUtil.sha256(opaque), Instant.now().plusSeconds(3600));
        when(refreshRepo.findByTokenHash(HashUtil.sha256(opaque))).thenReturn(Optional.of(ancien));

        AuthService service = new AuthService(utilisateurService, refreshRepo,
                mock(JetonReinitialisationRepository.class), encoder,
                new JwtService("0123456789abcdef0123456789abcdef"), mock(EmailService.class));

        assertNotNull(service.rafraichir(opaque));
        assertThrows(BusinessRuleException.class, () -> service.rafraichir(opaque));
    }

    @Test
    void jetonExpirationEtReutilisationRefusees() {
        JetonReinitialisationRepository resetRepo = mock(JetonReinitialisationRepository.class);
        UtilisateurService utilisateurService = mock(UtilisateurService.class);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        Etudiant etudiant = new Etudiant();
        etudiant.initialiser("Test", "Étudiant", "reset@enspd.cm", null,
                encoder.encode("AncienMot1"), StatutCompte.ACTIF, java.util.Set.of(RoleUtilisateur.ETUDIANT));

        String jeton = "jeton-test";
        JetonReinitialisation expire = new JetonReinitialisation(etudiant, HashUtil.sha256(jeton), Instant.now().minusSeconds(60));
        when(resetRepo.findByTokenHash(HashUtil.sha256(jeton))).thenReturn(Optional.of(expire));

        AuthService service = new AuthService(utilisateurService, mock(RefreshTokenRepository.class), resetRepo,
                encoder, new JwtService("0123456789abcdef0123456789abcdef"), mock(EmailService.class));

        assertThrows(BusinessRuleException.class, () -> service.reinitialiser(jeton, "NouveauMot1"));

        String reutilisable = "jeton-reutilisable";
        JetonReinitialisation reset = new JetonReinitialisation(etudiant, HashUtil.sha256(reutilisable), Instant.now().plusSeconds(1800));
        when(resetRepo.findByTokenHash(HashUtil.sha256(reutilisable))).thenReturn(Optional.of(reset));
        service.reinitialiser(reutilisable, "NouveauMot1");
        assertThrows(BusinessRuleException.class, () -> service.reinitialiser(reutilisable, "EncoreMot1"));
    }

    @Test
    void jwtExpireEstDetecte() {
        JwtService jwt = new JwtService("0123456789abcdef0123456789abcdef");
        String expire = Jwts.builder()
                .subject("1")
                .expiration(Date.from(Instant.now().minusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256)
                .compact();
        assertFalse(jwt.estValide(expire));
    }

    @Test
    void matricesDesRolesDesRoutesAdministration() throws Exception {
        Method activation = UtilisateurController.class.getMethod("activer", Long.class);
        assertTrue(activation.getAnnotation(PreAuthorize.class).value().contains("SECRETAIRE"));

        Method enseignants = UtilisateurController.class.getMethod("enseignants");
        assertTrue(enseignants.getAnnotation(PreAuthorize.class).value().contains("ETUDIANT"));

        Method utilisateurs = UtilisateurController.class.getMethod("rechercher", String.class, String.class, String.class);
        assertTrue(utilisateurs.getAnnotation(PreAuthorize.class).value().contains("ADMINISTRATEUR"));
    }
}
