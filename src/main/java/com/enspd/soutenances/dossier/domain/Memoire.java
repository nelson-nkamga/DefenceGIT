package com.enspd.soutenances.dossier.domain;
import com.enspd.soutenances.common.domain.BaseEntity;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="memoire",uniqueConstraints=@UniqueConstraint(name="uk_memoire_dossier_version",columnNames={"dossier_id","version"}))
public class Memoire extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="dossier_id",nullable=false) private Dossier dossier;
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="fichier_id",nullable=false) private Fichier fichier;
 @Column(nullable=false) private int version;
 @Column(name="date_depot",nullable=false) private LocalDate dateDepot=LocalDate.now();
 public Memoire() {}
}
