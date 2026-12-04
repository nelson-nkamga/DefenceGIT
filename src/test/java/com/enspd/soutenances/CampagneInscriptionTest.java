package com.enspd.soutenances;

import com.enspd.soutenances.campagne.api.CampagneController;
import com.enspd.soutenances.campagne.domain.Campagne;
import com.enspd.soutenances.campagne.domain.StatutCampagne;
import com.enspd.soutenances.common.domain.BusinessRuleException;
import com.enspd.soutenances.historique.domain.HistoriqueService;
import com.enspd.soutenances.sujet.domain.InscriptionService;
import com.enspd.soutenances.sujet.infra.InscriptionRepository;
import com.enspd.soutenances.utilisateur.domain.Etudiant;
import com.enspd.soutenances.utilisateur.domain.RoleUtilisateur;
import com.enspd.soutenances.utilisateur.domain.StatutCompte;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CampagneInscriptionTest {

    @Test
    void campagneTransitionsValidesEtInterdites() {
        Campagne campagne=new Campagne("Campagne 2027","2026-2027",
                LocalDate.of(2026,12,1),LocalDate.of(2027,1,15),LocalDate.of(2027,2,15),30,"Consignes");
        assertEquals(StatutCampagne.BROUILLON,campagne.getStatut());
        campagne.ouvrir(); assertEquals(StatutCampagne.OUVERTE,campagne.getStatut());
        campagne.cloturer(); assertEquals(StatutCampagne.CLOTUREE,campagne.getStatut());
        assertThrows(BusinessRuleException.class,campagne::ouvrir);
        assertThrows(BusinessRuleException.class,campagne::cloturer);
        assertThrows(BusinessRuleException.class,() -> campagne.mettreAjour("Autre","2026-2027",LocalDate.now(),LocalDate.now().plusDays(1),LocalDate.now().plusDays(2),30,null));
    }

    @Test
    void datesCampagneDoiventRespecterOrdre() {
        assertThrows(BusinessRuleException.class,() -> new Campagne("C","2027",
                LocalDate.of(2027,3,1),LocalDate.of(2027,2,1),LocalDate.of(2027,4,1),30,null));
        assertThrows(BusinessRuleException.class,() -> new Campagne("C","2027",
                LocalDate.of(2027,1,1),LocalDate.of(2027,4,1),LocalDate.of(2027,3,1),30,null));
    }

    @Test
    void inscriptionRefuseeSiCampagneFermee() {
        Campagne campagne=new Campagne("C","2027",LocalDate.now(),LocalDate.now().plusDays(20),LocalDate.now().plusDays(30),30,null);
        InscriptionRepository repo=mock(InscriptionRepository.class);
        InscriptionService service=new InscriptionService(repo,mock(HistoriqueService.class),mock(ApplicationEventPublisher.class));
        Etudiant etudiant=new Etudiant();
        etudiant.initialiser("Nom","Prenom","e@enspd.cm",null,"hash",StatutCompte.ACTIF,java.util.Set.of(RoleUtilisateur.ETUDIANT));

        BusinessRuleException exception=assertThrows(BusinessRuleException.class,() -> service.inscrire(campagne,etudiant));
        assertEquals("CAMPAGNE_FERMEE",exception.getCode());
    }

    @Test
    void inscriptionRefuseDoublon() {
        Campagne campagne=new Campagne("C","2027",LocalDate.now(),LocalDate.now().plusDays(20),LocalDate.now().plusDays(30),30,null);
        campagne.ouvrir();
        InscriptionRepository repo=mock(InscriptionRepository.class);
        Etudiant etudiant=new Etudiant();
        etudiant.initialiser("Nom","Prenom","e@enspd.cm",null,"hash",StatutCompte.ACTIF,java.util.Set.of(RoleUtilisateur.ETUDIANT));
        when(repo.findByEtudiantIdAndCampagneId(null,null)).thenReturn(Optional.of(mock(com.enspd.soutenances.sujet.domain.Inscription.class)));

        InscriptionService service=new InscriptionService(repo,mock(HistoriqueService.class),mock(ApplicationEventPublisher.class));
        BusinessRuleException exception=assertThrows(BusinessRuleException.class,() -> service.inscrire(campagne,etudiant));
        assertEquals("DEJA_INSCRIT",exception.getCode());
    }

    @Test
    void droitsCampagneEtInscription() throws Exception {
        Method creer=CampagneController.class.getMethod("creer",com.enspd.soutenances.campagne.api.CampagneDtos.CampagneRequest.class,com.enspd.soutenances.utilisateur.domain.Utilisateur.class);
        assertTrue(creer.getAnnotation(PreAuthorize.class).value().contains("CHEF_DEPARTEMENT"));

        Method inscrire=CampagneController.class.getMethod("inscrire",Long.class,com.enspd.soutenances.utilisateur.domain.Utilisateur.class);
        assertTrue(inscrire.getAnnotation(PreAuthorize.class).value().contains("ETUDIANT"));

        Method lister=CampagneController.class.getMethod("inscriptions",Long.class,String.class,String.class,String.class);
        assertTrue(lister.getAnnotation(PreAuthorize.class).value().contains("CHEF_DEPARTEMENT"));
    }
}
