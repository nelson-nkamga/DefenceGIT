package com.enspd.soutenances.sujet.api;

import com.enspd.soutenances.sujet.domain.InscriptionService;
import com.enspd.soutenances.utilisateur.domain.Etudiant;
import com.enspd.soutenances.utilisateur.domain.Utilisateur;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inscriptions")
public class InscriptionController {
    private final InscriptionService inscriptions;

    public InscriptionController(InscriptionService inscriptions) {
        this.inscriptions=inscriptions;
    }

    @GetMapping("/moi")
    @PreAuthorize("hasRole('ETUDIANT')")
    public List<InscriptionDtos.InscriptionReponse> moi(@AuthenticationPrincipal Utilisateur utilisateur) {
        if(!(utilisateur instanceof Etudiant etudiant)) return List.of();
        return inscriptions.inscriptionsMoi(etudiant);
    }
}
