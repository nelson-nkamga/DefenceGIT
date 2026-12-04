package com.enspd.soutenances.dossier.domain;
import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.utilisateur.domain.Utilisateur;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="fichier")
public class Fichier extends BaseEntity {
 @Column(name="nom_original",nullable=false,length=255) private String nomOriginal;
 @Column(name="type_mime",nullable=false,length=100) private String typeMime;
 @Column(name="taille_octets",nullable=false) private long tailleOctets;
 @Column(name="chemin_stockage",nullable=false,length=500) private String cheminStockage;
 @Column(name="empreinte_sha256",nullable=false,length=64,unique=true) private String empreinteSha256;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="depose_par",nullable=false) private Utilisateur deposePar;
 @Column(name="depose_le",nullable=false) private Instant deposeLe=Instant.now();
 public Fichier() {}
}
