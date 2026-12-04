package com.enspd.soutenances.jury.domain;
import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.common.domain.BusinessRuleException;
import com.enspd.soutenances.dossier.domain.Dossier;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="jury")
public class Jury extends BaseEntity {
 @OneToOne(fetch=FetchType.LAZY) @JoinColumn(name="dossier_id",unique=true) private Dossier dossier;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private StatutJury statut=StatutJury.A_CONSTITUER;
 @Column(name="date_constitution") private LocalDate dateConstitution;
 public Jury() {}
 public void commencer() { if(statut!=StatutJury.A_CONSTITUER) throw new BusinessRuleException("TRANSITION_JURY_INTERDITE","Le jury ne peut passer en cours depuis l'état "+statut); statut=StatutJury.EN_COURS; }
 public void constituer() { if(statut!=StatutJury.EN_COURS) throw new BusinessRuleException("TRANSITION_JURY_INTERDITE","Le jury ne peut être constitué depuis l'état "+statut); statut=StatutJury.CONSTITUE; dateConstitution=LocalDate.now(); }
 public void modifier() { if(statut!=StatutJury.CONSTITUE) throw new BusinessRuleException("TRANSITION_JURY_INTERDITE","La modification est impossible depuis l'état "+statut); statut=StatutJury.EN_COURS; }
 public StatutJury getStatut() { return statut; }
}
