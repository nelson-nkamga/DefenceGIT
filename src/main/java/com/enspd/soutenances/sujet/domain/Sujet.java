package com.enspd.soutenances.sujet.domain;

import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.common.domain.BusinessRuleException;
import com.enspd.soutenances.utilisateur.domain.Enseignant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name="sujet")
public class Sujet extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="inscription_id",nullable=false)
    private Inscription inscription;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="enseignant_encadreur_id")
    private Enseignant enseignantEncadreur;
    @Column(nullable=false,length=255) private String titre;
    @Column(nullable=false,columnDefinition="text") private String resume;
    @Column(name="mots_cles",length=500) private String motsCles;
    @Column(name="date_soumission") private LocalDate dateSoumission;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private StatutSujet statut=StatutSujet.BROUILLON;

    public Sujet() {}
    public void soumettre() {
        if (statut != StatutSujet.BROUILLON) throw new BusinessRuleException("TRANSITION_SUJET_INTERDITE","Le sujet ne peut être soumis depuis l'état "+statut);
        statut=StatutSujet.SOUMIS; dateSoumission=LocalDate.now();
    }
    public void decide(TypeDecision decision) {
        if (statut != StatutSujet.SOUMIS && statut != StatutSujet.EN_EXAMEN && statut != StatutSujet.RESOUMIS)
            throw new BusinessRuleException("TRANSITION_SUJET_INTERDITE","Une décision est impossible depuis l'état "+statut);
        statut=switch(decision) {
            case ACCEPTE -> StatutSujet.VALIDE;
            case REFUSE -> StatutSujet.REJETE;
            case MODIFICATION_DEMANDEE -> StatutSujet.MODIFICATION_DEMANDEE;
        };
    }
    public void resoumettre() {
        if (statut != StatutSujet.MODIFICATION_DEMANDEE) throw new BusinessRuleException("TRANSITION_SUJET_INTERDITE","Le sujet ne peut être resoumis depuis l'état "+statut);
        statut=StatutSujet.RESOUMIS; dateSoumission=LocalDate.now();
    }
    public StatutSujet getStatut() { return statut; }
}
