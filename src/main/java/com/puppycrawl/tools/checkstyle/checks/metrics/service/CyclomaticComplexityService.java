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

package com.puppycrawl.tools.checkstyle.checks.metrics.service;

import java.math.BigInteger;
import java.util.ArrayDeque;
import java.util.Deque;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.checks.metrics.model.MetricResult;
import com.puppycrawl.tools.checkstyle.utils.ScopeUtil;

/**
 * Service layer for cyclomatic complexity calculation.
 * This is the Service layer of the Strict Layered Architecture.
 * It contains only business logic and depends only on the Model layer.
 */
public final class CyclomaticComplexityService {

    /** The initial current value. */
    private static final BigInteger INITIAL_VALUE = BigInteger.ONE;

    /** Stack of values - all but the current value. */
    private final Deque<BigInteger> valueStack = new ArrayDeque<>();

    /** The current value. */
    private BigInteger currentValue = INITIAL_VALUE;

    /**
     * Called when entering a method/constructor definition.
     * Pushes the current value onto the stack.
     */
    public void visitMethodDef() {
        valueStack.push(currentValue);
        currentValue = INITIAL_VALUE;
    }

    /**
     * Called when leaving a method/constructor definition.
     * Calculates and returns the metric result.
     *
     * @param max the maximum allowed complexity
     * @return the metric result for this method
     */
    public MetricResult leaveMethodDef(int max) {
        final MetricResult result = new MetricResult(currentValue.intValue(), max);
        currentValue = valueStack.pop();
        return result;
    }

    /**
     * Increments the complexity counter based on the visited token.
     *
     * @param ast                          the token being visited
     * @param switchBlockAsSingleDecisionPoint whether to treat switch as single decision
     */
    public void visitToken(DetailAST ast, boolean switchBlockAsSingleDecisionPoint) {
        if (switchBlockAsSingleDecisionPoint) {
            if (!ScopeUtil.isInBlockOf(ast, TokenTypes.LITERAL_SWITCH)) {
                incrementCurrentValue(BigInteger.ONE);
            }
        }
        else if (ast.getType() != TokenTypes.LITERAL_SWITCH) {
            incrementCurrentValue(BigInteger.ONE);
        }
    }

    /**
     * Increments the current value by the given amount.
     *
     * @param amount the amount to add
     */
    private void incrementCurrentValue(BigInteger amount) {
        currentValue = currentValue.add(amount);
    }

}
