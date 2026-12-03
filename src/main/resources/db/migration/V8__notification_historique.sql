CREATE TABLE notification (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    utilisateur_id BIGINT NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(30) NOT NULL,
    lue BOOLEAN NOT NULL DEFAULT FALSE,
    date_creation TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_notification_utilisateur FOREIGN KEY (utilisateur_id)
        REFERENCES utilisateur(id)
);

CREATE TABLE historique (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    auteur_id BIGINT,
    action VARCHAR(100) NOT NULL,
    type_objet VARCHAR(100) NOT NULL,
    id_objet BIGINT NOT NULL,
    date_action TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    commentaire TEXT,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_historique_auteur FOREIGN KEY (auteur_id)
        REFERENCES utilisateur(id)
);
