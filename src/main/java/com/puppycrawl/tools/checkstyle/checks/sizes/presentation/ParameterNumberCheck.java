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

import java.util.Collections;
import java.util.Set;

import com.puppycrawl.tools.checkstyle.StatelessCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.checks.sizes.model.SizeResult;
import com.puppycrawl.tools.checkstyle.checks.sizes.service.ParameterNumberService;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

/**
 * Presentation layer for ParameterNumber check.
 * This is the Presentation layer of the Strict Layered Architecture.
 * It handles token visiting and violation reporting,
 * delegating all calculations to the Service layer.
 *
 * @since 3.0
 */
@StatelessCheck
public class ParameterNumberCheck extends AbstractCheck {

    /**
     * A key is pointing to the warning message text in "messages.properties" file.
     */
    public static final String MSG_KEY = "maxParam";

    /** Default maximum number of allowed parameters. */
    private static final int DEFAULT_MAX_PARAMETERS = 7;

    /** Service layer that handles the business logic. */
    private final ParameterNumberService service = new ParameterNumberService();

    /** Specify the maximum number of parameters allowed. */
    private int max = DEFAULT_MAX_PARAMETERS;

    /** Ignore number of parameters for methods with @Override annotation. */
    private boolean ignoreOverriddenMethods;

    /** Ignore methods and constructors annotated with the specified annotation(s). */
    private Set<String> ignoreAnnotatedBy = Collections.emptySet();

    /**
     * Setter to specify the maximum number of parameters allowed.
     *
     * @param max the max allowed parameters
     * @since 3.0
     */
    public void setMax(int max) {
        this.max = max;
    }

    /**
     * Setter to ignore overridden methods.
     *
     * @param ignoreOverriddenMethods set ignore overridden methods
     * @since 6.2
     */
    public void setIgnoreOverriddenMethods(boolean ignoreOverriddenMethods) {
        this.ignoreOverriddenMethods = ignoreOverriddenMethods;
    }

    /**
     * Setter to ignore annotated methods.
     *
     * @param annotationNames specified annotation(s)
     * @since 10.15.0
     */
    public void setIgnoreAnnotatedBy(String... annotationNames) {
        ignoreAnnotatedBy = Set.of(annotationNames);
    }

    @Override
    public int[] getDefaultTokens() {
        return getAcceptableTokens();
    }

    @Override
    public int[] getAcceptableTokens() {
        return new int[] {TokenTypes.METHOD_DEF, TokenTypes.CTOR_DEF};
    }

    @Override
    public int[] getRequiredTokens() {
        return CommonUtil.EMPTY_INT_ARRAY;
    }

    @Override
    public void visitToken(DetailAST ast) {
        final SizeResult result = service.calculateParameterCount(
                ast, max, ignoreOverriddenMethods, ignoreAnnotatedBy);
        if (result.isViolated()) {
            final DetailAST name = ast.findFirstToken(TokenTypes.IDENT);
            log(name, MSG_KEY, max, result.getValue());
        }
    }

}
