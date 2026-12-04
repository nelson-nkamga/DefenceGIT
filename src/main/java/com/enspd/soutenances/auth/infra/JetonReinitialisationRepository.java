package com.enspd.soutenances.auth.infra;
import com.enspd.soutenances.auth.domain.JetonReinitialisation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface JetonReinitialisationRepository extends JpaRepository<JetonReinitialisation,Long> { Optional<JetonReinitialisation> findByTokenHash(String tokenHash); }
