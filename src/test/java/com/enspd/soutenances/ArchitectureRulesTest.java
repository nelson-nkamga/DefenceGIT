package com.enspd.soutenances;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.util.List;
import java.util.stream.Stream;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ArchitectureRulesTest {

    private static final String RACINE = "com.enspd.soutenances";
    private static final List<String> MODULES = List.of(
            "auth", "utilisateur", "campagne", "sujet", "encadrement", "dossier",
            "jury", "planning", "notification", "historique");

    @TestFactory
    Stream<DynamicTest> unModuleNAccedePasAuRepositoryDUnAutreModule() {
        JavaClasses classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(RACINE);

        return MODULES.stream().flatMap(module -> MODULES.stream()
                .filter(autre -> !autre.equals(module))
                .map(autre -> DynamicTest.dynamicTest(module + " ne depend pas de " + autre + ".*Repository", () -> {
                    ArchRule rule = noClasses()
                            .that().resideInAPackage(RACINE + "." + module + "..")
                            .should().dependOnClassesThat()
                            .resideInAPackage(RACINE + "." + autre + ".infra..");
                    rule.check(classes);
                })));
    }
}
