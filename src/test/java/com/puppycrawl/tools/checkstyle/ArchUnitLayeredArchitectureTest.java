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

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;

/**
 * ArchUnit tests to verify the Strict Layered Architecture
 * for Metrics and Size Violations checks.
 */
public class ArchUnitLayeredArchitectureTest {

    /** Import all classes from the metrics package. */
    private static final JavaClasses METRICS_CLASSES = new ClassFileImporter()
        .importPackages("com.puppycrawl.tools.checkstyle.checks.metrics");

    /** Import all classes from the sizes package. */
    private static final JavaClasses SIZES_CLASSES = new ClassFileImporter()
        .importPackages("com.puppycrawl.tools.checkstyle.checks.sizes");

    /**
     * Model layer must not depend on Service or Presentation (metrics).
     */
    @Test
    public void metricsModelShouldNotDependOnServiceOrPresentation() {
        noClasses()
            .that().resideInAPackage(
                "com.puppycrawl.tools.checkstyle.checks.metrics.model..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "com.puppycrawl.tools.checkstyle.checks.metrics.service..",
                "com.puppycrawl.tools.checkstyle.checks.metrics.presentation.."
            )
            .check(METRICS_CLASSES);
    }

    /**
     * Service layer must not depend on Presentation layer (metrics).
     */
    @Test
    public void metricsServiceShouldNotDependOnPresentation() {
        noClasses()
            .that().resideInAPackage(
                "com.puppycrawl.tools.checkstyle.checks.metrics.service..")
            .should().dependOnClassesThat().resideInAPackage(
                "com.puppycrawl.tools.checkstyle.checks.metrics.presentation.."
            )
            .check(METRICS_CLASSES);
    }

    /**
     * Model layer must not depend on Service or Presentation (sizes).
     */
    @Test
    public void sizesModelShouldNotDependOnServiceOrPresentation() {
        noClasses()
            .that().resideInAPackage(
                "com.puppycrawl.tools.checkstyle.checks.sizes.model..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "com.puppycrawl.tools.checkstyle.checks.sizes.service..",
                "com.puppycrawl.tools.checkstyle.checks.sizes.presentation.."
            )
            .check(SIZES_CLASSES);
    }

    /**
     * Service layer must not depend on Presentation layer (sizes).
     */
    @Test
    public void sizesServiceShouldNotDependOnPresentation() {
        noClasses()
            .that().resideInAPackage(
                "com.puppycrawl.tools.checkstyle.checks.sizes.service..")
            .should().dependOnClassesThat().resideInAPackage(
                "com.puppycrawl.tools.checkstyle.checks.sizes.presentation.."
            )
            .check(SIZES_CLASSES);
    }

    /**
     * Presentation layer must not be accessed by Service layer (metrics).
     * Confirms one-way dependency direction.
     */
    @Test
    public void metricsServiceMustNotBeAccessedFromPresentation() {
        noClasses()
            .that().resideInAPackage(
                "com.puppycrawl.tools.checkstyle.checks.metrics.service..")
            .should().dependOnClassesThat().resideInAPackage(
                "com.puppycrawl.tools.checkstyle.checks.metrics.presentation.."
            )
            .check(METRICS_CLASSES);
    }

    /**
     * Presentation layer must not be accessed by Service layer (sizes).
     * Confirms one-way dependency direction.
     */
    @Test
    public void sizesServiceMustNotBeAccessedFromPresentation() {
        noClasses()
            .that().resideInAPackage(
                "com.puppycrawl.tools.checkstyle.checks.sizes.service..")
            .should().dependOnClassesThat().resideInAPackage(
                "com.puppycrawl.tools.checkstyle.checks.sizes.presentation.."
            )
            .check(SIZES_CLASSES);
    }

}
