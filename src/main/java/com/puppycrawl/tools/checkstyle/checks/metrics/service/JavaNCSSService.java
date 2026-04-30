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
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.checks.metrics.model.MetricResult;

/**
 * Service layer for JavaNCSS calculation.
 * This is the Service layer of the Strict Layered Architecture.
 * It contains only business logic and depends only on the Model layer.
 */
// -@cs[AbbreviationAsWordInName] We can not change it as,
// check's name is a part of API (used in configurations).
public final class JavaNCSSService {

    /** List containing the stacked counters. */
    private Deque<Counter> counters;

    /**
     * Called at the beginning of a tree. Initializes counters.
     */
    public void beginTree() {
        counters = new ArrayDeque<>();
        counters.push(new Counter());
    }

    /**
     * Called when visiting a token.
     *
     * @param ast       the token
     * @param isClassOrRecord true if token is CLASS_DEF or RECORD_DEF
     * @param isMethodDef true if token is method/ctor/init definition
     * @param isCountable true if token should be counted
     */
    public void visitToken(DetailAST ast, boolean isClassOrRecord,
            boolean isMethodDef, boolean isCountable) {
        if (isClassOrRecord || isMethodDef) {
            counters.push(new Counter());
        }
        if (isCountable) {
            counters.forEach(Counter::increment);
        }
    }

    /**
     * Called when leaving a method/ctor/init definition.
     *
     * @param methodMaximum the maximum allowed NCSS for methods
     * @return MetricResult if violated, null otherwise
     */
    public MetricResult leaveMethod(int methodMaximum) {
        final Counter counter = counters.pop();
        final int count = counter.getCount();
        final MetricResult result;
        if (count > methodMaximum) {
            result = new MetricResult(count, methodMaximum);
        }
        else {
            result = null;
        }
        return result;
    }

    /**
     * Called when leaving a class definition.
     *
     * @param classMaximum the maximum allowed NCSS for classes
     * @return MetricResult if violated, null otherwise
     */
    public MetricResult leaveClass(int classMaximum) {
        final Counter counter = counters.pop();
        final int count = counter.getCount();
        final MetricResult result;
        if (count > classMaximum) {
            result = new MetricResult(count, classMaximum);
        }
        else {
            result = null;
        }
        return result;
    }

    /**
     * Called when leaving a record definition.
     *
     * @param recordMaximum the maximum allowed NCSS for records
     * @return MetricResult if violated, null otherwise
     */
    public MetricResult leaveRecord(int recordMaximum) {
        final Counter counter = counters.pop();
        final int count = counter.getCount();
        final MetricResult result;
        if (count > recordMaximum) {
            result = new MetricResult(count, recordMaximum);
        }
        else {
            result = null;
        }
        return result;
    }

    /**
     * Called at the end of the tree (file level check).
     *
     * @param fileMaximum the maximum allowed NCSS for files
     * @return MetricResult if violated, null otherwise
     */
    public MetricResult finishTree(int fileMaximum) {
        final Counter counter = counters.pop();
        final int count = counter.getCount();
        final MetricResult result;
        if (count > fileMaximum) {
            result = new MetricResult(count, fileMaximum);
        }
        else {
            result = null;
        }
        return result;
    }

    /**
     * Checks if a token is countable for the ncss metric.
     *
     * @param ast the AST
     * @return true if the token is countable
     */
    public static boolean isCountable(DetailAST ast) {
        boolean countable = true;
        final int tokenType = ast.getType();
        if (tokenType == TokenTypes.EXPR) {
            countable = isExpressionCountable(ast);
        }
        else if (tokenType == TokenTypes.VARIABLE_DEF) {
            countable = isVariableDefCountable(ast);
        }
        return countable;
    }

    /**
     * Checks if a variable definition is countable.
     *
     * @param ast the AST
     * @return true if countable
     */
    private static boolean isVariableDefCountable(DetailAST ast) {
        boolean countable = false;
        final int parentType = ast.getParent().getType();
        if (parentType == TokenTypes.SLIST
            || parentType == TokenTypes.OBJBLOCK) {
            final DetailAST prevSibling = ast.getPreviousSibling();
            countable = prevSibling == null
                    || prevSibling.getType() != TokenTypes.COMMA;
        }
        return countable;
    }

    /**
     * Checks if an expression is countable.
     *
     * @param ast the AST
     * @return true if countable
     */
    private static boolean isExpressionCountable(DetailAST ast) {
        final int parentType = ast.getParent().getType();
        return switch (parentType) {
            case TokenTypes.SLIST, TokenTypes.LABELED_STAT, TokenTypes.LITERAL_FOR,
                 TokenTypes.LITERAL_DO,
                 TokenTypes.LITERAL_WHILE, TokenTypes.LITERAL_IF, TokenTypes.LITERAL_ELSE -> {
                final DetailAST prevSibling = ast.getPreviousSibling();
                yield prevSibling == null
                        || prevSibling.getType() != TokenTypes.LPAREN;
            }
            default -> false;
        };
    }

    /**
     * Simple counter class.
     */
    private static final class Counter {

        /** The counter's internal integer. */
        private int count;

        /** Increments the counter. */
        /* package */ void increment() {
            count++;
        }

        /**
         * Gets the counter's value.
         *
         * @return the count
         */
        /* package */ int getCount() {
            return count;
        }

    }

}
