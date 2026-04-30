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
import com.puppycrawl.tools.checkstyle.checks.metrics.service.JavaNCSSService;

/**
 * Presentation layer for JavaNCSS check.
 * This is the Presentation layer of the Strict Layered Architecture.
 * Delegates all business logic to the Service layer.
 *
 * @since 3.5
 */
// -@cs[AbbreviationAsWordInName] We can not change it as,
// check's name is a part of API (used in configurations).
@FileStatefulCheck
public class JavaNCSSCheck extends AbstractCheck {

    /** Message key for method violations. */
    public static final String MSG_METHOD = "ncss.method";

    /** Message key for class violations. */
    public static final String MSG_CLASS = "ncss.class";

    /** Message key for record violations. */
    public static final String MSG_RECORD = "ncss.record";

    /** Message key for file violations. */
    public static final String MSG_FILE = "ncss.file";

    /** Default constant for max file ncss. */
    private static final int FILE_MAX_NCSS = 2000;

    /** Default constant for max class ncss. */
    private static final int CLASS_MAX_NCSS = 1500;

    /** Default constant for max record ncss. */
    private static final int RECORD_MAX_NCSS = 150;

    /** Default constant for max method ncss. */
    private static final int METHOD_MAX_NCSS = 50;

    /** Service layer that handles the business logic. */
    private final JavaNCSSService service = new JavaNCSSService();

    /** Maximum allowed number of non commenting lines in a file. */
    private int fileMaximum = FILE_MAX_NCSS;

    /** Maximum allowed number of non commenting lines in a class. */
    private int classMaximum = CLASS_MAX_NCSS;

    /** Maximum allowed number of non commenting lines in a record. */
    private int recordMaximum = RECORD_MAX_NCSS;

    /** Maximum allowed number of non commenting lines in a method. */
    private int methodMaximum = METHOD_MAX_NCSS;

    @Override
    public int[] getDefaultTokens() {
        return getRequiredTokens();
    }

    @Override
    public int[] getRequiredTokens() {
        return new int[] {
            TokenTypes.CLASS_DEF,
            TokenTypes.INTERFACE_DEF,
            TokenTypes.METHOD_DEF,
            TokenTypes.CTOR_DEF,
            TokenTypes.INSTANCE_INIT,
            TokenTypes.STATIC_INIT,
            TokenTypes.PACKAGE_DEF,
            TokenTypes.IMPORT,
            TokenTypes.VARIABLE_DEF,
            TokenTypes.CTOR_CALL,
            TokenTypes.SUPER_CTOR_CALL,
            TokenTypes.LITERAL_IF,
            TokenTypes.LITERAL_ELSE,
            TokenTypes.LITERAL_WHILE,
            TokenTypes.LITERAL_DO,
            TokenTypes.LITERAL_FOR,
            TokenTypes.LITERAL_SWITCH,
            TokenTypes.LITERAL_BREAK,
            TokenTypes.LITERAL_CONTINUE,
            TokenTypes.LITERAL_RETURN,
            TokenTypes.LITERAL_THROW,
            TokenTypes.LITERAL_SYNCHRONIZED,
            TokenTypes.LITERAL_CATCH,
            TokenTypes.LITERAL_FINALLY,
            TokenTypes.EXPR,
            TokenTypes.LABELED_STAT,
            TokenTypes.LITERAL_CASE,
            TokenTypes.LITERAL_DEFAULT,
            TokenTypes.RECORD_DEF,
            TokenTypes.COMPACT_CTOR_DEF,
        };
    }

    @Override
    public int[] getAcceptableTokens() {
        return getRequiredTokens();
    }

    @Override
    public void beginTree(DetailAST rootAST) {
        service.beginTree();
    }

    @Override
    public void visitToken(DetailAST ast) {
        final int tokenType = ast.getType();
        final boolean isClassOrRecord = tokenType == TokenTypes.CLASS_DEF
                || tokenType == TokenTypes.RECORD_DEF;
        final boolean isMethodDef = isMethodOrCtorOrInitDefinition(tokenType);
        final boolean isCountable = JavaNCSSService.isCountable(ast);
        service.visitToken(ast, isClassOrRecord, isMethodDef, isCountable);
    }

    @Override
    public void leaveToken(DetailAST ast) {
        final int tokenType = ast.getType();
        if (isMethodOrCtorOrInitDefinition(tokenType)) {
            final MetricResult result = service.leaveMethod(methodMaximum);
            if (result != null) {
                log(ast, MSG_METHOD, result.getValue(), result.getMaxAllowed());
            }
        }
        else if (tokenType == TokenTypes.CLASS_DEF) {
            final MetricResult result = service.leaveClass(classMaximum);
            if (result != null) {
                log(ast, MSG_CLASS, result.getValue(), result.getMaxAllowed());
            }
        }
        else if (tokenType == TokenTypes.RECORD_DEF) {
            final MetricResult result = service.leaveRecord(recordMaximum);
            if (result != null) {
                log(ast, MSG_RECORD, result.getValue(), result.getMaxAllowed());
            }
        }
    }

    @Override
    public void finishTree(DetailAST rootAST) {
        final MetricResult result = service.finishTree(fileMaximum);
        if (result != null) {
            log(rootAST, MSG_FILE, result.getValue(), result.getMaxAllowed());
        }
    }

    /**
     * Setter for fileMaximum.
     *
     * @param fileMaximum the maximum ncss
     * @since 3.5
     */
    public void setFileMaximum(int fileMaximum) {
        this.fileMaximum = fileMaximum;
    }

    /**
     * Setter for classMaximum.
     *
     * @param classMaximum the maximum ncss
     * @since 3.5
     */
    public void setClassMaximum(int classMaximum) {
        this.classMaximum = classMaximum;
    }

    /**
     * Setter for recordMaximum.
     *
     * @param recordMaximum the maximum ncss
     * @since 8.36
     */
    public void setRecordMaximum(int recordMaximum) {
        this.recordMaximum = recordMaximum;
    }

    /**
     * Setter for methodMaximum.
     *
     * @param methodMaximum the maximum ncss
     * @since 3.5
     */
    public void setMethodMaximum(int methodMaximum) {
        this.methodMaximum = methodMaximum;
    }

    /**
     * Checks if a token is a method, constructor, or init definition.
     *
     * @param tokenType the token type
     * @return true if method/ctor/init
     */
    private static boolean isMethodOrCtorOrInitDefinition(int tokenType) {
        return tokenType == TokenTypes.METHOD_DEF
                || tokenType == TokenTypes.COMPACT_CTOR_DEF
                || tokenType == TokenTypes.CTOR_DEF
                || tokenType == TokenTypes.STATIC_INIT
                || tokenType == TokenTypes.INSTANCE_INIT;
    }

}
