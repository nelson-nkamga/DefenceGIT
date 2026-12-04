package com.enspd.soutenances.campagne.api;

import com.enspd.soutenances.campagne.domain.StatutCampagne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.List;

public final class CampagneDtos {
    private CampagneDtos() {}

    public record CampagneRequest(@NotBlank String libelle,@NotBlank String anneeAcademique,
                                  LocalDate dateOuverture,LocalDate dateCloture,LocalDate echeanceDepot,
                                  Integer dureeSoutenanceMin,String consignes) {}

    public record CampagneReponse(Long id,String libelle,String anneeAcademique,
                                  LocalDate dateOuverture,LocalDate dateCloture,LocalDate echeanceDepot,
                                  int dureeSoutenanceMin,String consignes,StatutCampagne statut) {}

    public record TypePieceRequest(@NotBlank String libelle,boolean obligatoire,
                                   @NotBlank String formatsAutorises,
                                   @Positive int tailleMaxMo,String modeleUrl) {}

    public record TypePieceReponse(Long id,String libelle,boolean obligatoire,
                                   String formatsAutorises,int tailleMaxMo,String modeleUrl) {}
}
