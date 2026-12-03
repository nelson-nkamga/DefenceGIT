package com.enspd.soutenances;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class FlywayMigrationTest {

    private static final String URL = System.getenv().getOrDefault(
            "DB_TEST_URL", "jdbc:postgresql://localhost:5432/soutenances_test");
    private static final String USERNAME = System.getenv().getOrDefault("DB_USERNAME", "soutenance");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "soutenance");

    @BeforeAll
    static void appliquerLesMigrations() {
        try (Connection ignored = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {
            Flyway flyway = Flyway.configure()
                    .cleanDisabled(false)
                    .dataSource(URL, USERNAME, PASSWORD)
                    .locations("classpath:db/migration")
                    .load();
            flyway.clean();
            flyway.migrate();
        } catch (SQLException exception) {
            assumeTrue(false, "Base PostgreSQL de test indisponible: " + exception.getMessage());
        }
    }

    @Test
    void refuseUnEmailUtilisateurEnDouble() {
        assertThrows(SQLException.class, () -> {
            try (Connection connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                 Statement statement = connection.createStatement()) {
                statement.executeUpdate("INSERT INTO utilisateur "
                        + "(nom, prenom, email, mot_de_passe_hash) VALUES "
                        + "('Test', 'Doublon', 'admin.dev@enspd.cm', 'hash-test')");
            }
        });
    }

    @Test
    void refuseDeuxSoutenancesDansLaMemeSalleQuiSeChevauchent() {
        assertThrows(SQLException.class, () -> {
            try (Connection connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                 Statement statement = connection.createStatement()) {
                connection.setAutoCommit(false);

                statement.executeUpdate("INSERT INTO campagne "
                        + "(libelle, annee_academique, statut) VALUES "
                        + "('Campagne test', '2026-2027', 'BROUILLON')");
                statement.executeUpdate("INSERT INTO planning "
                        + "(campagne_id, version, statut) SELECT id, 1, 'EN_PREPARATION' "
                        + "FROM campagne WHERE libelle = 'Campagne test'");
                statement.executeUpdate("INSERT INTO jury (statut) VALUES ('A_CONSTITUER')");
                statement.executeUpdate("INSERT INTO jury (statut) VALUES ('A_CONSTITUER')");

                statement.executeUpdate("INSERT INTO soutenance "
                        + "(planning_id, jury_id, salle_id, date_soutenance, heure_debut, heure_fin) "
                        + "SELECT p.id, j.id, s.id, DATE '2027-06-10', TIME '09:00', TIME '10:00' "
                        + "FROM planning p, jury j, salle s "
                        + "WHERE p.campagne_id = (SELECT id FROM campagne WHERE libelle = 'Campagne test') "
                        + "AND j.id = (SELECT MIN(id) FROM jury) "
                        + "AND s.nom = 'B12'");

                statement.executeUpdate("INSERT INTO soutenance "
                        + "(planning_id, jury_id, salle_id, date_soutenance, heure_debut, heure_fin) "
                        + "SELECT p.id, j.id, s.id, DATE '2027-06-10', TIME '09:30', TIME '10:30' "
                        + "FROM planning p, jury j, salle s "
                        + "WHERE p.campagne_id = (SELECT id FROM campagne WHERE libelle = 'Campagne test') "
                        + "AND j.id = (SELECT MAX(id) FROM jury) "
                        + "AND s.nom = 'B12'");

                connection.commit();
            }
        });
    }
}
