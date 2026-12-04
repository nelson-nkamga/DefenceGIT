package com.enspd.soutenances.auth.domain;

import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.utilisateur.domain.Utilisateur;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="jeton_reinitialisation")
public class JetonReinitialisation extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="utilisateur_id",nullable=false)
    private Utilisateur utilisateur;
    @Column(name="token_hash",nullable=false,length=255,unique=true)
    private String tokenHash;
    @Column(name="expire_le",nullable=false)
    private Instant expireLe;
    @Column(name="utilise_le")
    private Instant utiliseLe;

    public JetonReinitialisation() {}
    public JetonReinitialisation(Utilisateur utilisateur, String tokenHash, Instant expireLe) {
        this.utilisateur=utilisateur;
        this.tokenHash=tokenHash;
        this.expireLe=expireLe;
    }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public String getTokenHash() { return tokenHash; }
    public Instant getExpireLe() { return expireLe; }
    public boolean estUtilise() { return utiliseLe != null; }
    public void utiliser() { utiliseLe=Instant.now(); }
}
