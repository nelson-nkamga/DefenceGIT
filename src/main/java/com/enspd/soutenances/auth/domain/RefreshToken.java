package com.enspd.soutenances.auth.domain;

import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.utilisateur.domain.Utilisateur;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="refresh_token")
public class RefreshToken extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="utilisateur_id",nullable=false)
    private Utilisateur utilisateur;
    @Column(name="token_hash",nullable=false,length=255,unique=true)
    private String tokenHash;
    @Column(name="expire_le",nullable=false)
    private Instant expireLe;
    @Column(name="revoque_le")
    private Instant revoqueLe;

    public RefreshToken() {}
    public RefreshToken(Utilisateur utilisateur, String tokenHash, Instant expireLe) {
        this.utilisateur=utilisateur;
        this.tokenHash=tokenHash;
        this.expireLe=expireLe;
    }
    public String getTokenHash() { return tokenHash; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public Instant getExpireLe() { return expireLe; }
    public boolean estRevoque() { return revoqueLe != null; }
    public void revoquer() { revoqueLe=Instant.now(); }
}
