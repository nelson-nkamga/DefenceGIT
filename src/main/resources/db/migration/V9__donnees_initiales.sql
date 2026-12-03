-- Les comptes suivants sont réservés au développement.
-- Mot de passe de développement commun: password
INSERT INTO salle (nom, capacite, batiment) VALUES
    ('B12', 30, 'Bloc B'),
    ('B14', 40, 'Bloc B'),
    ('Amphi A', 200, 'Bloc Administratif');

INSERT INTO utilisateur (nom, prenom, email, mot_de_passe_hash, statut_compte)
VALUES
    ('Dev', 'Administrateur', 'admin.dev@enspd.cm', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIF'),
    ('Dev', 'Etudiant', 'etudiant.dev@enspd.cm', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIF'),
    ('Dev', 'Encadreur', 'encadreur.dev@enspd.cm', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIF'),
    ('Dev', 'Secretaire', 'secretaire.dev@enspd.cm', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIF'),
    ('Dev', 'Chef', 'chef.dev@enspd.cm', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIF'),
    ('Dev', 'Responsable', 'responsable.dev@enspd.cm', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIF');

INSERT INTO utilisateur_role (utilisateur_id, role)
SELECT id, 'ADMINISTRATEUR' FROM utilisateur WHERE email = 'admin.dev@enspd.cm'
UNION ALL
SELECT id, 'ETUDIANT' FROM utilisateur WHERE email = 'etudiant.dev@enspd.cm'
UNION ALL
SELECT id, 'ENCADREUR' FROM utilisateur WHERE email = 'encadreur.dev@enspd.cm'
UNION ALL
SELECT id, 'SECRETAIRE' FROM utilisateur WHERE email = 'secretaire.dev@enspd.cm'
UNION ALL
SELECT id, 'CHEF_DEPARTEMENT' FROM utilisateur WHERE email = 'chef.dev@enspd.cm'
UNION ALL
SELECT id, 'RESPONSABLE_SOUTENANCES' FROM utilisateur WHERE email = 'responsable.dev@enspd.cm';

INSERT INTO enseignant (utilisateur_id, grade, specialite)
SELECT id, 'Développement', 'Informatique'
FROM utilisateur
WHERE email = 'encadreur.dev@enspd.cm';
