package com.enspd.soutenances.encadrement.infra;
import com.enspd.soutenances.encadrement.domain.CompteRendu;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CompteRenduRepository extends JpaRepository<CompteRendu,Long> { List<CompteRendu> findByEncadrementId(Long encadrementId); }
