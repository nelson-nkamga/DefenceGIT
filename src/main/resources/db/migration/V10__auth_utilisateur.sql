ALTER TABLE utilisateur
    ADD COLUMN telephone VARCHAR(30),
    ADD COLUMN tentative_echec INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN verrouille_jusqua TIMESTAMPTZ;

ALTER TABLE utilisateur DROP CONSTRAINT ck_utilisateur_statut_compte;
UPDATE utilisateur SET statut_compte = 'DESACTIVE'
WHERE statut_compte IN ('INACTIF', 'SUSPENDU');
ALTER TABLE utilisateur ALTER COLUMN statut_compte SET DEFAULT 'EN_ATTENTE';
ALTER TABLE utilisateur ADD CONSTRAINT ck_utilisateur_statut_compte
    CHECK (statut_compte IN ('EN_ATTENTE', 'ACTIF', 'DESACTIVE'));

ALTER TABLE refresh_token
    ADD COLUMN remplace_par_hash VARCHAR(255);

ALTER TABLE jeton_reinitialisation
    ADD COLUMN remplace_ou_reutilise BOOLEAN NOT NULL DEFAULT FALSE;
