/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.portlet;

import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionRequest;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.WebKeys;

import jakarta.portlet.PortletConfig;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.Assert;
import org.junit.Test;

/**
 * @author Jiefeng Wu
 */
public class SettingsConfigurationActionTest {

	@Test
	public void testGetSettings() throws Exception {
		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			new MockLiferayPortletActionRequest();

		mockLiferayPortletActionRequest.setAttribute(
			WebKeys.THEME_DISPLAY, new ThemeDisplay());
		mockLiferayPortletActionRequest.setParameter(
			"settingsScope", "company");

		try {
			_settingsConfigurationAction.getSettings(
				mockLiferayPortletActionRequest);

			Assert.fail();
		}
		catch (IllegalArgumentException illegalArgumentException) {
			Assert.assertEquals(
				"Invalid settings scope company",
				illegalArgumentException.getMessage());
		}
	}

	private final SettingsConfigurationAction _settingsConfigurationAction =
		new SettingsConfigurationAction() {

			@Override
			public void include(
				PortletConfig portletConfig,
				HttpServletRequest httpServletRequest,
				HttpServletResponse httpServletResponse) {
			}

		};

}