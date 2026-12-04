package com.enspd.soutenances.sujet.infra;
import com.enspd.soutenances.sujet.domain.DecisionSujet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DecisionSujetRepository extends JpaRepository<DecisionSujet,Long> {
 List<DecisionSujet> findBySujetIdOrderByDateDecisionDesc(Long sujetId);
}
