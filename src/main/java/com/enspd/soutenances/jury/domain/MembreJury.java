package com.enspd.soutenances.jury.domain;
import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.utilisateur.domain.Enseignant;
import jakarta.persistence.*;
@Entity @Table(name="membre_jury",uniqueConstraints=@UniqueConstraint(name="uk_membre_jury_jury_enseignant",columnNames={"jury_id","enseignant_id"}))
public class MembreJury extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="jury_id",nullable=false) private Jury jury;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="enseignant_id",nullable=false) private Enseignant enseignant;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private RoleMembre role;
 public MembreJury() {}
}
