package com.enspd.soutenances.auth.domain;

public interface EmailService {
    void envoyerLienReinitialisation(String email, String lien);
}
