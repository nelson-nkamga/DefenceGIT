package com.enspd.soutenances.planning.domain;
import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.utilisateur.domain.Enseignant;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
@Entity @Table(name="soutenance_membre",uniqueConstraints=@UniqueConstraint(name="uk_soutenance_membre",columnNames={"soutenance_id","planning_id","enseignant_id"}))
public class SoutenanceMembre extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="soutenance_id",nullable=false) private Soutenance soutenance;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="planning_id",nullable=false) private Planning planning;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="enseignant_id",nullable=false) private Enseignant enseignant;
 @Column(name="date_soutenance",nullable=false) private LocalDate date;
 @Column(name="heure_debut",nullable=false) private LocalTime heureDebut;
 @Column(name="heure_fin",nullable=false) private LocalTime heureFin;
 public SoutenanceMembre() {}
}
