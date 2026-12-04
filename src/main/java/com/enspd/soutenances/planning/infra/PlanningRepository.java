package com.enspd.soutenances.planning.infra;
import com.enspd.soutenances.planning.domain.Planning;
import com.enspd.soutenances.planning.domain.StatutPlanning;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PlanningRepository extends JpaRepository<Planning,Long> { List<Planning> findByCampagneIdAndStatut(Long campagneId,StatutPlanning statut); }
