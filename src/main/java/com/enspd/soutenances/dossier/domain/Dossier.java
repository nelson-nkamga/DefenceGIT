package com.enspd.soutenances.dossier.domain;
import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.common.domain.BusinessRuleException;
import com.enspd.soutenances.sujet.domain.Inscription;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="dossier")
public class Dossier extends BaseEntity {
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="inscription_id",nullable=false,unique=true) private Inscription inscription;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private StatutDossier statut=StatutDossier.NON_SOUMIS;
 @Column(name="date_soumission") private LocalDate dateSoumission;
 @Column(name="date_verification") private LocalDate dateVerification;
 @Column(name="commentaire_global",columnDefinition="text") private String commentaireGlobal;
 public Dossier() {}
 public void soumettre() { if(statut!=StatutDossier.NON_SOUMIS) throw new BusinessRuleException("TRANSITION_DOSSIER_INTERDITE","Le dossier ne peut être soumis depuis l'état "+statut); statut=StatutDossier.SOUMIS; dateSoumission=LocalDate.now(); }
 public void verificationPossible() { if(statut!=StatutDossier.SOUMIS && statut!=StatutDossier.EN_VERIFICATION && statut!=StatutDossier.RESOUMIS) throw new BusinessRuleException("TRANSITION_DOSSIER_INTERDITE","La vérification est impossible depuis l'état "+statut); }
 public void verifierConforme() { verificationPossible(); statut=StatutDossier.CONFORME; dateVerification=LocalDate.now(); }
 public void declarerConforme() { verifierConforme(); }
 public void declarerIncomplet() { verificationPossible(); statut=StatutDossier.INCOMPLET; dateVerification=LocalDate.now(); }
 public void demanderCorrection() { verificationPossible(); statut=StatutDossier.CORRECTION_DEMANDEE; dateVerification=LocalDate.now(); }
 public void resoumettre() { if(statut!=StatutDossier.INCOMPLET && statut!=StatutDossier.CORRECTION_DEMANDEE) throw new BusinessRuleException("TRANSITION_DOSSIER_INTERDITE","Le dossier ne peut être resoumis depuis l'état "+statut); statut=StatutDossier.RESOUMIS; dateSoumission=LocalDate.now(); }
 public StatutDossier getStatut() { return statut; }
}
