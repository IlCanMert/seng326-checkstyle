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

package com.puppycrawl.tools.checkstyle.checks.sizes.service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Map;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.Scope;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.ScopeUtil;

/**
 * Service layer for method count calculation.
 * This is the Service layer of the Strict Layered Architecture.
 * It contains only business logic and depends only on the Model layer.
 */
public final class MethodCountService {

    /** Maintains stack of counters, to support inner types. */
    private final Deque<MethodCounter> counters = new ArrayDeque<>();

    /**
     * Called when visiting a scope definition token (class, enum, etc.).
     *
     * @param ast the scope definition token
     */
    public void visitScopeDefinition(DetailAST ast) {
        counters.push(new MethodCounter(ast));
    }

    /**
     * Called when visiting a method definition token.
     *
     * @param ast the method definition token
     */
    public void visitMethodDef(DetailAST ast) {
        if (isInLatestScopeDefinition(ast)) {
            final MethodCounter actualCounter = counters.peek();
            final Scope scope = ScopeUtil.getScope(ast);
            actualCounter.increment(scope);
        }
    }

    /**
     * Called when leaving a scope definition token.
     *
     * @return the method counter for the left scope
     */
    public MethodCounter leaveScope() {
        return counters.pop();
    }

    /**
     * Checks if there is a scope definition to check and the method is inside it.
     *
     * @param methodDef the method to analyze
     * @return true if the method should be counted
     */
    private boolean isInLatestScopeDefinition(DetailAST methodDef) {
        boolean result = false;
        if (!counters.isEmpty()) {
            final DetailAST latestDefinition = counters.peek().getScopeDefinition();
            result = latestDefinition == methodDef.getParent().getParent();
        }
        return result;
    }

    /**
     * Checks if token is a scope definition (not a method).
     *
     * @param ast the token
     * @return true if scope definition
     */
    public static boolean isScopeDefinition(DetailAST ast) {
        return ast.getType() != TokenTypes.METHOD_DEF;
    }

    /**
     * Marker class for method counting.
     */
    public static final class MethodCounter {

        /** Maintains the counts. */
        private final Map<Scope, Integer> counts = new EnumMap<>(Scope.class);

        /** The surrounding scope definition. */
        private final DetailAST scopeDefinition;

        /** Tracks the total. */
        private int total;

        /**
         * Creates a new counter.
         *
         * @param scopeDefinition the surrounding scope definition
         */
        public MethodCounter(DetailAST scopeDefinition) {
            this.scopeDefinition = scopeDefinition;
        }

        /**
         * Increments to counter by one for the supplied scope.
         *
         * @param scope the scope counter to increment.
         */
        private void increment(Scope scope) {
            total++;
            counts.put(scope, 1 + value(scope));
        }

        /**
         * Gets the value of a scope counter.
         *
         * @param scope the scope counter to get the value of
         * @return the value of a scope counter
         */
        public int value(Scope scope) {
            Integer value = counts.get(scope);
            if (value == null) {
                value = 0;
            }
            return value;
        }

        /**
         * Returns the surrounding scope definition.
         *
         * @return the surrounding scope definition
         */
        public DetailAST getScopeDefinition() {
            return scopeDefinition;
        }

        /**
         * Fetches total number of methods.
         *
         * @return the total number of methods.
         */
        public int getTotal() {
            return total;
        }

    }

}
