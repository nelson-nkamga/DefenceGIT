package com.enspd.soutenances.utilisateur.api;

import com.enspd.soutenances.utilisateur.domain.RoleUtilisateur;
import com.enspd.soutenances.utilisateur.domain.StatutCompte;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public final class UtilisateurDtos {
    private UtilisateurDtos() {}

    public record ProfilReponse(Long id,String nom,String prenom,String email,String telephone,Set<RoleUtilisateur> roles,StatutCompte statut) {}
    public record ModifierProfilRequest(String telephone,@Email @NotBlank String email) {}
    public record ModifierMotPasseRequest(@NotBlank String actuel,@Size(min=8) String nouveau) {}
    public record ActiverReponse(Long id,StatutCompte statut) {}
    public record RolesRequest(Set<RoleUtilisateur> roles) {}
    public record StatutRequest(StatutCompte statut) {}
    public record CreerUtilisateurRequest(@NotBlank String nom,@NotBlank String prenom,
                                          @Email @NotBlank String email,String telephone,
                                          @Size(min=8) String motDePasse,
                                          Set<RoleUtilisateur> roles,StatutCompte statut) {}
    public record EnseignantReponse(Long id,String nom,String prenom,String grade,String specialite) {}
}
