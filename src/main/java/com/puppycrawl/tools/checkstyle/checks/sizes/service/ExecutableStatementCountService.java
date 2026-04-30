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

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.checks.sizes.model.SizeResult;
import com.puppycrawl.tools.checkstyle.utils.TokenUtil;

/**
 * Service layer for executable statement count calculation.
 * This is the Service layer of the Strict Layered Architecture.
 * It contains only business logic and depends only on the Model layer.
 */
public final class ExecutableStatementCountService {

    /** Stack of method contexts. */
    private final Deque<Context> contextStack = new ArrayDeque<>();

    /** Current method context. */
    private Context context = new Context(null);

    /**
     * Resets state at the beginning of a new tree.
     */
    public void beginTree() {
        context = new Context(null);
        contextStack.clear();
    }

    /**
     * Called when visiting a container node.
     *
     * @param ast the container node
     */
    public void visitContainerNode(DetailAST ast) {
        contextStack.push(context);
        context = new Context(ast);
    }

    /**
     * Called when leaving a container node.
     *
     * @param ast the container node
     * @param max the maximum allowed count
     * @return SizeResult if violated, null otherwise
     */
    public SizeResult leaveContainerNode(DetailAST ast, int max) {
        final int count = context.getCount();
        context = contextStack.pop();
        final SizeResult result;
        if (count > max) {
            result = new SizeResult(count, max);
        }
        else {
            result = null;
        }
        return result;
    }

    /**
     * Called when visiting a statement list.
     *
     * @param ast the SLIST token
     */
    public void visitSlist(DetailAST ast) {
        final DetailAST contextAST = context.getAST();
        DetailAST parent = ast;
        while (parent != null && !isContainerNode(parent)) {
            parent = parent.getParent();
        }
        if (parent == contextAST) {
            context.addCount(ast.getChildCount() / 2);
        }
    }

    /**
     * Checks if the node is a container node.
     *
     * @param node the AST node
     * @return true if container node
     */
    public static boolean isContainerNode(DetailAST node) {
        return TokenUtil.isOfType(node, TokenTypes.METHOD_DEF,
                TokenTypes.LAMBDA, TokenTypes.CTOR_DEF, TokenTypes.INSTANCE_INIT,
                TokenTypes.STATIC_INIT, TokenTypes.COMPACT_CTOR_DEF);
    }

    /**
     * Context class to encapsulate counting information.
     */
    private static final class Context {

        /** Member AST node. */
        private final DetailAST ast;

        /** Counter for context elements. */
        private int count;

        /**
         * Creates new member context.
         *
         * @param ast member AST node.
         */
        private Context(DetailAST ast) {
            this.ast = ast;
        }

        /**
         * Increase count.
         *
         * @param addition the count increment.
         */
        /* package */ void addCount(int addition) {
            count += addition;
        }

        /**
         * Gets the member AST node.
         *
         * @return the member AST node.
         */
        /* package */ DetailAST getAST() {
            return ast;
        }

        /**
         * Gets the count.
         *
         * @return the count.
         */
        /* package */ int getCount() {
            return count;
        }

    }

}
