package com.enspd.soutenances.campagne.infra;

import com.enspd.soutenances.campagne.domain.Campagne;
import com.enspd.soutenances.campagne.domain.StatutCampagne;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CampagneRepository extends JpaRepository<Campagne, Long> {
    Optional<Campagne> findFirstByStatut(StatutCampagne statut);
}
