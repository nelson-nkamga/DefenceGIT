package com.enspd.soutenances;

import com.enspd.soutenances.campagne.domain.Campagne;
import com.enspd.soutenances.campagne.domain.StatutCampagne;
import com.enspd.soutenances.common.domain.BusinessRuleException;
import com.enspd.soutenances.dossier.domain.Dossier;
import com.enspd.soutenances.dossier.domain.StatutDossier;
import com.enspd.soutenances.jury.domain.Jury;
import com.enspd.soutenances.jury.domain.StatutJury;
import com.enspd.soutenances.planning.domain.Planning;
import com.enspd.soutenances.planning.domain.StatutPlanning;
import com.enspd.soutenances.sujet.domain.Sujet;
import com.enspd.soutenances.sujet.domain.StatutSujet;
import com.enspd.soutenances.sujet.domain.TypeDecision;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransitionEntitiesTest {

    @Test void campagneTransitionsValidesEtInterdites() {
        Campagne c = new Campagne();
        assertEquals(StatutCampagne.BROUILLON, c.getStatut());
        c.ouvrir(); assertEquals(StatutCampagne.OUVERTE, c.getStatut());
        c.cloturer(); assertEquals(StatutCampagne.CLOTUREE, c.getStatut());
        assertThrows(BusinessRuleException.class, c::ouvrir);
        assertThrows(BusinessRuleException.class, c::cloturer);
    }

    @Test void sujetSoumissionDecisionEtResoumission() {
        Sujet s = new Sujet(); s.soumettre(); assertEquals(StatutSujet.SOUMIS,s.getStatut());
        Sujet accepte = new Sujet(); accepte.soumettre(); accepte.decide(TypeDecision.ACCEPTE); assertEquals(StatutSujet.VALIDE,accepte.getStatut());
        Sujet refuse = new Sujet(); refuse.soumettre(); refuse.decide(TypeDecision.REFUSE); assertEquals(StatutSujet.REJETE,refuse.getStatut());
        Sujet mod = new Sujet(); mod.soumettre(); mod.decide(TypeDecision.MODIFICATION_DEMANDEE); assertEquals(StatutSujet.MODIFICATION_DEMANDEE,mod.getStatut()); mod.resoumettre(); assertEquals(StatutSujet.RESOUMIS,mod.getStatut());

        Sujet interditSoumission = new Sujet(); interditSoumission.soumettre(); assertThrows(BusinessRuleException.class, interditSoumission::soumettre);
        Sujet interditDecision = new Sujet(); assertThrows(BusinessRuleException.class, () -> interditDecision.decide(TypeDecision.ACCEPTE));
        Sujet interditResoumission = new Sujet(); assertThrows(BusinessRuleException.class, interditResoumission::resoumettre);

        for (StatutSujet source : new StatutSujet[]{StatutSujet.EN_EXAMEN, StatutSujet.RESOUMIS}) {
            Sujet sujet = new Sujet(); setStatut(sujet,"statut",source);
            sujet.decide(TypeDecision.ACCEPTE);
            assertEquals(StatutSujet.VALIDE,sujet.getStatut());
        }
    }

    @Test void dossierTransitionsValidesEtInterdites() {
        Dossier d = new Dossier(); d.soumettre(); assertEquals(StatutDossier.SOUMIS,d.getStatut()); d.verifierConforme(); assertEquals(StatutDossier.CONFORME,d.getStatut());

        Dossier incomplet = new Dossier(); incomplet.soumettre(); incomplet.declarerIncomplet(); assertEquals(StatutDossier.INCOMPLET,incomplet.getStatut()); incomplet.resoumettre(); assertEquals(StatutDossier.RESOUMIS,incomplet.getStatut());
        Dossier correction = new Dossier(); correction.soumettre(); correction.demanderCorrection(); assertEquals(StatutDossier.CORRECTION_DEMANDEE,correction.getStatut()); correction.resoumettre(); assertEquals(StatutDossier.RESOUMIS,correction.getStatut());

        Dossier interditSoumission = new Dossier(); interditSoumission.soumettre(); assertThrows(BusinessRuleException.class, interditSoumission::soumettre);
        Dossier interditVerification = new Dossier(); assertThrows(BusinessRuleException.class, interditVerification::verifierConforme);
        Dossier interditResoumission = new Dossier(); assertThrows(BusinessRuleException.class, interditResoumission::resoumettre);

        Dossier enExamen = new Dossier(); setStatut(enExamen,"statut",StatutDossier.EN_VERIFICATION); enExamen.demanderCorrection(); assertEquals(StatutDossier.CORRECTION_DEMANDEE,enExamen.getStatut());
    }

    @Test void planningTransitionsValidesEtInterdites() {
        Planning p = new Planning(); p.soumettre(); assertEquals(StatutPlanning.SOUMIS,p.getStatut()); p.valider(); assertEquals(StatutPlanning.VALIDE,p.getStatut()); p.publier(); assertEquals(StatutPlanning.PUBLIE,p.getStatut());

        Planning retour = new Planning(); retour.soumettre(); retour.retourner("Corriger"); assertEquals(StatutPlanning.RETOUR_CORRECTION,retour.getStatut()); retour.soumettre(); assertEquals(StatutPlanning.SOUMIS,retour.getStatut());

        assertThrows(BusinessRuleException.class, () -> new Planning().valider());
        assertThrows(BusinessRuleException.class, () -> new Planning().publier());
        Planning interdit = new Planning(); assertThrows(BusinessRuleException.class, interdit::publier); assertThrows(BusinessRuleException.class, () -> interdit.retourner("x"));
        assertThrows(BusinessRuleException.class, () -> { Planning q=new Planning(); q.soumettre(); q.soumettre(); });
    }

    @Test void juryTransitionsValidesEtInterdites() {
        Jury j=new Jury(); j.commencer(); assertEquals(StatutJury.EN_COURS,j.getStatut()); j.constituer(); assertEquals(StatutJury.CONSTITUE,j.getStatut()); j.modifier(); assertEquals(StatutJury.EN_COURS,j.getStatut());

        Jury interdit=new Jury(); assertThrows(BusinessRuleException.class, interdit::constituer); assertThrows(BusinessRuleException.class, interdit::modifier);
        interdit.commencer(); assertThrows(BusinessRuleException.class, interdit::commencer);
    }

    private static void setStatut(Object target,String fieldName,Object value) {
        try {
            Field field=target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true); field.set(target,value);
        } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
    }
}
