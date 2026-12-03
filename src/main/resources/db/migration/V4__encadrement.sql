CREATE TABLE encadrement (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sujet_id BIGINT NOT NULL,
    enseignant_id BIGINT NOT NULL,
    progression INTEGER NOT NULL DEFAULT 0,
    date_debut DATE,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_encadrement_sujet UNIQUE (sujet_id),
    CONSTRAINT fk_encadrement_sujet FOREIGN KEY (sujet_id)
        REFERENCES sujet(id),
    CONSTRAINT fk_encadrement_enseignant FOREIGN KEY (enseignant_id)
        REFERENCES enseignant(id),
    CONSTRAINT ck_encadrement_progression CHECK (progression BETWEEN 0 AND 100)
);

CREATE TABLE jalon (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    encadrement_id BIGINT NOT NULL,
    libelle VARCHAR(150) NOT NULL,
    date_cible DATE,
    statut VARCHAR(20) NOT NULL DEFAULT 'A_FAIRE',
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_jalon_encadrement FOREIGN KEY (encadrement_id)
        REFERENCES encadrement(id),
    CONSTRAINT ck_jalon_statut CHECK (statut IN ('A_FAIRE', 'EN_COURS', 'TERMINE', 'ANNULE'))
);

CREATE TABLE compte_rendu (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    encadrement_id BIGINT NOT NULL,
    date_reunion DATE NOT NULL,
    contenu TEXT NOT NULL,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_compte_rendu_encadrement FOREIGN KEY (encadrement_id)
        REFERENCES encadrement(id)
);
