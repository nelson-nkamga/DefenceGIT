package com.enspd.soutenances.sujet.infra;
import com.enspd.soutenances.sujet.domain.Sujet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SujetRepository extends JpaRepository<Sujet,Long> {
 List<Sujet> findByInscriptionId(Long inscriptionId);
}
