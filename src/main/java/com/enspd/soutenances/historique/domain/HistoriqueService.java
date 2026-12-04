package com.enspd.soutenances.historique.domain;

import com.enspd.soutenances.historique.infra.HistoriqueRepository;
import com.enspd.soutenances.utilisateur.domain.Utilisateur;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class HistoriqueService {
    private final HistoriqueRepository repository;

    public HistoriqueService(HistoriqueRepository repository) {
        this.repository = repository;
    }

    public void enregistrer(Utilisateur auteur, String action, String typeObjet,
                            Long idObjet, String commentaire) {
        repository.save(new Historique(auteur, action, typeObjet, idObjet, commentaire));
    }
}
