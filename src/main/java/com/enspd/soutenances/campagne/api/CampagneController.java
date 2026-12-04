package com.enspd.soutenances.campagne.api;

import com.enspd.soutenances.campagne.domain.CampagneService;
import com.enspd.soutenances.sujet.api.InscriptionDtos;
import com.enspd.soutenances.sujet.domain.InscriptionService;
import com.enspd.soutenances.utilisateur.domain.Etudiant;
import com.enspd.soutenances.utilisateur.domain.Utilisateur;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campagnes")
public class CampagneController {
    private final CampagneService campagnes;
    private final InscriptionService inscriptions;

    public CampagneController(CampagneService campagnes,InscriptionService inscriptions) {
        this.campagnes=campagnes;
        this.inscriptions=inscriptions;
    }

    @GetMapping
    public Page<CampagneDtos.CampagneReponse> lister(Pageable pageable) {
        return campagnes.lister(pageable);
    }

    @GetMapping("/active")
    public CampagneDtos.CampagneReponse active() { return campagnes.active(); }

    @GetMapping("/{id}")
    public CampagneDtos.CampagneReponse obtenir(@PathVariable Long id) { return campagnes.obtenir(id); }

    @PostMapping
    @PreAuthorize("hasRole('CHEF_DEPARTEMENT')")
    public ResponseEntity<CampagneDtos.CampagneReponse> creer(@Valid @RequestBody CampagneDtos.CampagneRequest request,
                                                              @AuthenticationPrincipal Utilisateur auteur) {
        return ResponseEntity.status(HttpStatus.CREATED).body(campagnes.creer(request,auteur));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CHEF_DEPARTEMENT')")
    public CampagneDtos.CampagneReponse modifier(@PathVariable Long id,@Valid @RequestBody CampagneDtos.CampagneRequest request,
                                                 @AuthenticationPrincipal Utilisateur auteur) {
        return campagnes.modifier(id,request,auteur);
    }

    @PostMapping("/{id}/ouverture")
    @PreAuthorize("hasRole('CHEF_DEPARTEMENT')")
    public CampagneDtos.CampagneReponse ouvrir(@PathVariable Long id,@AuthenticationPrincipal Utilisateur auteur) {
        return campagnes.ouvrir(id,auteur);
    }

    @PostMapping("/{id}/cloture")
    @PreAuthorize("hasRole('CHEF_DEPARTEMENT')")
    public CampagneDtos.CampagneReponse cloturer(@PathVariable Long id,@AuthenticationPrincipal Utilisateur auteur) {
        return campagnes.cloturer(id,auteur);
    }

    @GetMapping("/{id}/types-pieces")
    public List<CampagneDtos.TypePieceReponse> typesPieces(@PathVariable Long id) { return campagnes.typesPieces(id); }

    @PutMapping("/{id}/types-pieces")
    @PreAuthorize("hasRole('CHEF_DEPARTEMENT')")
    public List<CampagneDtos.TypePieceReponse> modifierTypesPieces(@PathVariable Long id,
                                                                    @Valid @RequestBody List<CampagneDtos.TypePieceRequest> requests,
                                                                    @AuthenticationPrincipal Utilisateur auteur) {
        return campagnes.mettreTypesPieces(id,requests,auteur);
    }

    @PostMapping("/{id}/inscriptions")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<InscriptionDtos.InscriptionReponse> inscrire(@PathVariable Long id,
                                                                       @AuthenticationPrincipal Utilisateur utilisateur) {
        if(!(utilisateur instanceof Etudiant etudiant)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(inscriptions.inscrire(campagnes.trouver(id),etudiant));
    }

    @GetMapping("/{id}/inscriptions")
    @PreAuthorize("hasRole('CHEF_DEPARTEMENT')")
    public List<InscriptionDtos.InscriptionCampagneReponse> inscriptions(@PathVariable Long id,
                                                                         @RequestParam(required=false) String q,
                                                                         @RequestParam(required=false) String statutSujet,
                                                                         @RequestParam(required=false) String statutDossier) {
        return inscriptions.listerPourCampagne(id,q,statutSujet,statutDossier);
    }
}
