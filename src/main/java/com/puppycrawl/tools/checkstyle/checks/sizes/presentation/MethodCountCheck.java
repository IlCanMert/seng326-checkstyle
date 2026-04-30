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

package com.puppycrawl.tools.checkstyle.checks.sizes.presentation;

import com.puppycrawl.tools.checkstyle.FileStatefulCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.Scope;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.checks.sizes.service.MethodCountService;
import com.puppycrawl.tools.checkstyle.checks.sizes.service.MethodCountService.MethodCounter;

/**
 * Presentation layer for MethodCount check.
 * This is the Presentation layer of the Strict Layered Architecture.
 * Delegates all business logic to the Service layer.
 *
 * @since 5.3
 */
@FileStatefulCheck
public final class MethodCountCheck extends AbstractCheck {

    /** Message key for private methods. */
    public static final String MSG_PRIVATE_METHODS = "too.many.privateMethods";
    /** Message key for package methods. */
    public static final String MSG_PACKAGE_METHODS = "too.many.packageMethods";
    /** Message key for protected methods. */
    public static final String MSG_PROTECTED_METHODS = "too.many.protectedMethods";
    /** Message key for public methods. */
    public static final String MSG_PUBLIC_METHODS = "too.many.publicMethods";
    /** Message key for total methods. */
    public static final String MSG_MANY_METHODS = "too.many.methods";

    /** Default maximum number of methods. */
    private static final int DEFAULT_MAX_METHODS = 100;

    /** Service layer that handles the business logic. */
    private final MethodCountService service = new MethodCountService();

    /** Maximum private methods. */
    private int maxPrivate = DEFAULT_MAX_METHODS;
    /** Maximum package methods. */
    private int maxPackage = DEFAULT_MAX_METHODS;
    /** Maximum protected methods. */
    private int maxProtected = DEFAULT_MAX_METHODS;
    /** Maximum public methods. */
    private int maxPublic = DEFAULT_MAX_METHODS;
    /** Maximum total methods. */
    private int maxTotal = DEFAULT_MAX_METHODS;

    @Override
    public int[] getDefaultTokens() {
        return getAcceptableTokens();
    }

    @Override
    public int[] getAcceptableTokens() {
        return new int[] {
            TokenTypes.CLASS_DEF,
            TokenTypes.ENUM_CONSTANT_DEF,
            TokenTypes.ENUM_DEF,
            TokenTypes.INTERFACE_DEF,
            TokenTypes.ANNOTATION_DEF,
            TokenTypes.METHOD_DEF,
            TokenTypes.RECORD_DEF,
        };
    }

    @Override
    public int[] getRequiredTokens() {
        return new int[] {TokenTypes.METHOD_DEF};
    }

    @Override
    public void visitToken(DetailAST ast) {
        if (ast.getType() == TokenTypes.METHOD_DEF) {
            service.visitMethodDef(ast);
        }
        else {
            service.visitScopeDefinition(ast);
        }
    }

    @Override
    public void leaveToken(DetailAST ast) {
        if (MethodCountService.isScopeDefinition(ast)) {
            final MethodCounter counter = service.leaveScope();
            checkCounters(counter, ast);
        }
    }

    /**
     * Check the counters and report violations.
     *
     * @param counter the method counters to check
     * @param ast     to report violations against
     */
    private void checkCounters(MethodCounter counter, DetailAST ast) {
        checkMax(maxPrivate, counter.value(Scope.PRIVATE), MSG_PRIVATE_METHODS, ast);
        checkMax(maxPackage, counter.value(Scope.PACKAGE), MSG_PACKAGE_METHODS, ast);
        checkMax(maxProtected, counter.value(Scope.PROTECTED), MSG_PROTECTED_METHODS, ast);
        checkMax(maxPublic, counter.value(Scope.PUBLIC), MSG_PUBLIC_METHODS, ast);
        checkMax(maxTotal, counter.getTotal(), MSG_MANY_METHODS, ast);
    }

    /**
     * Utility for reporting if a maximum has been exceeded.
     *
     * @param max   the maximum allowed value
     * @param value the actual value
     * @param msg   the message to log
     * @param ast   the AST to associate with the message
     */
    private void checkMax(int max, int value, String msg, DetailAST ast) {
        if (max < value) {
            log(ast, msg, value, max);
        }
    }

    /**
     * Setter for maxPrivate.
     *
     * @param value the maximum allowed.
     * @since 5.3
     */
    public void setMaxPrivate(int value) {
        maxPrivate = value;
    }

    /**
     * Setter for maxPackage.
     *
     * @param value the maximum allowed.
     * @since 5.3
     */
    public void setMaxPackage(int value) {
        maxPackage = value;
    }

    /**
     * Setter for maxProtected.
     *
     * @param value the maximum allowed.
     * @since 5.3
     */
    public void setMaxProtected(int value) {
        maxProtected = value;
    }

    /**
     * Setter for maxPublic.
     *
     * @param value the maximum allowed.
     * @since 5.3
     */
    public void setMaxPublic(int value) {
        maxPublic = value;
    }

    /**
     * Setter for maxTotal.
     *
     * @param value the maximum allowed.
     * @since 5.3
     */
    public void setMaxTotal(int value) {
        maxTotal = value;
    }

}
