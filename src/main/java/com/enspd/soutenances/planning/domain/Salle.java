package com.enspd.soutenances.planning.domain;
import com.enspd.soutenances.common.domain.BaseEntity;
import jakarta.persistence.*;
@Entity @Table(name="salle")
public class Salle extends BaseEntity {
 @Column(nullable=false,unique=true,length=100) private String nom;
 @Column(nullable=false) private int capacite;
 @Column(length=100) private String batiment;
 public Salle() {}
}
