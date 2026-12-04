package com.enspd.soutenances.sujet.api;

import com.enspd.soutenances.campagne.domain.StatutCampagne;
import com.enspd.soutenances.sujet.domain.StatutInscription;

import java.time.LocalDate;

public final class InscriptionDtos {
    private InscriptionDtos() {}

    public record InscriptionReponse(Long id,Long campagneId,String campagneLibelle,
                                     String anneeAcademique,StatutCampagne campagneStatut,
                                     LocalDate dateInscription,StatutInscription statut) {}

    public record InscriptionCampagneReponse(Long id,String matricule,String nom,
                                             String prenom,String sujet,String encadreur,
                                             String statutSujet,Integer progression,
                                             String statutDossier) {}
}
