package com.enspd.soutenances.encadrement.infra;
import com.enspd.soutenances.encadrement.domain.Jalon;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface JalonRepository extends JpaRepository<Jalon,Long> { List<Jalon> findByEncadrementId(Long encadrementId); }
