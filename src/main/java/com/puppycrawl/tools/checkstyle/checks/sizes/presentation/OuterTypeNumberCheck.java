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
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.checks.sizes.model.SizeResult;
import com.puppycrawl.tools.checkstyle.checks.sizes.service.OuterTypeNumberService;

/**
 * Presentation layer for OuterTypeNumber check.
 * This is the Presentation layer of the Strict Layered Architecture.
 * Delegates all business logic to the Service layer.
 *
 * @since 5.0
 */
@FileStatefulCheck
public class OuterTypeNumberCheck extends AbstractCheck {

    /**
     * A key is pointing to the warning message text in "messages.properties" file.
     */
    public static final String MSG_KEY = "maxOuterTypes";

    /** Service layer that handles the business logic. */
    private final OuterTypeNumberService service = new OuterTypeNumberService();

    /** Specify the maximum number of outer types allowed. */
    private int max = 1;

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
            TokenTypes.CLASS_DEF,
            TokenTypes.INTERFACE_DEF,
            TokenTypes.ENUM_DEF,
            TokenTypes.ANNOTATION_DEF,
            TokenTypes.RECORD_DEF,
        };
    }

    @Override
    public void beginTree(DetailAST ast) {
        service.beginTree();
    }

    @Override
    public void finishTree(DetailAST ast) {
        final SizeResult result = service.finishTree(max);
        if (result.isViolated()) {
            log(ast, MSG_KEY, result.getValue(), result.getMaxAllowed());
        }
    }

    @Override
    public void visitToken(DetailAST ast) {
        service.visitToken();
    }

    @Override
    public void leaveToken(DetailAST ast) {
        service.leaveToken();
    }

    /**
     * Setter to specify the maximum number of outer types allowed.
     *
     * @param max the new number.
     * @since 5.0
     */
    public void setMax(int max) {
        this.max = max;
    }

}
