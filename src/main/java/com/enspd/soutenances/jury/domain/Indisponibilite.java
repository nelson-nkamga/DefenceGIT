package com.enspd.soutenances.jury.domain;
import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.utilisateur.domain.Enseignant;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
@Entity @Table(name="indisponibilite")
public class Indisponibilite extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="enseignant_id",nullable=false) private Enseignant enseignant;
 @Column(nullable=false) private LocalDate jour;
 @Column(name="heure_debut",nullable=false) private LocalTime heureDebut;
 @Column(name="heure_fin",nullable=false) private LocalTime heureFin;
 @Column(length=255) private String motif;
 public Indisponibilite() {}
}
