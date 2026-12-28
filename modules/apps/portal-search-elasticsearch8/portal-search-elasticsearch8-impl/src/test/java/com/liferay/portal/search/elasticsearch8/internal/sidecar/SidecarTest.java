/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.search.elasticsearch8.internal.sidecar;

import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.search.elasticsearch8.internal.connection.ElasticsearchConnectionFixture;
import com.liferay.portal.search.test.util.IdempotentRetryAssert;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.nio.file.Files;
import java.nio.file.Path;

import java.util.concurrent.TimeUnit;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Selena Aungst
 */
public class SidecarTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testStart() throws Exception {
		ElasticsearchConnectionFixture elasticsearchConnectionFixture =
			_createElasticsearchConnectionFixture(null);

		String sidecarJVMOptions = MapUtil.getString(
			elasticsearchConnectionFixture.
				getElasticsearchConfigurationProperties(),
			"sidecarJVMOptions");

		_testStart(sidecarJVMOptions + "|-XX:-UseCompressedOops");
		_testStart(sidecarJVMOptions);
	}

	private ElasticsearchConnectionFixture
		_createElasticsearchConnectionFixture(String sidecarJVMOptions) {

		ElasticsearchConnectionFixture.Builder builder =
			ElasticsearchConnectionFixture.builder();

		builder.clusterName(SidecarTest.class.getSimpleName());

		if (sidecarJVMOptions != null) {
			builder.elasticsearchConfigurationProperties(
				HashMapBuilder.<String, Object>put(
					"sidecarJVMOptions", sidecarJVMOptions
				).build());
		}

		return builder.build();
	}

	private void _testStart(String sidecarJVMOptions) throws Exception {
		Path sidecarHomePath = Path.of("tmp/sidecar-elasticsearch");

		Path sharedArchiveFingerprintPath = sidecarHomePath.resolve(
			"sidecar.jsa.fingerprint");
		Path sharedArchivePath = sidecarHomePath.resolve("sidecar.jsa");

		Files.deleteIfExists(sharedArchiveFingerprintPath);
		Files.deleteIfExists(sharedArchivePath);

		ElasticsearchConnectionFixture elasticsearchConnectionFixture =
			_createElasticsearchConnectionFixture(sidecarJVMOptions);

		try {
			elasticsearchConnectionFixture.createNode();

			IdempotentRetryAssert.retryAssert(
				2, TimeUnit.MINUTES, 1, TimeUnit.SECONDS,
				() -> {
					Assert.assertTrue(
						Files.exists(sharedArchiveFingerprintPath));

					return null;
				});
		}
		finally {
			elasticsearchConnectionFixture.destroyNode();
		}

		elasticsearchConnectionFixture = _createElasticsearchConnectionFixture(
			sidecarJVMOptions + "|-Xshare:on");

		try {
			elasticsearchConnectionFixture.createNode();
		}
		finally {
			elasticsearchConnectionFixture.destroyNode();
		}
	}

}