package com.enspd.soutenances.utilisateur.domain;

import com.enspd.soutenances.common.domain.BusinessRuleException;
import com.enspd.soutenances.utilisateur.api.UtilisateurDtos;
import com.enspd.soutenances.utilisateur.infra.EnseignantRepository;
import com.enspd.soutenances.utilisateur.infra.EtudiantRepository;
import com.enspd.soutenances.utilisateur.infra.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@Transactional
public class UtilisateurService {
    private final UtilisateurRepository utilisateurs;
    private final EnseignantRepository enseignants;
    private final EtudiantRepository etudiants;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository utilisateurs, EnseignantRepository enseignants,
                              EtudiantRepository etudiants, PasswordEncoder passwordEncoder) {
        this.utilisateurs = utilisateurs;
        this.enseignants = enseignants;
        this.etudiants = etudiants;
        this.passwordEncoder = passwordEncoder;
    }

    public java.util.Optional<Utilisateur> trouverOptionnel(Long id) { return utilisateurs.findById(id); }
    public java.util.Optional<Utilisateur> trouverParEmail(String email) { return utilisateurs.findByEmail(email); }
    public boolean matriculeExiste(String matricule) { return etudiants.findByMatricule(matricule).isPresent(); }
    public Etudiant sauvegarderEtudiant(Etudiant etudiant) { return etudiants.save(etudiant); }

    public Utilisateur trouver(Long id) {
        return utilisateurs.findById(id).orElseThrow(() ->
                new BusinessRuleException("UTILISATEUR_INTROUVABLE", "Utilisateur introuvable", HttpStatus.NOT_FOUND));
    }

    public UtilisateurDtos.ProfilReponse profil(Utilisateur utilisateur) {
        return new UtilisateurDtos.ProfilReponse(utilisateur.getId(), utilisateur.getNom(), utilisateur.getPrenom(),
                utilisateur.getEmail(), utilisateur.getTelephone(), utilisateur.getRoles(), utilisateur.getStatut());
    }

    public UtilisateurDtos.ProfilReponse modifierProfil(Utilisateur utilisateur, UtilisateurDtos.ModifierProfilRequest request) {
        utilisateurs.findByEmail(request.email()).ifPresent(existant -> {
            if (!existant.getId().equals(utilisateur.getId())) throw new BusinessRuleException("EMAIL_EXISTANT", "Cette adresse email est déjà utilisée", HttpStatus.CONFLICT);
        });
        utilisateur.modifierProfil(request.telephone(), request.email());
        return profil(utilisateur);
    }

    public void modifierMotDePasse(Utilisateur utilisateur, UtilisateurDtos.ModifierMotPasseRequest request) {
        if (!passwordEncoder.matches(request.actuel(), utilisateur.getMotDePasseHash())) throw new BusinessRuleException("MOT_DE_PASSE_ACTUEL_INVALIDE", "Mot de passe actuel incorrect", HttpStatus.UNPROCESSABLE_ENTITY);
        if (request.nouveau() == null || request.nouveau().length() < 8) throw new BusinessRuleException("MOT_DE_PASSE_INVALIDE", "Le mot de passe doit contenir au moins 8 caractères", HttpStatus.UNPROCESSABLE_ENTITY);
        utilisateur.changerMotDePasse(passwordEncoder.encode(request.nouveau()));
    }

    public UtilisateurDtos.ActiverReponse activer(Long id) { Utilisateur utilisateur=trouver(id); utilisateur.activer(); return new UtilisateurDtos.ActiverReponse(id,utilisateur.getStatut()); }
    public UtilisateurDtos.ProfilReponse remplacerRoles(Long id, UtilisateurDtos.RolesRequest request) { Utilisateur utilisateur=trouver(id); if(request.roles()==null||request.roles().isEmpty()) throw new BusinessRuleException("ROLES_REQUIS","Au moins un rôle est requis",HttpStatus.UNPROCESSABLE_ENTITY); utilisateur.remplacerRoles(request.roles()); return profil(utilisateur); }
    public UtilisateurDtos.ProfilReponse changerStatut(Long id, UtilisateurDtos.StatutRequest request) { Utilisateur utilisateur=trouver(id); utilisateur.mettreStatut(request.statut()); return profil(utilisateur); }

    public UtilisateurDtos.ProfilReponse creer(UtilisateurDtos.CreerUtilisateurRequest request) {
        if (utilisateurs.findByEmail(request.email()).isPresent()) throw new BusinessRuleException("EMAIL_EXISTANT","Cette adresse email est déjà utilisée",HttpStatus.CONFLICT);
        if(request.motDePasse()==null||request.motDePasse().length()<8) throw new BusinessRuleException("MOT_DE_PASSE_INVALIDE","Le mot de passe doit contenir au moins 8 caractères",HttpStatus.UNPROCESSABLE_ENTITY);
        Set<RoleUtilisateur> roles=request.roles()==null||request.roles().isEmpty()?Set.of(RoleUtilisateur.ENCADREUR):request.roles();
        if(roles.contains(RoleUtilisateur.ETUDIANT)) throw new BusinessRuleException("CREATION_ETUDIANT_PAR_ENDPOINT_INVALIDE","Utilisez l’inscription publique pour créer un étudiant",HttpStatus.UNPROCESSABLE_ENTITY);
        Enseignant enseignant=new Enseignant(); enseignant.initialiser(request.nom(),request.prenom(),request.email(),request.telephone(),passwordEncoder.encode(request.motDePasse()),request.statut()==null?StatutCompte.ACTIF:request.statut(),roles); enseignant.initialiserEnseignant(null,null);
        enseignants.save(enseignant); return profil(enseignant);
    }

    public List<UtilisateurDtos.ProfilReponse> rechercher(String role,String statut,String q) {
        return utilisateurs.findAll().stream()
                .filter(u->role==null||role.isBlank()||u.getRoles().stream().anyMatch(r->r.name().equalsIgnoreCase(role)))
                .filter(u->statut==null||statut.isBlank()||u.getStatut().name().equalsIgnoreCase(statut))
                .filter(u->q==null||q.isBlank()||(u.getNom()+" "+u.getPrenom()+" "+u.getEmail()).toLowerCase().contains(q.toLowerCase()))
                .map(this::profil).toList();
    }
    public List<Enseignant> enseignants(){return enseignants.findAll();}
}
