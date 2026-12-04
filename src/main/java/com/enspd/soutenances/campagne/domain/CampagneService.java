package com.enspd.soutenances.campagne.domain;

import com.enspd.soutenances.campagne.api.CampagneDtos;
import com.enspd.soutenances.campagne.infra.CampagneRepository;
import com.enspd.soutenances.campagne.infra.TypePieceRepository;
import com.enspd.soutenances.common.domain.BusinessRuleException;
import com.enspd.soutenances.historique.domain.HistoriqueService;
import com.enspd.soutenances.utilisateur.domain.Utilisateur;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CampagneService {
    private final CampagneRepository campagnes;
    private final TypePieceRepository typesPieces;
    private final HistoriqueService historique;
    private final ApplicationEventPublisher events;

    public CampagneService(CampagneRepository campagnes, TypePieceRepository typesPieces,
                           HistoriqueService historique, ApplicationEventPublisher events) {
        this.campagnes=campagnes;
        this.typesPieces=typesPieces;
        this.historique=historique;
        this.events=events;
    }

    public Page<CampagneDtos.CampagneReponse> lister(Pageable pageable) {
        return campagnes.findAll(pageable).map(this::versReponse);
    }

    public CampagneDtos.CampagneReponse active() {
        Campagne campagne=campagnes.findFirstByStatut(StatutCampagne.OUVERTE)
                .orElseThrow(() -> new BusinessRuleException("AUCUNE_CAMPAGNE_ACTIVE","Aucune campagne ouverte",HttpStatus.NOT_FOUND));
        return versReponse(campagne);
    }

    public Campagne trouver(Long id) {
        return campagnes.findById(id).orElseThrow(() -> new BusinessRuleException("CAMPAGNE_INTRouvABLE","Campagne introuvable",HttpStatus.NOT_FOUND));
    }

    public CampagneDtos.CampagneReponse obtenir(Long id) { return versReponse(trouver(id)); }

    public CampagneDtos.CampagneReponse creer(CampagneDtos.CampagneRequest request, Utilisateur auteur) {
        Campagne campagne=new Campagne(request.libelle(),request.anneeAcademique(),request.dateOuverture(),
                request.dateCloture(),request.echeanceDepot(),request.dureeSoutenanceMin(),request.consignes());
        campagnes.save(campagne);
        ajouterTypesDefaut(campagne);
        historique.enregistrer(auteur,"CREATION_CAMPAGNE","Campagne",campagne.getId(),"Création de la campagne");
        return versReponse(campagne);
    }

    public CampagneDtos.CampagneReponse modifier(Long id,CampagneDtos.CampagneRequest request,Utilisateur auteur) {
        Campagne campagne=trouver(id);
        campagne.mettreAjour(request.libelle(),request.anneeAcademique(),request.dateOuverture(),request.dateCloture(),
                request.echeanceDepot(),request.dureeSoutenanceMin(),request.consignes());
        historique.enregistrer(auteur,"MODIFICATION_CAMPAGNE","Campagne",id,"Modification de la campagne");
        return versReponse(campagne);
    }

    public CampagneDtos.CampagneReponse ouvrir(Long id,Utilisateur auteur) {
        Campagne campagne=trouver(id);
        if (campagne.getStatut()==StatutCampagne.BROUILLON &&
                campagnes.findFirstByStatut(StatutCampagne.OUVERTE).isPresent())
            throw new BusinessRuleException("CAMPAGNE_DEJA_OUVERTE","Une autre campagne est déjà ouverte",HttpStatus.CONFLICT);
        campagne.ouvrir();
        historique.enregistrer(auteur,"OUVERTURE_CAMPAGNE","Campagne",id,"Ouverture de la campagne");
        events.publishEvent(new CampagneOuverte(id));
        return versReponse(campagne);
    }

    public CampagneDtos.CampagneReponse cloturer(Long id,Utilisateur auteur) {
        Campagne campagne=trouver(id);
        campagne.cloturer();
        historique.enregistrer(auteur,"CLOTURE_CAMPAGNE","Campagne",id,"Clôture irréversible de la campagne");
        return versReponse(campagne);
    }

    public List<CampagneDtos.TypePieceReponse> typesPieces(Long id) {
        trouver(id);
        return typesPieces.findByCampagneId(id).stream().map(this::versTypePiece).toList();
    }

    public List<CampagneDtos.TypePieceReponse> mettreTypesPieces(Long id,List<CampagneDtos.TypePieceRequest> requests,Utilisateur auteur) {
        Campagne campagne=trouver(id);
        if (campagne.getStatut()==StatutCampagne.CLOTUREE)
            throw new BusinessRuleException("CAMPAGNE_CLOTUREE","Les pièces ne peuvent plus être modifiées",HttpStatus.UNPROCESSABLE_ENTITY);
        typesPieces.deleteAll(typesPieces.findByCampagneId(id));
        for(CampagneDtos.TypePieceRequest request:requests) {
            typesPieces.save(new TypePiece(campagne,request.libelle(),request.obligatoire(),request.formatsAutorises(),request.tailleMaxMo(),request.modeleUrl()));
        }
        historique.enregistrer(auteur,"MODIFICATION_TYPES_PIECES","Campagne",id,"Modification des types de pièces");
        return typesPieces(id);
    }

    private void ajouterTypesDefaut(Campagne campagne) {
        typesPieces.save(new TypePiece(campagne,"Mémoire PDF",true,"application/pdf",20,null));
        typesPieces.save(new TypePiece(campagne,"Attestation de fin de stage",true,"application/pdf",5,null));
        typesPieces.save(new TypePiece(campagne,"Autorisation de soutenir",true,"application/pdf",5,null));
    }

    private CampagneDtos.CampagneReponse versReponse(Campagne c) {
        return new CampagneDtos.CampagneReponse(c.getId(),c.getLibelle(),c.getAnneeAcademique(),
                c.getDateOuverture(),c.getDateCloture(),c.getEcheanceDepot(),
                c.getDureeSoutenanceMin(),c.getConsignes(),c.getStatut());
    }

    private CampagneDtos.TypePieceReponse versTypePiece(TypePiece t) {
        return new CampagneDtos.TypePieceReponse(t.getId(),t.getLibelle(),t.isObligatoire(),
                t.getFormatsAutorises(),t.getTailleMaxMo(),t.getModeleUrl());
    }
}
