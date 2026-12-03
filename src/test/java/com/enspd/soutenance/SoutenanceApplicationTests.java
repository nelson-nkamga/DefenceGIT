package com.enspd.soutenances;

import com.enspd.soutenances.common.api.SanteController;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SoutenanceApplicationTests {

    @Test
    void santeRepondOk() {
        ResponseEntity<Map<String, String>> reponse = new SanteController().sante();

        assertEquals(200, reponse.getStatusCode().value());
        assertEquals("OK", reponse.getBody().get("statut"));
        assertEquals("0.0.1-SNAPSHOT", reponse.getBody().get("version"));
    }
}
