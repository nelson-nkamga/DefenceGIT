package com.enspd.soutenances.auth.api;

import com.enspd.soutenances.auth.domain.AuthService;
import com.enspd.soutenances.auth.domain.JwtService;
import com.enspd.soutenances.common.domain.BusinessRuleException;
import com.enspd.soutenances.utilisateur.domain.RoleUtilisateur;
import com.enspd.soutenances.utilisateur.domain.Utilisateur;
import com.enspd.soutenances.utilisateur.domain.UtilisateurService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UtilisateurService utilisateurService;
    private final boolean refreshSecure;

    public AuthController(AuthService authService, UtilisateurService utilisateurService,
                          @Value("${app.cookie.refresh-secure:false}") boolean refreshSecure) {
        this.authService = authService;
        this.utilisateurService = utilisateurService;
        this.refreshSecure = refreshSecure;
    }

    @PostMapping("/connexion")
    public ResponseEntity<AuthDtos.ConnexionReponse> connexion(@Valid @RequestBody AuthDtos.ConnexionRequest request,
                                                               HttpServletResponse response) {
        AuthDtos.ConnexionReponse reponse = authService.connexion(request);
        Utilisateur utilisateur = utilisateurService.trouverParEmail(request.email()).orElseThrow();
        response.setHeader(HttpHeaders.SET_COOKIE, refreshCookie(authService.creerRefreshToken(utilisateur), 604800).toString());
        // Connexion réussie
        return ResponseEntity.ok(reponse);
    }

    @PostMapping("/inscription")
    public ResponseEntity<AuthDtos.MessageReponse> inscription(@Valid @RequestBody AuthDtos.InscriptionRequest request) {
        authService.inscription(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthDtos.MessageReponse("Compte créé, en attente d'activation"));
    }

    @PostMapping("/rafraichir")
    public ResponseEntity<AuthDtos.ConnexionReponse> rafraichir(HttpServletRequest request, HttpServletResponse response) {
        String opaque = lireRefreshCookie(request);
        AuthDtos.ConnexionReponse reponse = authService.rafraichir(opaque);
        Utilisateur utilisateur = utilisateurService.trouverOptionnel(Long.valueOf(jeterId(reponse))).orElseThrow();
        // refresh
        String nouveau = authService.nouveauRefreshApresRotation(utilisateur);
        response.setHeader(HttpHeaders.SET_COOKIE, refreshCookie(nouveau, 604800).toString());
        return ResponseEntity.ok(reponse);
    }

    private String jeterId(AuthDtos.ConnexionReponse reponse) {
        return String.valueOf(reponse.utilisateur().id());
    }

    @PostMapping("/deconnexion")
    public ResponseEntity<AuthDtos.MessageReponse> deconnexion(HttpServletRequest request, HttpServletResponse response) {
        authService.deconnexion(lireRefreshCookie(request));
        response.setHeader(HttpHeaders.SET_COOKIE, refreshCookie("", 0).toString());
        return ResponseEntity.ok(new AuthDtos.MessageReponse("Déconnexion effectuée"));
    }

    @PostMapping("/mot-de-passe-oublie")
    public ResponseEntity<AuthDtos.MessageReponse> motDePasseOublie(@Valid @RequestBody AuthDtos.MotPasseOublieRequest request) {
        authService.motDePasseOublie(request.email());
        return ResponseEntity.ok(new AuthDtos.MessageReponse("Si le compte existe, un lien de réinitialisation a été envoyé"));
    }

    @PostMapping("/reinitialisation")
    public ResponseEntity<AuthDtos.MessageReponse> reinitialisation(@Valid @RequestBody AuthDtos.ReinitialisationRequest request) {
        authService.reinitialiser(request.jeton(), request.motDePasse());
        return ResponseEntity.ok(new AuthDtos.MessageReponse("Mot de passe réinitialisé"));
    }

    private ResponseCookie refreshCookie(String valeur, int maxAge) {
        return ResponseCookie.from("refreshToken", valeur)
                .httpOnly(true).secure(refreshSecure).sameSite("Lax")
                .path("/api/auth").maxAge(maxAge).build();
    }

    private String lireRefreshCookie(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        for (Cookie cookie : request.getCookies()) {
            if ("refreshToken".equals(cookie.getName())) return cookie.getValue();
        }
        return null;
    }
}
