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

package com.puppycrawl.tools.checkstyle.checks.metrics.model;

/**
 * Data model representing the result of a metric calculation.
 * This is the Model layer of the Strict Layered Architecture.
 * It only holds data and has no dependencies on other layers.
 */
public final class MetricResult {

    /** The calculated metric value. */
    private final int value;

    /** The maximum allowed value. */
    private final int maxAllowed;

    /** Whether the metric exceeds the allowed threshold. */
    private final boolean violated;

    /**
     * Creates a new MetricResult.
     *
     * @param value      the calculated metric value
     * @param maxAllowed the maximum allowed value
     */
    public MetricResult(int value, int maxAllowed) {
        this.value = value;
        this.maxAllowed = maxAllowed;
        this.violated = value > maxAllowed;
    }

    /**
     * Returns the calculated metric value.
     *
     * @return metric value
     */
    public int getValue() {
        return value;
    }

    /**
     * Returns the maximum allowed value.
     *
     * @return max allowed value
     */
    public int getMaxAllowed() {
        return maxAllowed;
    }

    /**
     * Returns whether this metric result represents a violation.
     *
     * @return true if the value exceeds the allowed maximum
     */
    public boolean isViolated() {
        return violated;
    }

}
