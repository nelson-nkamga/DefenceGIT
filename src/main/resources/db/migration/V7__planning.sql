CREATE TABLE salle (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    capacite INTEGER NOT NULL,
    batiment VARCHAR(100),
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_salle_nom UNIQUE (nom),
    CONSTRAINT ck_salle_capacite CHECK (capacite >= 0)
);

CREATE TABLE planning (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    campagne_id BIGINT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    statut VARCHAR(30) NOT NULL DEFAULT 'EN_PREPARATION',
    commentaire_retour TEXT,
    date_publication DATE,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_planning_campagne_version UNIQUE (campagne_id, version),
    CONSTRAINT fk_planning_campagne FOREIGN KEY (campagne_id)
        REFERENCES campagne(id),
    CONSTRAINT ck_planning_statut CHECK (statut IN (
        'EN_PREPARATION', 'SOUMIS', 'RETOUR_CORRECTION', 'VALIDE', 'PUBLIE'
    ))
);

CREATE TABLE soutenance (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    planning_id BIGINT NOT NULL,
    jury_id BIGINT NOT NULL,
    salle_id BIGINT NOT NULL,
    date_soutenance DATE NOT NULL,
    heure_debut TIME NOT NULL,
    heure_fin TIME NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'PLANIFIEE',
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_soutenance_jury UNIQUE (jury_id),
    CONSTRAINT fk_soutenance_planning FOREIGN KEY (planning_id)
        REFERENCES planning(id),
    CONSTRAINT fk_soutenance_jury FOREIGN KEY (jury_id)
        REFERENCES jury(id),
    CONSTRAINT fk_soutenance_salle FOREIGN KEY (salle_id)
        REFERENCES salle(id),
    CONSTRAINT ck_soutenance_horaire CHECK (heure_fin > heure_debut),
    CONSTRAINT ck_soutenance_statut CHECK (statut IN ('PLANIFIEE', 'ANNULEE', 'REALISEE')),
    CONSTRAINT ex_soutenance_salle_planning_gist
        EXCLUDE USING gist (
            planning_id WITH =,
            salle_id WITH =,
            tsrange(
                (date_soutenance + heure_debut)::timestamp,
                (date_soutenance + heure_fin)::timestamp,
                '[)'
            ) WITH &&
        )
);

CREATE TABLE soutenance_membre (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    soutenance_id BIGINT NOT NULL,
    planning_id BIGINT NOT NULL,
    enseignant_id BIGINT NOT NULL,
    date_soutenance DATE NOT NULL,
    heure_debut TIME NOT NULL,
    heure_fin TIME NOT NULL,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_soutenance_membre UNIQUE (soutenance_id, planning_id, enseignant_id),
    CONSTRAINT fk_soutenance_membre_soutenance FOREIGN KEY (soutenance_id)
        REFERENCES soutenance(id),
    CONSTRAINT fk_soutenance_membre_planning FOREIGN KEY (planning_id)
        REFERENCES planning(id),
    CONSTRAINT fk_soutenance_membre_enseignant FOREIGN KEY (enseignant_id)
        REFERENCES enseignant(id),
    CONSTRAINT ck_soutenance_membre_horaire CHECK (heure_fin > heure_debut),
    CONSTRAINT ex_soutenance_membre_enseignant_planning_gist
        EXCLUDE USING gist (
            planning_id WITH =,
            enseignant_id WITH =,
            tsrange(
                (date_soutenance + heure_debut)::timestamp,
                (date_soutenance + heure_fin)::timestamp,
                '[)'
            ) WITH &&
        )
);
