package com.enspd.soutenances.dossier.infra;
import com.enspd.soutenances.dossier.domain.Dossier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface DossierRepository extends JpaRepository<Dossier,Long> { Optional<Dossier> findByInscriptionId(Long inscriptionId); }
