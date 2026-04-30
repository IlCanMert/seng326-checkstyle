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

package com.puppycrawl.tools.checkstyle.checks.metrics.presentation;

import com.puppycrawl.tools.checkstyle.FileStatefulCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.checks.metrics.model.MetricResult;
import com.puppycrawl.tools.checkstyle.checks.metrics.service.NPathComplexityService;

/**
 * Presentation layer for NPathComplexity check.
 * This is the Presentation layer of the Strict Layered Architecture.
 * Delegates all business logic to the Service layer.
 *
 * @since 3.4
 */
// -@cs[AbbreviationAsWordInName] Can't change check name
@FileStatefulCheck
public final class NPathComplexityCheck extends AbstractCheck {

    /**
     * A key is pointing to the warning message text in "messages.properties" file.
     */
    public static final String MSG_KEY = "npathComplexity";

    /** Default allowed complexity. */
    private static final int DEFAULT_MAX = 200;

    /** Service layer that handles the business logic. */
    private final NPathComplexityService service = new NPathComplexityService();

    /** Specify the maximum threshold allowed. */
    private int max = DEFAULT_MAX;

    /**
     * Setter to specify the maximum threshold allowed.
     *
     * @param max the maximum threshold
     * @since 3.4
     */
    public void setMax(int max) {
        this.max = max;
    }

    @Override
    public int[] getDefaultTokens() {
        return getRequiredTokens();
    }

    @Override
    public int[] getAcceptableTokens() {
        return getRequiredTokens();
    }

    @Override
    public int[] getRequiredTokens() {
        return new int[] {
            TokenTypes.CTOR_DEF,
            TokenTypes.METHOD_DEF,
            TokenTypes.STATIC_INIT,
            TokenTypes.INSTANCE_INIT,
            TokenTypes.LITERAL_WHILE,
            TokenTypes.LITERAL_DO,
            TokenTypes.LITERAL_FOR,
            TokenTypes.LITERAL_IF,
            TokenTypes.LITERAL_ELSE,
            TokenTypes.LITERAL_SWITCH,
            TokenTypes.CASE_GROUP,
            TokenTypes.LITERAL_TRY,
            TokenTypes.LITERAL_CATCH,
            TokenTypes.QUESTION,
            TokenTypes.LITERAL_RETURN,
            TokenTypes.LITERAL_DEFAULT,
            TokenTypes.COMPACT_CTOR_DEF,
            TokenTypes.SWITCH_RULE,
            TokenTypes.LITERAL_WHEN,
        };
    }

    @Override
    public void beginTree(DetailAST rootAST) {
        service.beginTree();
    }

    @Override
    public void visitToken(DetailAST ast) {
        switch (ast.getType()) {
            case TokenTypes.LITERAL_IF, TokenTypes.LITERAL_SWITCH,
                 TokenTypes.LITERAL_WHILE, TokenTypes.LITERAL_DO,
                 TokenTypes.LITERAL_FOR -> service.visitConditional(ast, 1);

            case TokenTypes.QUESTION -> service.visitUnitaryOperator(ast, 2);

            case TokenTypes.LITERAL_RETURN -> service.visitUnitaryOperator(ast, 0);

            case TokenTypes.LITERAL_WHEN -> service.visitWhenExpression(ast, 1);

            case TokenTypes.CASE_GROUP ->
                service.visitCaseGroup(NPathComplexityService.countCaseTokens(ast));

            case TokenTypes.SWITCH_RULE ->
                service.visitSwitchRule(NPathComplexityService.countCaseConstants(ast));

            case TokenTypes.LITERAL_ELSE -> service.visitElse();

            case TokenTypes.LITERAL_TRY,
                 TokenTypes.LITERAL_CATCH,
                 TokenTypes.LITERAL_DEFAULT -> service.visitPushOne(1);

            case TokenTypes.CTOR_DEF,
                 TokenTypes.METHOD_DEF,
                 TokenTypes.INSTANCE_INIT,
                 TokenTypes.STATIC_INIT,
                 TokenTypes.COMPACT_CTOR_DEF -> service.visitMethodDef();

            default -> {
                // do nothing
            }
        }
    }

    @Override
    public void leaveToken(DetailAST ast) {
        switch (ast.getType()) {
            case TokenTypes.LITERAL_WHILE,
                 TokenTypes.LITERAL_DO,
                 TokenTypes.LITERAL_FOR,
                 TokenTypes.LITERAL_IF,
                 TokenTypes.LITERAL_SWITCH,
                 TokenTypes.LITERAL_WHEN -> service.leaveConditional();

            case TokenTypes.LITERAL_TRY -> service.leaveMultiplyingConditional();

            case TokenTypes.LITERAL_RETURN,
                 TokenTypes.QUESTION -> service.leaveUnitaryOperator();

            case TokenTypes.LITERAL_CATCH -> service.leaveAddingConditional();

            case TokenTypes.LITERAL_DEFAULT -> service.leaveBranch();

            case TokenTypes.LITERAL_ELSE,
                 TokenTypes.CASE_GROUP,
                 TokenTypes.SWITCH_RULE -> {
                service.leaveBranch();
                service.resetBranchVisited();
            }

            case TokenTypes.CTOR_DEF,
                 TokenTypes.METHOD_DEF,
                 TokenTypes.INSTANCE_INIT,
                 TokenTypes.STATIC_INIT,
                 TokenTypes.COMPACT_CTOR_DEF -> {
                final MetricResult result = service.leaveMethodDef(max);
                if (result != null) {
                    log(ast, MSG_KEY, result.getValue(), result.getMaxAllowed());
                }
            }

            default -> {
                // do nothing
            }
        }
    }

}
