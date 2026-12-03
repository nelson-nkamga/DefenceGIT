package com.enspd.soutenances.common.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/sante")
public class SanteController {

    @GetMapping
    public ResponseEntity<Map<String, String>> sante() {
        return ResponseEntity.ok(Map.of("statut", "OK", "version", "0.0.1-SNAPSHOT"));
    }
}
