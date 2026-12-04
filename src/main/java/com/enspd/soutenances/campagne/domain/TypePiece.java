package com.enspd.soutenances.campagne.domain;

import com.enspd.soutenances.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="type_piece")
public class TypePiece extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="campagne_id", nullable=false)
    private Campagne campagne;
    @Column(nullable=false,length=150) private String libelle;
    @Column(nullable=false) private boolean obligatoire;
    @Column(name="formats_autorises",nullable=false,length=255) private String formatsAutorises;
    @Column(name="taille_max_mo",nullable=false) private int tailleMaxMo;
    @Column(name="modele_url",length=500) private String modeleUrl;

    public TypePiece() {}
}
