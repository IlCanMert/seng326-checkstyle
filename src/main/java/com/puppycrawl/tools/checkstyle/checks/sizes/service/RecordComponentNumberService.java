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

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.checks.sizes.model.SizeResult;

/**
 * Service layer for record component number calculation.
 * This is the Service layer of the Strict Layered Architecture.
 * It contains only business logic and depends only on the Model layer.
 */
public final class RecordComponentNumberService {

    /**
     * Counts record components and returns a SizeResult.
     *
     * @param ast the RECORD_DEF token
     * @param max the maximum allowed components
     * @return SizeResult with the calculation result
     */
    public SizeResult calculateComponentCount(DetailAST ast, int max) {
        final DetailAST recordComponents =
            ast.findFirstToken(TokenTypes.RECORD_COMPONENTS);
        final int count = recordComponents.getChildCount(TokenTypes.RECORD_COMPONENT_DEF);
        return new SizeResult(count, max);
    }

}
