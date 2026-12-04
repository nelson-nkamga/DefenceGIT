package com.enspd.soutenances.utilisateur.api;

import com.enspd.soutenances.utilisateur.domain.Utilisateur;
import com.enspd.soutenances.utilisateur.domain.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UtilisateurController {
    private final UtilisateurService service;

    public UtilisateurController(UtilisateurService service) { this.service = service; }

    @GetMapping("/api/moi")
    public UtilisateurDtos.ProfilReponse moi(@AuthenticationPrincipal Utilisateur utilisateur) {
        return service.profil(utilisateur);
    }

    @PutMapping("/api/moi")
    public UtilisateurDtos.ProfilReponse modifierMoi(@AuthenticationPrincipal Utilisateur utilisateur,
                                                     @Valid @RequestBody UtilisateurDtos.ModifierProfilRequest request) {
        return service.modifierProfil(utilisateur, request);
    }

    @PutMapping("/api/moi/mot-de-passe")
    public java.util.LinkedHashMap<String, String> modifierMotDePasse(@AuthenticationPrincipal Utilisateur utilisateur,
                                                                       @Valid @RequestBody UtilisateurDtos.ModifierMotPasseRequest request) {
        service.modifierMotDePasse(utilisateur, request);
        java.util.LinkedHashMap<String, String> reponse = new java.util.LinkedHashMap<>();
        reponse.put("message", "Mot de passe modifié");
        return reponse;
    }

    @GetMapping("/api/utilisateurs")
    @PreAuthorize("hasAnyRole('CHEF_DEPARTEMENT','ADMINISTRATEUR')")
    public List<UtilisateurDtos.ProfilReponse> rechercher(@RequestParam(required=false) String role,
                                                          @RequestParam(required=false) String statut,
                                                          @RequestParam(required=false) String q) {
        return service.rechercher(role, statut, q);
    }

    @PostMapping("/api/utilisateurs")
    @PreAuthorize("hasAnyRole('CHEF_DEPARTEMENT','ADMINISTRATEUR')")
    public UtilisateurDtos.ProfilReponse creer(@Valid @RequestBody UtilisateurDtos.CreerUtilisateurRequest request) {
        return service.creer(request);
    }

    @PutMapping("/api/utilisateurs/{id}/roles")
    @PreAuthorize("hasAnyRole('CHEF_DEPARTEMENT','ADMINISTRATEUR')")
    public UtilisateurDtos.ProfilReponse roles(@PathVariable Long id,
                                               @Valid @RequestBody UtilisateurDtos.RolesRequest request) {
        return service.remplacerRoles(id, request);
    }

    @PatchMapping("/api/utilisateurs/{id}/statut")
    @PreAuthorize("hasAnyRole('CHEF_DEPARTEMENT','ADMINISTRATEUR')")
    public UtilisateurDtos.ProfilReponse statut(@PathVariable Long id,
                                                @Valid @RequestBody UtilisateurDtos.StatutRequest request) {
        return service.changerStatut(id, request);
    }

    @PatchMapping("/api/utilisateurs/{id}/activation")
    @PreAuthorize("hasAnyRole('SECRETAIRE','CHEF_DEPARTEMENT')")
    public UtilisateurDtos.ActiverReponse activer(@PathVariable Long id) {
        return service.activer(id);
    }

    @GetMapping("/api/enseignants")
    @PreAuthorize("hasAnyRole('CHEF_DEPARTEMENT','RESPONSABLE_SOUTENANCES','ETUDIANT')")
    public List<UtilisateurDtos.EnseignantReponse> enseignants() {
        return service.enseignants().stream()
                .map(enseignant -> new UtilisateurDtos.EnseignantReponse(
                        enseignant.getId(), enseignant.getNom(), enseignant.getPrenom(),
                        enseignant.getGrade(), enseignant.getSpecialite()))
                .toList();
    }
}
