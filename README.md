# DefenceGIT

# Backend — Gestion des soutenances ENSPD

## Prérequis

- JDK 17
- Maven (ou le wrapper Maven fourni)
- PostgreSQL local sur le port 5432

Créez les bases de données :

```sql
CREATE DATABASE soutenances;
CREATE DATABASE soutenances_test;
```

Par défaut, le profil `dev` utilise l’utilisateur PostgreSQL `soutenance` et le mot de passe `soutenance`. Ils peuvent être remplacés par les variables d’environnement `DB_USERNAME` et `DB_PASSWORD`.

## Configuration

- `APP_STORAGE_PATH` : dossier de stockage des documents
- `APP_JWT_SECRET` : clé JWT (obligatoire en production, non stockée dans le dépôt)
- `DB_USERNAME` : utilisateur PostgreSQL
- `DB_PASSWORD` : mot de passe PostgreSQL

Le frontend local est autorisé via CORS sur `http://localhost:5173`.

## Démarrage

```bash
./mvnw spring-boot:run
```

L’application expose notamment :

- Santé publique : `http://localhost:8080/api/sante`
- Swagger UI : `http://localhost:8080/swagger-ui.html`
- Health Actuator : `http://localhost:8080/actuator/health`

## Vérification

```bash
./mvnw clean verify
```
