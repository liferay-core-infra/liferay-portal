/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.servlet.filters.util.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.portal.kernel.test.TestInfo;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.servlet.filters.util.CacheFileNameContributor;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.springframework.mock.web.MockHttpServletRequest;

/**
 * @author Brian Wulbern
 */
@RunWith(Arquillian.class)
public class LanguageIdCacheFileNameContributorTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Test
	@TestInfo("LPD-119265")
	public void testGetParameterValue() {
		MockHttpServletRequest mockHttpServletRequest =
			new MockHttpServletRequest();

		mockHttpServletRequest.setParameter("languageId", "en_US");

		Assert.assertEquals(
			"en_US",
			_cacheFileNameContributor.getParameterValue(
				mockHttpServletRequest));

		mockHttpServletRequest.setParameter(
			"languageId", RandomTestUtil.randomString());

		Assert.assertNull(
			_cacheFileNameContributor.getParameterValue(
				mockHttpServletRequest));
	}

	@Inject(
		filter = "component.name=com.liferay.portal.servlet.internal.filters.util.LanguageIdCacheFileNameContributor"
	)
	private CacheFileNameContributor _cacheFileNameContributor;

}