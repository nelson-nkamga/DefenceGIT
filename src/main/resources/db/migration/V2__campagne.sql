CREATE TABLE campagne (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    libelle VARCHAR(150) NOT NULL,
    annee_academique VARCHAR(20) NOT NULL,
    date_ouverture DATE,
    date_cloture DATE,
    echeance_depot DATE,
    duree_soutenance_min INTEGER NOT NULL DEFAULT 30,
    consignes TEXT,
    statut VARCHAR(20) NOT NULL DEFAULT 'BROUILLON',
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_campagne_statut CHECK (statut IN ('BROUILLON', 'OUVERTE', 'CLOTUREE')),
    CONSTRAINT ck_campagne_duree CHECK (duree_soutenance_min > 0)
);

CREATE UNIQUE INDEX uk_campagne_une_ouverte
    ON campagne (statut)
    WHERE statut = 'OUVERTE';

CREATE TABLE type_piece (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    campagne_id BIGINT NOT NULL,
    libelle VARCHAR(150) NOT NULL,
    obligatoire BOOLEAN NOT NULL DEFAULT FALSE,
    formats_autorises VARCHAR(255) NOT NULL,
    taille_max_mo INTEGER NOT NULL,
    modele_url VARCHAR(500),
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_type_piece_campagne FOREIGN KEY (campagne_id)
        REFERENCES campagne(id),
    CONSTRAINT ck_type_piece_taille CHECK (taille_max_mo > 0)
);
