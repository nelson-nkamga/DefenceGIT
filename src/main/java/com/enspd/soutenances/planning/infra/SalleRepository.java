package com.enspd.soutenances.planning.infra;
import com.enspd.soutenances.planning.domain.Salle;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SalleRepository extends JpaRepository<Salle,Long> {}
