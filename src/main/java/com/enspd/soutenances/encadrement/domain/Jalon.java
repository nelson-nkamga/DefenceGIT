package com.enspd.soutenances.encadrement.domain;
import com.enspd.soutenances.common.domain.BaseEntity;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="jalon")
public class Jalon extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="encadrement_id",nullable=false) private Encadrement encadrement;
 @Column(nullable=false,length=150) private String libelle;
 @Column(name="date_cible") private LocalDate dateCible;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private StatutJalon statut=StatutJalon.A_FAIRE;
 public Jalon() {}
}
