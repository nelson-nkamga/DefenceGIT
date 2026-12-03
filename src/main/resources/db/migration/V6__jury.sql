CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE jury (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dossier_id BIGINT,
    statut VARCHAR(20) NOT NULL DEFAULT 'A_CONSTITUER',
    date_constitution DATE,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_jury_dossier UNIQUE (dossier_id),
    CONSTRAINT fk_jury_dossier FOREIGN KEY (dossier_id)
        REFERENCES dossier(id),
    CONSTRAINT ck_jury_statut CHECK (statut IN ('A_CONSTITUER', 'EN_COURS', 'CONSTITUE'))
);

CREATE TABLE membre_jury (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    jury_id BIGINT NOT NULL,
    enseignant_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_membre_jury_jury_enseignant UNIQUE (jury_id, enseignant_id),
    CONSTRAINT fk_membre_jury_jury FOREIGN KEY (jury_id)
        REFERENCES jury(id),
    CONSTRAINT fk_membre_jury_enseignant FOREIGN KEY (enseignant_id)
        REFERENCES enseignant(id),
    CONSTRAINT ck_membre_jury_role CHECK (role IN (
        'PRESIDENT', 'RAPPORTEUR', 'EXAMINATEUR', 'ENCADREUR'
    ))
);

CREATE TABLE indisponibilite (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    enseignant_id BIGINT NOT NULL,
    jour DATE NOT NULL,
    heure_debut TIME NOT NULL,
    heure_fin TIME NOT NULL,
    motif VARCHAR(255),
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_indisponibilite_enseignant FOREIGN KEY (enseignant_id)
        REFERENCES enseignant(id),
    CONSTRAINT ck_indisponibilite_horaire CHECK (heure_fin > heure_debut)
);
