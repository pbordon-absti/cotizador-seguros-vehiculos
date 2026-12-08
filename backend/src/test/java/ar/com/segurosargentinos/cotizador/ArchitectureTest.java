package ar.com.segurosargentinos.cotizador;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Spec backend 2.1 y D-02. */
@AnalyzeClasses(packages = "ar.com.segurosargentinos.cotizador", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    /** D-02: prohibido "ahora" sin Clock inyectado. */
    @ArchTest
    static final ArchRule noClockLessNow = noClasses()
        .should().callMethod(LocalDate.class, "now")
        .orShould().callMethod(LocalDateTime.class, "now")
        .orShould().callMethod(Instant.class, "now")
        .allowEmptyShould(true);

    /** 2.1: pricing no depende de nadie (vale en vacio hasta que exista). */
    @ArchTest
    static final ArchRule pricingDependsOnNobody = noClasses()
        .that().resideInAPackage("..cotizador.pricing..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "..cotizador.auth..", "..cotizador.cliente..", "..cotizador.catalogo..",
            "..cotizador.cotizacion..", "..cotizador.poliza..", "..cotizador.numeracion..",
            "..cotizador.common..")
        .allowEmptyShould(true);
}
