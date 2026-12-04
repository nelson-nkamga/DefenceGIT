package com.enspd.soutenances.utilisateur.infra;

import com.enspd.soutenances.utilisateur.domain.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
    Optional<Etudiant> findByMatricule(String matricule);
}
