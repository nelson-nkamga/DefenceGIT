package com.enspd.soutenances.sujet.domain;

import com.enspd.soutenances.campagne.domain.Campagne;
import com.enspd.soutenances.campagne.domain.StatutCampagne;
import com.enspd.soutenances.common.domain.BusinessRuleException;
import com.enspd.soutenances.historique.domain.HistoriqueService;
import com.enspd.soutenances.sujet.api.InscriptionDtos;
import com.enspd.soutenances.sujet.infra.InscriptionRepository;
import com.enspd.soutenances.utilisateur.domain.Etudiant;
import com.enspd.soutenances.utilisateur.domain.Utilisateur;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InscriptionService {
    private final InscriptionRepository inscriptions;
    private final HistoriqueService historique;
    private final ApplicationEventPublisher events;

    public InscriptionService(InscriptionRepository inscriptions,HistoriqueService historique,
                              ApplicationEventPublisher events) {
        this.inscriptions=inscriptions;
        this.historique=historique;
        this.events=events;
    }

    public InscriptionDtos.InscriptionReponse inscrire(Campagne campagne,Etudiant etudiant) {
        if(campagne.getStatut()!=StatutCampagne.OUVERTE)
            throw new BusinessRuleException("CAMPAGNE_FERMEE","Les inscriptions ne sont possibles que pour une campagne ouverte",HttpStatus.CONFLICT);
        if(inscriptions.findByEtudiantIdAndCampagneId(etudiant.getId(),campagne.getId()).isPresent())
            throw new BusinessRuleException("DEJA_INSCRIT","Vous êtes déjà inscrit à cette campagne",HttpStatus.CONFLICT);
        Inscription inscription=new Inscription(etudiant,campagne);
        inscriptions.save(inscription);
        historique.enregistrer(etudiant,"INSCRIPTION_CAMPAGNE","Inscription",inscription.getId(),"Inscription à la campagne "+campagne.getLibelle());
        events.publishEvent(new EtudiantInscrit(inscription.getId(),campagne.getId(),etudiant.getId()));
        return versReponse(inscription);
    }

    public List<InscriptionDtos.InscriptionReponse> inscriptionsMoi(Etudiant etudiant) {
        return inscriptions.findByEtudiantId(etudiant.getId()).stream().map(this::versReponse).toList();
    }

    public List<InscriptionDtos.InscriptionCampagneReponse> listerPourCampagne(Long campagneId,
                                                                               String q,String statutSujet,String statutDossier) {
        return inscriptions.findByCampagneId(campagneId).stream()
                .filter(i -> q==null||q.isBlank()||correspondQ(i,q))
                .map(i -> new InscriptionDtos.InscriptionCampagneReponse(
                        i.getId(),i.getEtudiant().getMatricule(),i.getEtudiant().getNom(),i.getEtudiant().getPrenom(),
                        null,null,null,null,null))
                .toList();
    }

    private boolean correspondQ(Inscription inscription,String q) {
        String valeur=(inscription.getEtudiant().getMatricule()+" "+inscription.getEtudiant().getNom()+" "+inscription.getEtudiant().getPrenom()).toLowerCase();
        return valeur.contains(q.toLowerCase());
    }

    private InscriptionDtos.InscriptionReponse versReponse(Inscription i) {
        return new InscriptionDtos.InscriptionReponse(i.getId(),i.getCampagne().getId(),i.getCampagne().getLibelle(),
                i.getCampagne().getAnneeAcademique(),i.getCampagne().getStatut(),i.getDateInscription(),i.getStatut());
    }
}
