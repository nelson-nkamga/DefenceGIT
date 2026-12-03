CREATE TABLE inscription (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    etudiant_id BIGINT NOT NULL,
    campagne_id BIGINT NOT NULL,
    date_inscription DATE NOT NULL DEFAULT CURRENT_DATE,
    statut VARCHAR(20) NOT NULL DEFAULT 'INSCRIT',
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_inscription_etudiant_campagne UNIQUE (etudiant_id, campagne_id),
    CONSTRAINT fk_inscription_etudiant FOREIGN KEY (etudiant_id)
        REFERENCES etudiant(id),
    CONSTRAINT fk_inscription_campagne FOREIGN KEY (campagne_id)
        REFERENCES campagne(id),
    CONSTRAINT ck_inscription_statut CHECK (statut IN ('INSCRIT', 'ANNULEE'))
);

CREATE TABLE sujet (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    inscription_id BIGINT NOT NULL,
    enseignant_encadreur_id BIGINT,
    titre VARCHAR(255) NOT NULL,
    resume TEXT NOT NULL,
    mots_cles VARCHAR(500),
    date_soumission DATE,
    statut VARCHAR(30) NOT NULL DEFAULT 'BROUILLON',
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_sujet_inscription FOREIGN KEY (inscription_id)
        REFERENCES inscription(id),
    CONSTRAINT fk_sujet_enseignant_encadreur FOREIGN KEY (enseignant_encadreur_id)
        REFERENCES enseignant(id),
    CONSTRAINT ck_sujet_statut CHECK (statut IN (
        'BROUILLON', 'SOUMIS', 'EN_EXAMEN', 'MODIFICATION_DEMANDEE',
        'RESOUMIS', 'VALIDE', 'REJETE'
    ))
);

CREATE UNIQUE INDEX uk_sujet_actif_par_inscription
    ON sujet (inscription_id)
    WHERE statut <> 'REJETE';

CREATE TABLE decision_sujet (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sujet_id BIGINT NOT NULL,
    enseignant_id BIGINT NOT NULL,
    decision VARCHAR(30) NOT NULL,
    commentaire TEXT,
    date_decision DATE NOT NULL DEFAULT CURRENT_DATE,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_decision_sujet_sujet FOREIGN KEY (sujet_id)
        REFERENCES sujet(id),
    CONSTRAINT fk_decision_sujet_enseignant FOREIGN KEY (enseignant_id)
        REFERENCES enseignant(id),
    CONSTRAINT ck_decision_sujet CHECK (decision IN (
        'ACCEPTE', 'REFUSE', 'MODIFICATION_DEMANDEE'
    ))
);
