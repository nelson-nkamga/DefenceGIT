package com.enspd.soutenances.auth.domain;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!prod")
public class LogEmailService implements EmailService {
    private static final Logger LOGGER = LoggerFactory.getLogger(LogEmailService.class);

    @Override
    public void envoyerLienReinitialisation(String email, String lien) {
        LOGGER.info("Lien de réinitialisation pour {} : {}", email, lien);
    }
}
