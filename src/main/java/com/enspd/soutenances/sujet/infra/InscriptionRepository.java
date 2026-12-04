package com.enspd.soutenances.sujet.infra;

import com.enspd.soutenances.sujet.domain.Inscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InscriptionRepository extends JpaRepository<Inscription,Long> {
    Optional<Inscription> findByEtudiantIdAndCampagneId(Long etudiantId,Long campagneId);
    List<Inscription> findByCampagneId(Long campagneId);
    List<Inscription> findByEtudiantId(Long etudiantId);
}
