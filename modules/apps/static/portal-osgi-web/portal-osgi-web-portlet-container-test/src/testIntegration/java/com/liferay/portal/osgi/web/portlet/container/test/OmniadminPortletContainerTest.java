/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.osgi.web.portlet.container.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.portal.kernel.portlet.ControlPanelEntry;
import com.liferay.portal.kernel.portlet.OmniadminControlPanelEntry;
import com.liferay.portal.kernel.portlet.PortletURLFactoryUtil;
import com.liferay.portal.kernel.util.HashMapDictionary;
import com.liferay.portal.kernel.util.HashMapDictionaryBuilder;
import com.liferay.portal.kernel.util.PropsKeys;
import com.liferay.portal.osgi.web.portlet.container.test.util.PortletContainerTestUtil;

import jakarta.portlet.PortletRequest;
import jakarta.portlet.PortletURL;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Jiefeng Wu
 */
@RunWith(Arquillian.class)
public class OmniadminPortletContainerTest
	extends BasePortletContainerTestCase {

	@Test
	public void testCheck() throws Exception {
		registerService(
			ControlPanelEntry.class, new OmniadminControlPanelEntry(),
			HashMapDictionaryBuilder.<String, Object>put(
				"jakarta.portlet.name", TEST_PORTLET_ID
			).build());
		registerService(
			Object.class, new Object(),
			HashMapDictionaryBuilder.<String, Object>put(
				PropsKeys.AUTH_TOKEN_IGNORE_PORTLETS, TEST_PORTLET_ID
			).build());

		setUpPortlet(
			testPortlet, new HashMapDictionary<String, Object>(),
			TEST_PORTLET_ID);

		_request(PortletRequest.ACTION_PHASE);
		_request(PortletRequest.RENDER_PHASE);
		_request(PortletRequest.RESOURCE_PHASE);

		Assert.assertFalse(testPortlet.isCalledAction());
		Assert.assertFalse(testPortlet.isCalledRender());
		Assert.assertFalse(testPortlet.isCalledServeResource());
	}

	private void _request(String lifecycle) throws Exception {
		PortletURL portletURL = PortletURLFactoryUtil.create(
			PortletContainerTestUtil.getHttpServletRequest(group, layout),
			TEST_PORTLET_ID, layout.getPlid(), lifecycle);

		PortletContainerTestUtil.request(portletURL.toString());
	}

}