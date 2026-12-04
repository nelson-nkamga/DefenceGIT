package com.enspd.soutenances.jury.infra;
import com.enspd.soutenances.jury.domain.MembreJury;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MembreJuryRepository extends JpaRepository<MembreJury,Long> { List<MembreJury> findByJuryId(Long juryId); }
