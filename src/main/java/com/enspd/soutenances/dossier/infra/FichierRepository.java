package com.enspd.soutenances.dossier.infra;
import com.enspd.soutenances.dossier.domain.Fichier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface FichierRepository extends JpaRepository<Fichier,Long> { Optional<Fichier> findByEmpreinteSha256(String empreinteSha256); }
