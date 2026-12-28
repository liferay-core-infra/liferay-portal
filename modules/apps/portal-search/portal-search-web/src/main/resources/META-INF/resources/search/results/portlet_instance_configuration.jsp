<%--
/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */
--%>

<%@ taglib uri="http://liferay.com/tld/aui" prefix="aui" %><%@
taglib uri="http://liferay.com/tld/ui" prefix="liferay-ui" %>

<%@ page import="com.liferay.portal.search.web.internal.search.results.configuration.SearchResultsPortletInstanceConfiguration" %><%@
page import="com.liferay.portal.search.web.internal.search.results.portlet.shared.search.SearchResultsPortletSharedSearchContributor" %>

<%
SearchResultsPortletInstanceConfiguration searchResultsPortletInstanceConfiguration = (SearchResultsPortletInstanceConfiguration)request.getAttribute(SearchResultsPortletInstanceConfiguration.class.getName());
%>

<aui:input name="displayStyle" type="textarea" value="<%= searchResultsPortletInstanceConfiguration.displayStyle() %>" />

<aui:input name="displayStyleGroupExternalReferenceCode" type="textarea" value="<%= searchResultsPortletInstanceConfiguration.displayStyleGroupExternalReferenceCode() %>" />

<aui:input name="displayStyleGroupId" value="<%= searchResultsPortletInstanceConfiguration.displayStyleGroupId() %>" wrapperCssClass="mb-0" />

<div class="form-feedback-group mb-4">
	<span class="form-help-text">
		<liferay-ui:message key="display-style-group-id-description" />
	</span>
</div>

<aui:input label="limit-result-count-accuracy" name="limitResultCountAccuracy" type="checkbox" value="<%= searchResultsPortletInstanceConfiguration.limitResultCountAccuracy() %>" wrapperCssClass="mb-0" />

<div class="form-feedback-group mb-4">
	<span class="form-help-text">
		<liferay-ui:message arguments="<%= SearchResultsPortletSharedSearchContributor.FACET_SAMPLE_SIZE %>" key="limit-result-count-accuracy-help" translateArguments="<%= false %>" />
	</span>
</div>

<aui:input label="maximum-search-depth" name="maximumSearchDepth" type="number" value="<%= searchResultsPortletInstanceConfiguration.maximumSearchDepth() %>" wrapperCssClass="mb-0">
	<aui:validator name="digits" />
	<aui:validator name="min">1</aui:validator>
</aui:input>

<div class="form-feedback-group mb-4">
	<span class="form-help-text">
		<liferay-ui:message key="maximum-search-depth-help" />
	</span>
</div>