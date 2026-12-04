package com.enspd.soutenances.dossier.infra;
import com.enspd.soutenances.dossier.domain.DocumentAdministratif;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DocumentAdministratifRepository extends JpaRepository<DocumentAdministratif,Long> { List<DocumentAdministratif> findByDossierId(Long dossierId); }
