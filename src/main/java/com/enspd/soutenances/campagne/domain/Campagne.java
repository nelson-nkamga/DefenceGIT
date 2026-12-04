package com.enspd.soutenances.campagne.domain;

import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.common.domain.BusinessRuleException;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="campagne")
public class Campagne extends BaseEntity {
    @Column(nullable=false,length=150) private String libelle;
    @Column(name="annee_academique",nullable=false,length=20) private String anneeAcademique;
    @Column(name="date_ouverture") private LocalDate dateOuverture;
    @Column(name="date_cloture") private LocalDate dateCloture;
    @Column(name="echeance_depot") private LocalDate echeanceDepot;
    @Column(name="duree_soutenance_min",nullable=false) private int dureeSoutenanceMin=30;
    @Column(columnDefinition="text") private String consignes;
    @Enumerated(EnumType.STRING)
    @Column(nullable=false,length=20) private StatutCampagne statut=StatutCampagne.BROUILLON;

    public Campagne() {}

    public Campagne(String libelle,String anneeAcademique,LocalDate dateOuverture,
                    LocalDate dateCloture,LocalDate echeanceDepot,Integer dureeSoutenanceMin,String consignes) {
        mettreAjour(libelle,anneeAcademique,dateOuverture,dateCloture,echeanceDepot,dureeSoutenanceMin,consignes);
    }

    public void mettreAjour(String libelle, String anneeAcademique, LocalDate dateOuverture,
                            LocalDate dateCloture, LocalDate echeanceDepot,
                            Integer dureeSoutenanceMin, String consignes) {
        if (statut==StatutCampagne.CLOTUREE)
            throw new BusinessRuleException("CAMPAGNE_CLOTUREE","Une campagne clôturée ne peut plus être modifiée",org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY);
        validerDates(dateOuverture,dateCloture,echeanceDepot);
        this.libelle=libelle;
        this.anneeAcademique=anneeAcademique;
        this.dateOuverture=dateOuverture;
        this.dateCloture=dateCloture;
        this.echeanceDepot=echeanceDepot;
        this.dureeSoutenanceMin=dureeSoutenanceMin==null?30:dureeSoutenanceMin;
        this.consignes=consignes;
    }

    private void validerDates(LocalDate ouverture,LocalDate cloture,LocalDate depot) {
        if (ouverture==null || cloture==null || depot==null || ouverture.isAfter(cloture) || cloture.isAfter(depot))
            throw new BusinessRuleException("DATES_CAMPAGNE_INVALIDES","dateOuverture doit précéder dateCloture, qui doit précéder echeanceDepot",org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY);
    }

    public void ouvrir() {
        if (statut!=StatutCampagne.BROUILLON)
            throw new BusinessRuleException("TRANSITION_CAMPAGNE_INTERDITE","La campagne ne peut être ouverte depuis l'état "+statut);
        statut=StatutCampagne.OUVERTE;
    }

    public void cloturer() {
        if (statut!=StatutCampagne.OUVERTE)
            throw new BusinessRuleException("TRANSITION_CAMPAGNE_INTERDITE","La campagne ne peut être clôturée depuis l'état "+statut);
        statut=StatutCampagne.CLOTUREE;
    }

    public StatutCampagne getStatut(){return statut;} public String getLibelle(){return libelle;}
    public String getAnneeAcademique(){return anneeAcademique;} public LocalDate getDateOuverture(){return dateOuverture;}
    public LocalDate getDateCloture(){return dateCloture;} public LocalDate getEcheanceDepot(){return echeanceDepot;}
    public int getDureeSoutenanceMin(){return dureeSoutenanceMin;} public String getConsignes(){return consignes;}
}
