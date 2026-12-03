CREATE TABLE utilisateur (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    mot_de_passe_hash VARCHAR(255) NOT NULL,
    statut_compte VARCHAR(20) NOT NULL DEFAULT 'ACTIF',
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_utilisateur_email UNIQUE (email),
    CONSTRAINT ck_utilisateur_statut_compte CHECK (statut_compte IN ('ACTIF', 'INACTIF', 'SUSPENDU'))
);

CREATE TABLE utilisateur_role (
    utilisateur_id BIGINT NOT NULL,
    role VARCHAR(30) NOT NULL,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_utilisateur_role PRIMARY KEY (utilisateur_id, role),
    CONSTRAINT fk_utilisateur_role_utilisateur FOREIGN KEY (utilisateur_id)
        REFERENCES utilisateur(id),
    CONSTRAINT ck_utilisateur_role CHECK (role IN (
        'ETUDIANT', 'ENCADREUR', 'SECRETAIRE',
        'CHEF_DEPARTEMENT', 'RESPONSABLE_SOUTENANCES', 'ADMINISTRATEUR'
    ))
);

CREATE TABLE etudiant (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    utilisateur_id BIGINT NOT NULL,
    matricule VARCHAR(50) NOT NULL,
    filiere VARCHAR(100) NOT NULL,
    niveau VARCHAR(50) NOT NULL,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_etudiant_utilisateur UNIQUE (utilisateur_id),
    CONSTRAINT uk_etudiant_matricule UNIQUE (matricule),
    CONSTRAINT fk_etudiant_utilisateur FOREIGN KEY (utilisateur_id)
        REFERENCES utilisateur(id)
);

CREATE TABLE enseignant (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    utilisateur_id BIGINT NOT NULL,
    grade VARCHAR(100),
    specialite VARCHAR(150),
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_enseignant_utilisateur UNIQUE (utilisateur_id),
    CONSTRAINT fk_enseignant_utilisateur FOREIGN KEY (utilisateur_id)
        REFERENCES utilisateur(id)
);

CREATE TABLE refresh_token (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    utilisateur_id BIGINT NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    expire_le TIMESTAMPTZ NOT NULL,
    revoque_le TIMESTAMPTZ,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_refresh_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_refresh_token_utilisateur FOREIGN KEY (utilisateur_id)
        REFERENCES utilisateur(id)
);

CREATE TABLE jeton_reinitialisation (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    utilisateur_id BIGINT NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    expire_le TIMESTAMPTZ NOT NULL,
    utilise_le TIMESTAMPTZ,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_jeton_reinitialisation_hash UNIQUE (token_hash),
    CONSTRAINT fk_jeton_reinitialisation_utilisateur FOREIGN KEY (utilisateur_id)
        REFERENCES utilisateur(id)
);
