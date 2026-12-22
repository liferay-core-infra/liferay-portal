/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cloudevents.queue.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.cloudevents.constants.CloudEventEntryConstants;
import com.liferay.cloudevents.exception.CloudEventValidationException;
import com.liferay.cloudevents.model.CloudEventEntry;
import com.liferay.cloudevents.queue.CloudEventQueue;
import com.liferay.cloudevents.service.CloudEventEntryLocalService;
import com.liferay.cloudevents.service.persistence.CloudEventEntryPersistence;
import com.liferay.cloudevents.service.persistence.CloudEventEntryUtil;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.TransactionTestUtil;
import com.liferay.portal.kernel.transaction.Propagation;
import com.liferay.portal.kernel.transaction.TransactionConfig;
import com.liferay.portal.kernel.util.ContentTypes;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import io.cloudevents.core.builder.CloudEventBuilder;

import java.net.URI;

import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Gregory Amerson
 */
@RunWith(Arquillian.class)
public class CloudEventQueueTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Test
	public void testEnqueue() throws Exception {
		String value = RandomTestUtil.randomString();

		CloudEventEntry cloudEventEntry = _enqueue(value);

		Assert.assertEquals(0, cloudEventEntry.getAttempts());
		Assert.assertEquals(
			CloudEventEntryConstants.STATUS_PENDING,
			cloudEventEntry.getStatus());

		JSONObject jsonObject = _jsonFactory.createJSONObject(
			cloudEventEntry.getCloudEventJSON());

		Assert.assertEquals(
			cloudEventEntry.getEventId(), jsonObject.getString("id"));
		Assert.assertEquals("1.0", jsonObject.getString("specversion"));
		Assert.assertEquals(
			cloudEventEntry.getType(), jsonObject.getString("type"));

		JSONObject dataJSONObject = jsonObject.getJSONObject("data");

		Assert.assertEquals(value, dataJSONObject.getString("value"));
	}

	@Test
	public void testEnqueueRejectsInvalidData() throws Exception {
		try {
			_cloudEventQueue.enqueue(
				TestPropsValues.getUserId(),
				_createBuilder(
					RandomTestUtil.randomString()
				).withData(
					RandomTestUtil.randomBytes()
				).build());

			Assert.fail();
		}
		catch (CloudEventValidationException cloudEventValidationException) {
		}
	}

	@Test
	public void testEnqueueRejectsTextContentType() throws Exception {
		try {
			_cloudEventQueue.enqueue(
				TestPropsValues.getUserId(),
				_createBuilder(
					RandomTestUtil.randomString()
				).withDataContentType(
					ContentTypes.TEXT_PLAIN
				).build());

			Assert.fail();
		}
		catch (CloudEventValidationException cloudEventValidationException) {
		}
	}

	@Test
	public void testEnqueueRollsBackWithCaller() throws Exception {
		long[] cloudEventEntryIds = new long[1];

		CloudEventEntryPersistence cloudEventEntryPersistence =
			CloudEventEntryUtil.getPersistence();

		try {
			TransactionTestUtil.invoke(
				cloudEventEntryPersistence.getClass(), _transactionConfig,
				() -> {
					cloudEventEntryIds[0] = _cloudEventQueue.enqueue(
						TestPropsValues.getUserId(),
						_createBuilder(
							RandomTestUtil.randomString()
						).build());

					Assert.assertNotNull(
						_cloudEventEntryLocalService.fetchCloudEventEntry(
							cloudEventEntryIds[0]));

					throw new IllegalStateException();
				});

			Assert.fail();
		}
		catch (Throwable throwable) {
			Assert.assertTrue(throwable instanceof IllegalStateException);
		}

		Assert.assertNull(
			_cloudEventEntryLocalService.fetchCloudEventEntry(
				cloudEventEntryIds[0]));
	}

	private CloudEventBuilder _createBuilder(String value) {
		return CloudEventBuilder.v1(
		).withData(
			JSONUtil.put(
				"value", value
			).toString(
			).getBytes(
				StandardCharsets.UTF_8
			)
		).withDataContentType(
			ContentTypes.APPLICATION_JSON
		).withId(
			RandomTestUtil.randomString()
		).withSource(
			URI.create(RandomTestUtil.randomString())
		).withSubject(
			RandomTestUtil.randomString()
		).withType(
			RandomTestUtil.randomString()
		);
	}

	private CloudEventEntry _enqueue(String value) throws Exception {
		long cloudEventEntryId = _cloudEventQueue.enqueue(
			TestPropsValues.getUserId(),
			_createBuilder(
				value
			).build());

		CloudEventEntry cloudEventEntry =
			_cloudEventEntryLocalService.getCloudEventEntry(cloudEventEntryId);

		_cloudEventEntries.add(cloudEventEntry);

		return cloudEventEntry;
	}

	private static final TransactionConfig _transactionConfig =
		TransactionConfig.Factory.create(
			Propagation.REQUIRED, new Class<?>[] {Exception.class});

	@DeleteAfterTestRun
	private final List<CloudEventEntry> _cloudEventEntries = new ArrayList<>();

	@Inject
	private CloudEventEntryLocalService _cloudEventEntryLocalService;

	@Inject
	private CloudEventQueue _cloudEventQueue;

	@Inject
	private JSONFactory _jsonFactory;

}