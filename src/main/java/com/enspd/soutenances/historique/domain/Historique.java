package com.enspd.soutenances.historique.domain;
import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.utilisateur.domain.Utilisateur;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="historique")
public class Historique extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="auteur_id") private Utilisateur auteur;
 @Column(nullable=false,length=100) private String action;
 @Column(name="type_objet",nullable=false,length=100) private String typeObjet;
 @Column(name="id_objet",nullable=false) private Long idObjet;
 @Column(name="date_action",nullable=false) private Instant dateAction=Instant.now();
 @Column(columnDefinition="text") private String commentaire;
 public Historique() {}
 public Historique(Utilisateur auteur,String action,String typeObjet,Long idObjet,String commentaire) {
  this.auteur=auteur; this.action=action; this.typeObjet=typeObjet; this.idObjet=idObjet; this.commentaire=commentaire;
 }
 public Historique(Utilisateur auteur, String action, String typeObjet, Long idObjet, Instant dateAction, String commentaire) {
 this.auteur = auteur;
 this.action = action;
 this.typeObjet = typeObjet;
 this.idObjet = idObjet;
 this.dateAction = dateAction;
 this.commentaire = commentaire;
 }
}
