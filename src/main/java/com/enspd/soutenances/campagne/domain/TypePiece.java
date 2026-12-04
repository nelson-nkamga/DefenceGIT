package com.enspd.soutenances.campagne.domain;

import com.enspd.soutenances.common.domain.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name="type_piece")
public class TypePiece extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="campagne_id",nullable=false)
    private Campagne campagne;
    @Column(nullable=false,length=150) private String libelle;
    @Column(nullable=false) private boolean obligatoire;
    @Column(name="formats_autorises",nullable=false,length=255) private String formatsAutorises;
    @Column(name="taille_max_mo",nullable=false) private int tailleMaxMo;
    @Column(name="modele_url",length=500) private String modeleUrl;

    public TypePiece() {}
    public TypePiece(Campagne campagne,String libelle,boolean obligatoire,String formatsAutorises,int tailleMaxMo,String modeleUrl) {
        this.campagne=campagne; this.libelle=libelle; this.obligatoire=obligatoire;
        this.formatsAutorises=formatsAutorises; this.tailleMaxMo=tailleMaxMo; this.modeleUrl=modeleUrl;
    }
    public void mettreAjour(String libelle,boolean obligatoire,String formatsAutorises,int tailleMaxMo,String modeleUrl) {
        this.libelle=libelle; this.obligatoire=obligatoire; this.formatsAutorises=formatsAutorises;
        this.tailleMaxMo=tailleMaxMo; this.modeleUrl=modeleUrl;
    }
    public String getLibelle(){return libelle;} public boolean isObligatoire(){return obligatoire;}
    public String getFormatsAutorises(){return formatsAutorises;} public int getTailleMaxMo(){return tailleMaxMo;}
    public String getModeleUrl(){return modeleUrl;}
}
