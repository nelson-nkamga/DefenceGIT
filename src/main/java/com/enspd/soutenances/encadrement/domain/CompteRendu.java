package com.enspd.soutenances.encadrement.domain;
import com.enspd.soutenances.common.domain.BaseEntity;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="compte_rendu")
public class CompteRendu extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="encadrement_id",nullable=false) private Encadrement encadrement;
 @Column(name="date_reunion",nullable=false) private LocalDate dateReunion;
 @Column(nullable=false,columnDefinition="text") private String contenu;
 public CompteRendu() {}
}
