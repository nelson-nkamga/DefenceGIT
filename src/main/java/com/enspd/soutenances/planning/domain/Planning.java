package com.enspd.soutenances.planning.domain;
import com.enspd.soutenances.campagne.domain.Campagne;
import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.common.domain.BusinessRuleException;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="planning",uniqueConstraints=@UniqueConstraint(name="uk_planning_campagne_version",columnNames={"campagne_id","version"}))
public class Planning extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="campagne_id",nullable=false) private Campagne campagne;
 @Column(nullable=false) private int version=1;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private StatutPlanning statut=StatutPlanning.EN_PREPARATION;
 @Column(name="commentaire_retour",columnDefinition="text") private String commentaireRetour;
 @Column(name="date_publication") private LocalDate datePublication;
 public Planning() {}
 public void soumettre() { if(statut!=StatutPlanning.EN_PREPARATION && statut!=StatutPlanning.RETOUR_CORRECTION) throw new BusinessRuleException("TRANSITION_PLANNING_INTERDITE","Le planning ne peut être soumis depuis l'état "+statut); statut=StatutPlanning.SOUMIS; }
 public void valider() { if(statut!=StatutPlanning.SOUMIS) throw new BusinessRuleException("TRANSITION_PLANNING_INTERDITE","Le planning ne peut être validé depuis l'état "+statut); statut=StatutPlanning.VALIDE; }
 public void retourner(String motif) { if(statut!=StatutPlanning.SOUMIS) throw new BusinessRuleException("TRANSITION_PLANNING_INTERDITE","Le planning ne peut être retourné depuis l'état "+statut); statut=StatutPlanning.RETOUR_CORRECTION; commentaireRetour=motif; }
 public void publier() { if(statut!=StatutPlanning.VALIDE) throw new BusinessRuleException("TRANSITION_PLANNING_INTERDITE","Le planning ne peut être publié depuis l'état "+statut); statut=StatutPlanning.PUBLIE; datePublication=LocalDate.now(); }
 public StatutPlanning getStatut() { return statut; }
}
