package com.enspd.soutenances.campagne.domain;

import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.common.domain.BusinessRuleException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "campagne")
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
    public void ouvrir() {
        if (statut != StatutCampagne.BROUILLON) throw new BusinessRuleException("TRANSITION_CAMPAGNE_INTERDITE", "La campagne ne peut être ouverte depuis l'état " + statut);
        statut=StatutCampagne.OUVERTE;
    }
    public void cloturer() {
        if (statut != StatutCampagne.OUVERTE) throw new BusinessRuleException("TRANSITION_CAMPAGNE_INTERDITE", "La campagne ne peut être clôturée depuis l'état " + statut);
        statut=StatutCampagne.CLOTUREE;
    }
    public StatutCampagne getStatut() { return statut; }
    public String getLibelle() { return libelle; }
    public String getAnneeAcademique() { return anneeAcademique; }
    public int getDureeSoutenanceMin() { return dureeSoutenanceMin; }
    @Override public boolean equals(Object o) { return o instanceof Campagne c && getId()!=null && getId().equals(c.getId()); }
    @Override public int hashCode() { return getClass().hashCode(); }
}
