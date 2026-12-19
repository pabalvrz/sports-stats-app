package com.pabalvrz.sportsstatsapp.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;
import org.springframework.web.bind.annotation.RestController;

/**
 * Enforces the service's hexagonal architecture by analyzing
 * production classes only.
 */
@AnalyzeClasses(
		packages = "com.pabalvrz.sportsstatsapp",
		importOptions = ImportOption.DoNotIncludeTests.class
)
class ArchitectureTest {

	private static final String BASE_PACKAGE =
			"com.pabalvrz.sportsstatsapp";

	private static final String DOMAIN =
			BASE_PACKAGE + ".domain..";

	private static final String APPLICATION =
			BASE_PACKAGE + ".application..";

	private static final String INFRASTRUCTURE =
			BASE_PACKAGE + ".infrastructure..";

	private static final String OUTPUT_PORTS =
			BASE_PACKAGE + ".domain.ports.out..";

	private static final String INPUT_ADAPTERS =
			BASE_PACKAGE + ".infrastructure.adapters.input..";

	private static final String OUTPUT_ADAPTERS =
			BASE_PACKAGE + ".infrastructure.adapters.output..";

	private static final String REST_CONTROLLERS =
			BASE_PACKAGE + ".infrastructure.adapters.input.rest.controller..";

	private static final String JPA_ENTITIES =
			BASE_PACKAGE + ".infrastructure.adapters.output.persistence.entity..";

	/**
	 * Keeps the domain free of Spring, JPA and Hibernate dependencies.
	 */
	@ArchTest
	static final ArchRule domainIsIndependentOfFrameworks =
			noClasses()
					.that().resideInAPackage(DOMAIN)
					.should().dependOnClassesThat()
					.resideInAnyPackage(
							"org.springframework..",
							"jakarta.persistence..",
							"javax.persistence..",
							"org.hibernate..",
							"org.apache.kafka..",
							"com.fasterxml.jackson..",
							"tools.jackson.."
					);

	/**
	 * Prevents the domain from depending on application
	 * or infrastructure classes.
	 */
	@ArchTest
	static final ArchRule domainIsIndependentOfOuterLayers =
			noClasses()
					.that().resideInAPackage(DOMAIN)
					.should().dependOnClassesThat()
					.resideInAnyPackage(
							APPLICATION,
							INFRASTRUCTURE
					);

	/**
	 * Keeps application use cases independent of
	 * infrastructure implementations.
	 */
	@ArchTest
	static final ArchRule applicationIsIndependentOfInfrastructure =
			noClasses()
					.that().resideInAPackage(APPLICATION)
					.should().dependOnClassesThat()
					.resideInAPackage(INFRASTRUCTURE);

	/**
	 * Prevents persistence and HTTP concerns from leaking
	 * into the application layer.
	 *
	 * Spring service and transaction annotations remain allowed.
	 */
	@ArchTest
	static final ArchRule applicationIsIndependentOfTechnicalDetails =
			noClasses()
					.that().resideInAPackage(APPLICATION)
					.should().dependOnClassesThat()
					.resideInAnyPackage(
							"jakarta.persistence..",
							"javax.persistence..",
							"org.hibernate..",
							"org.springframework.data..",
							"org.springframework.web..",
							"org.springframework.http.."
					);

	/**
	 * Prevents input adapters from depending directly
	 * on output adapter implementations.
	 */
	@ArchTest
	static final ArchRule inputAdaptersAreIndependentOfOutputAdapters =
			noClasses()
					.that().resideInAPackage(INPUT_ADAPTERS)
					.should().dependOnClassesThat()
					.resideInAPackage(OUTPUT_ADAPTERS);

	/**
	 * Prevents output adapters from depending directly
	 * on input adapters.
	 */
	@ArchTest
	static final ArchRule outputAdaptersAreIndependentOfInputAdapters =
			noClasses()
					.that().resideInAPackage(OUTPUT_ADAPTERS)
					.should().dependOnClassesThat()
					.resideInAPackage(INPUT_ADAPTERS);

	/**
	 * Prevents REST controllers from bypassing application
	 * use cases by accessing domain output ports directly.
	 */
	@ArchTest
	static final ArchRule controllersDoNotAccessOutputPorts =
			noClasses()
					.that().resideInAPackage(REST_CONTROLLERS)
					.should().dependOnClassesThat()
					.resideInAPackage(OUTPUT_PORTS);

	/**
	 * Ensures all JPA entities remain inside the
	 * infrastructure persistence entity package.
	 */
	@ArchTest
	static final ArchRule jpaEntitiesResideInPersistence =
			classes()
					.that().areAnnotatedWith(Entity.class)
					.should().resideInAPackage(JPA_ENTITIES);

	/**
	 * Ensures all REST controllers remain inside
	 * the infrastructure REST controller package.
	 */
	@ArchTest
	static final ArchRule restControllersResideInInputAdapters =
			classes()
					.that().areAnnotatedWith(RestController.class)
					.should().resideInAPackage(REST_CONTROLLERS);

	/**
	 * Rejects dependency cycles between top-level architectural
	 * packages. Dependencies within a single layer are allowed.
	 */
	@ArchTest
	static final ArchRule architecturalLayersAreFreeOfCycles =
			slices()
					.matching(BASE_PACKAGE + ".(*)..")
					.should().beFreeOfCycles();
}