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

import java.util.ArrayDeque;
import java.util.Deque;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.checks.metrics.model.MetricResult;
import com.puppycrawl.tools.checkstyle.utils.CheckUtil;

/**
 * Service layer for boolean expression complexity calculation.
 * This is the Service layer of the Strict Layered Architecture.
 * It contains only business logic and depends only on the Model layer.
 */
public final class BooleanExpressionComplexityService {

    /** Stack of contexts. */
    private final Deque<Context> contextStack = new ArrayDeque<>();

    /** Current context. */
    private Context context = new Context(false);

    /**
     * Called when entering a method/constructor definition.
     *
     * @param ast the method definition token
     */
    public void visitMethodDef(DetailAST ast) {
        contextStack.push(context);
        final boolean check = !CheckUtil.isEqualsMethod(ast);
        context = new Context(check);
    }

    /**
     * Called when leaving a method/constructor definition.
     */
    public void leaveMethodDef() {
        context = contextStack.pop();
    }

    /**
     * Called when entering an expression.
     */
    public void visitExpr() {
        contextStack.push(context);
        context = new Context(context.isChecking());
    }

    /**
     * Called when leaving an expression.
     * Returns a MetricResult if a violation occurred, null otherwise.
     *
     * @param ast  the expression token
     * @param max  the maximum allowed boolean operators
     * @return MetricResult if violated, null otherwise
     */
    public MetricResult leaveExpr(DetailAST ast, int max) {
        final MetricResult result;
        if (context.isChecking() && context.getCount() > max) {
            result = new MetricResult(context.getCount(), max);
        }
        else {
            result = null;
        }
        context = contextStack.pop();
        return result;
    }

    /**
     * Increments the boolean operator count in the current context.
     */
    public void visitBooleanOperator() {
        context.visitBooleanOperator();
    }

    /**
     * Returns whether the current context is being checked.
     *
     * @return true if checking
     */
    public boolean isChecking() {
        return context.isChecking();
    }

    /**
     * Represents context (method/expression) in which we check complexity.
     */
    private static final class Context {

        /** Should we perform check in current context or not. */
        private final boolean checking;

        /** Count of boolean operators. */
        private int count;

        /**
         * Creates new instance.
         *
         * @param checking should we check in current context or not.
         */
        private Context(boolean checking) {
            this.checking = checking;
        }

        /**
         * Returns whether we should check in current context.
         *
         * @return true if checking
         */
        /* package */ boolean isChecking() {
            return checking;
        }

        /**
         * Returns the current boolean operator count.
         *
         * @return count
         */
        /* package */ int getCount() {
            return count;
        }

        /** Increases operator counter. */
        /* package */ void visitBooleanOperator() {
            ++count;
        }

    }

}
