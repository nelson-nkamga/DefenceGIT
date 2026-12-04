package com.enspd.soutenances.planning.domain;
import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.jury.domain.Jury;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
@Entity @Table(name="soutenance")
public class Soutenance extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="planning_id",nullable=false) private Planning planning;
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="jury_id",nullable=false,unique=true) private Jury jury;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="salle_id",nullable=false) private Salle salle;
 @Column(name="date_soutenance",nullable=false) private LocalDate date;
 @Column(name="heure_debut",nullable=false) private LocalTime heureDebut;
 @Column(name="heure_fin",nullable=false) private LocalTime heureFin;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private StatutSoutenance statut=StatutSoutenance.PLANIFIEE;
 public Soutenance() {}
}
