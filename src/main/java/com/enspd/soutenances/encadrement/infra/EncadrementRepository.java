package com.enspd.soutenances.encadrement.infra;
import com.enspd.soutenances.encadrement.domain.Encadrement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface EncadrementRepository extends JpaRepository<Encadrement,Long> { Optional<Encadrement> findBySujetId(Long sujetId); }
