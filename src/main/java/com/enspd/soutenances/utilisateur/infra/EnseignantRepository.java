package com.enspd.soutenances.utilisateur.infra;

import com.enspd.soutenances.utilisateur.domain.Enseignant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {}
