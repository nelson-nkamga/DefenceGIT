package com.enspd.soutenances.sujet.domain;

import com.enspd.soutenances.campagne.domain.Campagne;
import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.utilisateur.domain.Etudiant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

@Entity
@Table(name="inscription", uniqueConstraints=@UniqueConstraint(name="uk_inscription_etudiant_campagne",columnNames={"etudiant_id","campagne_id"}))
public class Inscription extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="etudiant_id",nullable=false)
    private Etudiant etudiant;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="campagne_id",nullable=false)
    private Campagne campagne;
    @Column(name="date_inscription",nullable=false) private LocalDate dateInscription=LocalDate.now();
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private StatutInscription statut=StatutInscription.INSCRIT;
    public Inscription() {}
    public Inscription(Etudiant etudiant,Campagne campagne) { this.etudiant=etudiant; this.campagne=campagne; }
    public Etudiant getEtudiant(){return etudiant;} public Campagne getCampagne(){return campagne;}
    public LocalDate getDateInscription(){return dateInscription;} public StatutInscription getStatut(){return statut;}

}
