package com.enspd.soutenances.dossier.infra;
import com.enspd.soutenances.dossier.domain.Memoire;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MemoireRepository extends JpaRepository<Memoire,Long> { List<Memoire> findByDossierIdOrderByVersionDesc(Long dossierId); }
