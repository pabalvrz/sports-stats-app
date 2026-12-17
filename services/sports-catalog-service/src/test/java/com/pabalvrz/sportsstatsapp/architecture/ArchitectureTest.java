package com.pabalvrz.sportsstatsapp.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Enforces the service's hexagonal architecture by analyzing production classes only.
 */
@AnalyzeClasses(packages = "com.pabalvrz.sportsstatsapp", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

	private static final String BASE_PACKAGE = "com.pabalvrz.sportsstatsapp";
	private static final String DOMAIN = BASE_PACKAGE + ".domain..";
	private static final String APPLICATION = BASE_PACKAGE + ".application..";
	private static final String INFRASTRUCTURE = BASE_PACKAGE + ".infrastructure..";
	private static final String INPUT_ADAPTERS = BASE_PACKAGE + ".infrastructure.adapters.input..";
	private static final String OUTPUT_ADAPTERS = BASE_PACKAGE + ".infrastructure.adapters.output..";

	/**
	 * Keeps the domain free of Spring, JPA and Hibernate dependencies so business
	 * concepts remain independent of application and persistence frameworks.
	 */
	@ArchTest
	static final ArchRule domainIsIndependentOfFrameworks = noClasses()
			.that().resideInAPackage(DOMAIN)
			.should().dependOnClassesThat().resideInAnyPackage(
					"org.springframework..", "jakarta.persistence..", "javax.persistence..", "org.hibernate..");

	/**
	 * Prevents the domain from depending on application or infrastructure classes,
	 * preserving the inward direction of dependencies.
	 */
	@ArchTest
	static final ArchRule domainIsIndependentOfOuterLayers = noClasses()
			.that().resideInAPackage(DOMAIN)
			.should().dependOnClassesThat().resideInAnyPackage(APPLICATION, INFRASTRUCTURE);

	/**
	 * Keeps application use cases independent of infrastructure implementations;
	 * external capabilities are accessed through domain output ports.
	 */
	@ArchTest
	static final ArchRule applicationIsIndependentOfInfrastructure = noClasses()
			.that().resideInAPackage(APPLICATION)
			.should().dependOnClassesThat().resideInAPackage(INFRASTRUCTURE);

	/**
	 * Prevents input adapters from depending directly on output adapters, keeping
	 * persistence implementation details outside the REST adapter.
	 */
	@ArchTest
	static final ArchRule inputAdaptersAreIndependentOfOutputAdapters = noClasses()
			.that().resideInAPackage(INPUT_ADAPTERS)
			.should().dependOnClassesThat().resideInAPackage(OUTPUT_ADAPTERS);

	/**
	 * Prevents output adapters from depending on input adapters, keeping persistence
	 * implementations independent of REST controllers and transport DTOs.
	 */
	@ArchTest
	static final ArchRule outputAdaptersAreIndependentOfInputAdapters = noClasses()
			.that().resideInAPackage(OUTPUT_ADAPTERS)
			.should().dependOnClassesThat().resideInAPackage(INPUT_ADAPTERS);

	/**
	 * Rejects dependency cycles between the top-level domain, application and
	 * infrastructure packages. Dependencies within a single layer are allowed.
	 */
	@ArchTest
	static final ArchRule architecturalLayersAreFreeOfCycles = slices()
			.matching(BASE_PACKAGE + ".(*)..")
			.should().beFreeOfCycles();
}
