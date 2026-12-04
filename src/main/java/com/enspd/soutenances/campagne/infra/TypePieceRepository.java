package com.enspd.soutenances.campagne.infra;

import com.enspd.soutenances.campagne.domain.TypePiece;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TypePieceRepository extends JpaRepository<TypePiece, Long> {
    List<TypePiece> findByCampagneId(Long campagneId);
}
