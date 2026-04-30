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

import java.util.Set;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.checks.sizes.model.SizeResult;
import com.puppycrawl.tools.checkstyle.utils.AnnotationUtil;

/**
 * Service layer for parameter number calculation.
 * This is the Service layer of the Strict Layered Architecture.
 * It contains only business logic and depends only on the Model layer.
 */
public final class ParameterNumberService {

    /**
     * Counts parameters and returns a SizeResult.
     *
     * @param ast                     the method/constructor token
     * @param max                     the maximum allowed parameters
     * @param ignoreOverriddenMethods whether to ignore overridden methods
     * @param ignoreAnnotatedBy       annotations to ignore
     * @return the size result
     */
    public SizeResult calculateParameterCount(DetailAST ast, int max,
            boolean ignoreOverriddenMethods, Set<String> ignoreAnnotatedBy) {
        final DetailAST params = ast.findFirstToken(TokenTypes.PARAMETERS);
        final int count = params.getChildCount(TokenTypes.PARAMETER_DEF);
        final int effectiveCount;
        if (shouldIgnore(ast, ignoreOverriddenMethods, ignoreAnnotatedBy)) {
            effectiveCount = 0;
        }
        else {
            effectiveCount = count;
        }
        return new SizeResult(effectiveCount, max);
    }

    /**
     * Determines whether to ignore this method/constructor.
     *
     * @param ast                     the token
     * @param ignoreOverriddenMethods whether to ignore overridden methods
     * @param ignoreAnnotatedBy       annotations to ignore
     * @return true if should be ignored
     */
    private boolean shouldIgnore(DetailAST ast, boolean ignoreOverriddenMethods,
            Set<String> ignoreAnnotatedBy) {
        return ignoreOverriddenMethods && AnnotationUtil.hasOverrideAnnotation(ast)
                || AnnotationUtil.containsAnnotation(ast, ignoreAnnotatedBy);
    }

}
