package com.enspd.soutenances.jury.infra;
import com.enspd.soutenances.jury.domain.Jury;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface JuryRepository extends JpaRepository<Jury,Long> { Optional<Jury> findByDossierId(Long dossierId); }
