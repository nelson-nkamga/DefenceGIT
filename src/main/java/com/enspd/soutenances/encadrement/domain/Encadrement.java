package com.enspd.soutenances.encadrement.domain;
import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.sujet.domain.Sujet;
import com.enspd.soutenances.utilisateur.domain.Enseignant;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="encadrement")
public class Encadrement extends BaseEntity {
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="sujet_id",nullable=false,unique=true) private Sujet sujet;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="enseignant_id",nullable=false) private Enseignant enseignant;
 @Column(nullable=false) private int progression;
 @Column(name="date_debut") private LocalDate dateDebut;
 public Encadrement() {}
}
