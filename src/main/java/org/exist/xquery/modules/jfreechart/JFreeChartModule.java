/*
 * SPDX-FileCopyrightText: 2009 The eXist Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart;

import org.exist.dom.QName;
import org.exist.xquery.AbstractInternalModule;
import org.exist.xquery.FunctionDef;
import org.exist.xquery.XPathException;

import java.util.List;
import java.util.Map;

import static org.exist.xquery.FunctionDSL.functionDefs;

/**
 * JFreeChart module for eXist.
 *
 * @author Dannes Wessels (dizzzz@exist-db.org)
 * @author ljo
 */
public class JFreeChartModule extends AbstractInternalModule {

    public static final String NAMESPACE_URI = "http://exist-db.org/xquery/jfreechart";
    public static final String PREFIX = "jfreechart";
    public static final String INCLUSION_DATE = "2009-04-13";
    public static final String RELEASED_IN_VERSION = "eXist-1.4";

    public static final FunctionDef[] functions = functionDefs(
            functionDefs(JFreeCharting.class, JFreeCharting.FUNCTION_SIGNATURES),
            functionDefs(ConvertFunction.class, ConvertFunction.FUNCTION_SIGNATURE)
    );

    public static final QName EXCEPTION_QNAME =
            new QName("exception", JFreeChartModule.NAMESPACE_URI, JFreeChartModule.PREFIX);

    public static final QName EXCEPTION_MESSAGE_QNAME =
            new QName("exception-message", JFreeChartModule.NAMESPACE_URI, JFreeChartModule.PREFIX);

    public JFreeChartModule(final Map<String, List<?>> parameters) throws XPathException {
        super(functions, parameters);
        declareVariable(EXCEPTION_QNAME, null);
        declareVariable(EXCEPTION_MESSAGE_QNAME, null);
    }

    @Override
    public String getDescription() {
        return "A module for generating charts using the JFreeChart library.";
    }

    @Override
    public String getNamespaceURI() {
        return NAMESPACE_URI;
    }

    @Override
    public String getDefaultPrefix() {
        return PREFIX;
    }

    @Override
    public String getReleaseVersion() {
        return RELEASED_IN_VERSION;
    }

}
