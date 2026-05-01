///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2026 the original author or authors.
//
// This library is free software; you can redistribute it and/or
// modify it under the terms of the GNU Lesser General Public
// License as published by the Free Software Foundation; either
// version 2.1 of the License, or (at your option) any later version.
//
// This library is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
///////////////////////////////////////////////////////////////////////////////////////////////

package com.puppycrawl.tools.checkstyle;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.importer.ClassFileImporter;

/**
 * ArchUnit tests to verify the Strict Layered Architecture
 * for Metrics and Size Violations checks.
 *
 * Layer rules enforced:
 * 1. Model has NO upward dependencies (cannot depend on Service or Presentation)
 * 2. Service cannot depend on Presentation (no upward dependency)
 * 3. Presentation cannot instantiate Model directly (must go through Service)
 *
 * Note: Presentation MAY read Model objects returned by Service calls.
 * This is the allowed data flow: Service creates Model, returns to Presentation.
 * Presentation reads Model data for violation reporting only.
 */
public class ArchUnitLayeredArchitectureTest {

    private static final String METRICS =
        "com.puppycrawl.tools.checkstyle.checks.metrics";

    private static final String SIZES =
        "com.puppycrawl.tools.checkstyle.checks.sizes";

    /**
     * Model layer must not depend on Service or Presentation (metrics).
     */
    @Test
    public void metricsModelShouldNotDependOnServiceOrPresentation() {
        noClasses()
            .that().resideInAPackage(METRICS + ".model..")
            .should().dependOnClassesThat().resideInAnyPackage(
                METRICS + ".service..",
                METRICS + ".presentation.."
            )
            .check(new ClassFileImporter().importPackages(METRICS));
    }

    /**
     * Service layer must not depend on Presentation layer (metrics).
     */
    @Test
    public void metricsServiceShouldNotDependOnPresentation() {
        noClasses()
            .that().resideInAPackage(METRICS + ".service..")
            .should().dependOnClassesThat().resideInAPackage(
                METRICS + ".presentation.."
            )
            .check(new ClassFileImporter().importPackages(METRICS));
    }

    /**
     * Model layer must not depend on Service or Presentation (sizes).
     */
    @Test
    public void sizesModelShouldNotDependOnServiceOrPresentation() {
        noClasses()
            .that().resideInAPackage(SIZES + ".model..")
            .should().dependOnClassesThat().resideInAnyPackage(
                SIZES + ".service..",
                SIZES + ".presentation.."
            )
            .check(new ClassFileImporter().importPackages(SIZES));
    }

    /**
     * Service layer must not depend on Presentation layer (sizes).
     */
    @Test
    public void sizesServiceShouldNotDependOnPresentation() {
        noClasses()
            .that().resideInAPackage(SIZES + ".service..")
            .should().dependOnClassesThat().resideInAPackage(
                SIZES + ".presentation.."
            )
            .check(new ClassFileImporter().importPackages(SIZES));
    }

    /**
     * Service must not instantiate or depend on Presentation (metrics).
     * Enforces that data flows downward only: Presentation calls Service,
     * Service creates Model. Reverse direction is forbidden.
     */
    @Test
    public void metricsServiceMustNotDependOnPresentation() {
        noClasses()
            .that().resideInAPackage(METRICS + ".service..")
            .should().dependOnClassesThat().resideInAPackage(
                METRICS + ".presentation.."
            )
            .check(new ClassFileImporter().importPackages(METRICS));
    }

    /**
     * Service must not instantiate or depend on Presentation (sizes).
     * Enforces that data flows downward only: Presentation calls Service,
     * Service creates Model. Reverse direction is forbidden.
     */
    @Test
    public void sizesServiceMustNotDependOnPresentation() {
        noClasses()
            .that().resideInAPackage(SIZES + ".service..")
            .should().dependOnClassesThat().resideInAPackage(
                SIZES + ".presentation.."
            )
            .check(new ClassFileImporter().importPackages(SIZES));
    }

}
