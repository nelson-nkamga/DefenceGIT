package com.enspd.soutenances.auth.infra;

import com.enspd.soutenances.auth.domain.JwtService;
import com.enspd.soutenances.utilisateur.domain.Utilisateur;
import com.enspd.soutenances.utilisateur.domain.UtilisateurService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UtilisateurService utilisateurService;

    public JwtAuthenticationFilter(JwtService jwtService, UtilisateurService utilisateurService) {
        this.jwtService = jwtService;
        this.utilisateurService = utilisateurService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            if (jwtService.estValide(token)) {
                try {
                    Claims claims = jwtService.lire(token);
                    Long id = Long.valueOf(claims.getSubject());
                    Utilisateur utilisateur = utilisateurService.trouverOptionnel(id).orElse(null);
                    if (utilisateur != null) {
                        List<SimpleGrantedAuthority> authorities = utilisateur.getRoles().stream()
                                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name())).toList();
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(utilisateur, null, authorities);
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                } catch (RuntimeException ignored) {
                    SecurityContextHolder.clearContext();
                }
            }
        }
        chain.doFilter(request, response);
    }
}
