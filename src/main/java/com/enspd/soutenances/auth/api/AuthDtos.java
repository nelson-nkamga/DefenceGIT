package com.enspd.soutenances.auth.api;

import com.enspd.soutenances.utilisateur.domain.RoleUtilisateur;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public final class AuthDtos {
    private AuthDtos() {}

    public record ConnexionRequest(@Email @NotBlank String email, @NotBlank String motDePasse) {}
    public record InscriptionRequest(@NotBlank String nom, @NotBlank String prenom,
                                     @Pattern(regexp="^21G[0-9]{5}$", message="Matricule invalide") String matricule,
                                     @Email @NotBlank String email,
                                     @NotBlank String filiere,
                                     @Size(min=8,message="Le mot de passe doit contenir au moins 8 caractères") String motDePasse) {}
    public record MotPasseOublieRequest(@Email @NotBlank String email) {}
    public record ReinitialisationRequest(@NotBlank String jeton,
                                         @Size(min=8,message="Le mot de passe doit contenir au moins 8 caractères") String motDePasse) {}
    public record UtilisateurReponse(Long id,String nom,String prenom,String email,Set<RoleUtilisateur> roles) {}
    public record ConnexionReponse(String accessToken,long expireDans,UtilisateurReponse utilisateur) {}
    public record MessageReponse(String message) {}
}
