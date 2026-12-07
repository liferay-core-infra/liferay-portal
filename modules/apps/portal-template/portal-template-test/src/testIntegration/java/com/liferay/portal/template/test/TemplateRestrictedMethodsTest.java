/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.template.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.petra.io.unsync.UnsyncStringWriter;
import com.liferay.portal.kernel.model.Theme;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.service.ThemeLocalServiceUtil;
import com.liferay.portal.kernel.template.StringTemplateResource;
import com.liferay.portal.kernel.template.Template;
import com.liferay.portal.kernel.template.TemplateConstants;
import com.liferay.portal.kernel.template.TemplateException;
import com.liferay.portal.kernel.template.TemplateManagerUtil;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.util.ThemeFactoryUtil;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Debora Buriti
 */
@RunWith(Arquillian.class)
public class TemplateRestrictedMethodsTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Test
	public void testGetRestrictedMethods() throws Exception {
		User user = TestPropsValues.getUser();

		_testGetRestrictedMethods(user, "${object.attributeGetterFunctions}");
		_testGetRestrictedMethods(user, "${object.digest}");
		_testGetRestrictedMethods(user, "${object.modelAttributes.digest}");
		_testGetRestrictedMethods(user, "${object.modelAttributes.password}");
		_testGetRestrictedMethods(
			user, "${object.modelAttributes.reminderQueryAnswer}");
		_testGetRestrictedMethods(user, "${object.toCacheModel()}");

		Theme theme = ThemeLocalServiceUtil.getTheme(
			TestPropsValues.getCompanyId(),
			ThemeFactoryUtil.getDefaultRegularThemeId(
				TestPropsValues.getCompanyId()));

		_testGetRestrictedMethods(theme, "${object.addSetting}");
		_testGetRestrictedMethods(theme, "${object.setControlPanelTheme}");
		_testGetRestrictedMethods(theme, "${object.setCssPath}");
		_testGetRestrictedMethods(theme, "${object.setImagesPath}");
		_testGetRestrictedMethods(theme, "${object.setJavaScriptPath}");
		_testGetRestrictedMethods(theme, "${object.setLoadFromServletContext}");
		_testGetRestrictedMethods(theme, "${object.setName}");
		_testGetRestrictedMethods(theme, "${object.setPageTheme}");
		_testGetRestrictedMethods(theme, "${object.setRootPath}");
		_testGetRestrictedMethods(theme, "${object.setServletContextName}");
		_testGetRestrictedMethods(theme, "${object.setSetting}");
		_testGetRestrictedMethods(theme, "${object.setTemplateExtension}");
		_testGetRestrictedMethods(theme, "${object.setTemplatesPath}");
		_testGetRestrictedMethods(theme, "${object.setThemeCompanyLimit}");
		_testGetRestrictedMethods(theme, "${object.setThemeGroupLimit}");
		_testGetRestrictedMethods(theme, "${object.setTimestamp}");
		_testGetRestrictedMethods(theme, "${object.setVirtualPath}");
	}

	private void _testGetRestrictedMethods(
			Object object, String templateContent)
		throws Exception {

		Template template = TemplateManagerUtil.getTemplate(
			TemplateConstants.LANG_TYPE_FTL,
			new StringTemplateResource(
				RandomTestUtil.randomString(), templateContent),
			true);

		template.put("object", object);

		try {
			template.processTemplate(new UnsyncStringWriter());

			Assert.fail();
		}
		catch (TemplateException templateException) {
			Throwable throwable = templateException;

			while (throwable.getCause() != null) {
				throwable = throwable.getCause();
			}

			String message = throwable.getMessage();

			Assert.assertTrue(
				message, message.contains("Denied access to method or field "));
		}
	}

}