package com.enspd.soutenances.sujet.domain;

import com.enspd.soutenances.common.domain.BaseEntity;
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
@Table(name="decision_sujet")
public class DecisionSujet extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="sujet_id",nullable=false) private Sujet sujet;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="enseignant_id",nullable=false) private Enseignant enseignant;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private TypeDecision decision;
    @Column(columnDefinition="text") private String commentaire;
    @Column(name="date_decision",nullable=false) private LocalDate dateDecision=LocalDate.now();
    public DecisionSujet() {}
}
