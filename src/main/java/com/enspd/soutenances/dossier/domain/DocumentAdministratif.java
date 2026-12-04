package com.enspd.soutenances.dossier.domain;
import com.enspd.soutenances.campagne.domain.TypePiece;
import com.enspd.soutenances.common.domain.BaseEntity;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="document_administratif",uniqueConstraints=@UniqueConstraint(name="uk_document_administratif_dossier_type",columnNames={"dossier_id","type_piece_id"}))
public class DocumentAdministratif extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="dossier_id",nullable=false) private Dossier dossier;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="type_piece_id",nullable=false) private TypePiece typePiece;
 @OneToOne(fetch=FetchType.LAZY) @JoinColumn(name="fichier_id") private Fichier fichier;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private StatutVerification statut=StatutVerification.A_CONTROLER;
 @Column(columnDefinition="text") private String commentaire;
 @Column(name="date_depot") private LocalDate dateDepot;
 public DocumentAdministratif() {}
}
