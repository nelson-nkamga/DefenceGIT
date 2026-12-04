package com.enspd.soutenances.jury.infra;
import com.enspd.soutenances.jury.domain.Indisponibilite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface IndisponibiliteRepository extends JpaRepository<Indisponibilite,Long> { List<Indisponibilite> findByEnseignantId(Long enseignantId); }
