package com.enspd.soutenances.historique.infra;
import com.enspd.soutenances.historique.domain.Historique;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface HistoriqueRepository extends JpaRepository<Historique,Long> { List<Historique> findByTypeObjetAndIdObjetOrderByDateActionDesc(String typeObjet,Long idObjet); }
