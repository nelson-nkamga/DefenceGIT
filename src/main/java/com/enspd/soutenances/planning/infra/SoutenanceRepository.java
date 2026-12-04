package com.enspd.soutenances.planning.infra;
import com.enspd.soutenances.planning.domain.Soutenance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SoutenanceRepository extends JpaRepository<Soutenance,Long> { List<Soutenance> findByPlanningId(Long planningId); }
