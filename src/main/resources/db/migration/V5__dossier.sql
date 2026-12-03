CREATE TABLE fichier (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom_original VARCHAR(255) NOT NULL,
    type_mime VARCHAR(100) NOT NULL,
    taille_octets BIGINT NOT NULL,
    chemin_stockage VARCHAR(500) NOT NULL,
    empreinte_sha256 VARCHAR(64) NOT NULL,
    depose_par BIGINT NOT NULL,
    depose_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_fichier_depose_par FOREIGN KEY (depose_par)
        REFERENCES utilisateur(id),
    CONSTRAINT ck_fichier_taille CHECK (taille_octets >= 0),
    CONSTRAINT uk_fichier_empreinte UNIQUE (empreinte_sha256)
);

CREATE TABLE dossier (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    inscription_id BIGINT NOT NULL,
    statut VARCHAR(30) NOT NULL DEFAULT 'NON_SOUMIS',
    date_soumission DATE,
    date_verification DATE,
    commentaire_global TEXT,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_dossier_inscription UNIQUE (inscription_id),
    CONSTRAINT fk_dossier_inscription FOREIGN KEY (inscription_id)
        REFERENCES inscription(id),
    CONSTRAINT ck_dossier_statut CHECK (statut IN (
        'NON_SOUMIS', 'SOUMIS', 'EN_VERIFICATION', 'INCOMPLET',
        'CORRECTION_DEMANDEE', 'RESOUMIS', 'CONFORME'
    ))
);

CREATE TABLE memoire (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dossier_id BIGINT NOT NULL,
    fichier_id BIGINT NOT NULL,
    version INTEGER NOT NULL,
    date_depot DATE NOT NULL DEFAULT CURRENT_DATE,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_memoire_dossier_version UNIQUE (dossier_id, version),
    CONSTRAINT fk_memoire_dossier FOREIGN KEY (dossier_id)
        REFERENCES dossier(id),
    CONSTRAINT fk_memoire_fichier FOREIGN KEY (fichier_id)
        REFERENCES fichier(id),
    CONSTRAINT ck_memoire_version CHECK (version > 0)
);

CREATE TABLE document_administratif (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dossier_id BIGINT NOT NULL,
    type_piece_id BIGINT NOT NULL,
    fichier_id BIGINT,
    statut VARCHAR(20) NOT NULL DEFAULT 'A_CONTROLER',
    commentaire TEXT,
    date_depot DATE,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_document_administratif_dossier_type UNIQUE (dossier_id, type_piece_id),
    CONSTRAINT fk_document_administratif_dossier FOREIGN KEY (dossier_id)
        REFERENCES dossier(id),
    CONSTRAINT fk_document_administratif_type_piece FOREIGN KEY (type_piece_id)
        REFERENCES type_piece(id),
    CONSTRAINT fk_document_administratif_fichier FOREIGN KEY (fichier_id)
        REFERENCES fichier(id),
    CONSTRAINT ck_document_administratif_statut CHECK (statut IN (
        'A_CONTROLER', 'CONFORME', 'NON_CONFORME', 'MANQUANT'
    ))
);
