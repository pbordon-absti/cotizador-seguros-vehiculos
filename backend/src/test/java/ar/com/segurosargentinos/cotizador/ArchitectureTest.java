package ar.com.segurosargentinos.cotizador;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;

/** Spec backend 2.1 y D-02. */
@AnalyzeClasses(packages = "ar.com.segurosargentinos.cotizador", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    /** D-02: prohibido "ahora" sin Clock inyectado. */
    @ArchTest
    static final ArchRule noClockLessNow = noClasses()
        .should().callMethod(LocalDate.class, "now")
        .orShould().callMethod(LocalDateTime.class, "now")
        .orShould().callMethod(Instant.class, "now")
        .orShould().callMethod(OffsetDateTime.class, "now")
        .orShould().callMethod(ZonedDateTime.class, "now")
        .orShould().callMethod(System.class, "currentTimeMillis")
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

    /** 2.1: web -> service -> repository; web nunca habla con repository. */
    @ArchTest
    static final ArchRule webDoesNotTalkToRepository = noClasses()
        .that().resideInAPackage("..web..")
        .should().dependOnClassesThat().resideInAPackage("..repository..")
        .allowEmptyShould(true);

    /** 2.1: las capas internas no dependen de las externas. */
    @ArchTest
    static final ArchRule lowerLayersDoNotDependOnUpperOnes = noClasses()
        .that().resideInAPackage("..repository..")
        .should().dependOnClassesThat().resideInAnyPackage("..service..", "..web..")
        .orShould().dependOnClassesThat().resideInAPackage("..web..")
        .allowEmptyShould(true);

    /** D-27: documento no accede a datos ni depende de la capa web. */
    @ArchTest
    static final ArchRule documentoDoesNotDependOnRepositoryNorWeb = noClasses()
        .that().resideInAPackage("..cotizador.documento..")
        .should().dependOnClassesThat().resideInAnyPackage("..repository..", "..web..")
        .allowEmptyShould(true);

    @ArchTest
    static final ArchRule serviceDoesNotDependOnWeb = noClasses()
        .that().resideInAPackage("..service..")
        .should().dependOnClassesThat().resideInAPackage("..web..")
        .allowEmptyShould(true);
}
