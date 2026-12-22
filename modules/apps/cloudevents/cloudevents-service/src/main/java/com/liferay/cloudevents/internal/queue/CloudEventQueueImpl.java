/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cloudevents.internal.queue;

import com.liferay.cloudevents.exception.CloudEventValidationException;
import com.liferay.cloudevents.model.CloudEventEntry;
import com.liferay.cloudevents.queue.CloudEventQueue;
import com.liferay.cloudevents.service.CloudEventEntryLocalService;
import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.json.JSONException;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.util.ContentTypes;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;

import io.cloudevents.CloudEvent;
import io.cloudevents.CloudEventData;
import io.cloudevents.SpecVersion;
import io.cloudevents.core.format.EventSerializationException;
import io.cloudevents.jackson.JsonFormat;

import java.nio.charset.StandardCharsets;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Gregory Amerson
 */
@Component(service = CloudEventQueue.class)
public class CloudEventQueueImpl implements CloudEventQueue {

	@Override
	public long enqueue(long userId, CloudEvent cloudEvent)
		throws PortalException {

		_validate(cloudEvent);

		String cloudEventJSON = _toJSON(cloudEvent);

		if (cloudEventJSON.length() > _MAX_SIZE) {
			throw new CloudEventValidationException(
				"Cloud event exceeds " + _MAX_SIZE + " characters");
		}

		CloudEventEntry cloudEventEntry =
			_cloudEventEntryLocalService.addCloudEventEntry(
				userId, cloudEventJSON, cloudEvent.getId(),
				cloudEvent.getSubject(), cloudEvent.getType());

		return cloudEventEntry.getCloudEventEntryId();
	}

	private boolean _isJSON(String contentType) {
		if (Validator.isNull(contentType)) {
			return true;
		}

		int index = contentType.indexOf(CharPool.SEMICOLON);

		if (index != -1) {
			contentType = contentType.substring(0, index);
		}

		contentType = StringUtil.toLowerCase(StringUtil.trim(contentType));

		if (contentType.equals(ContentTypes.APPLICATION_JSON) ||
			contentType.endsWith("+json")) {

			return true;
		}

		return false;
	}

	/**
	 * Serializes the event in the CloudEvents JSON event format. The format
	 * writes JSON data through as is, so the data is checked first.
	 */
	private String _toJSON(CloudEvent cloudEvent) throws PortalException {
		_validateData(cloudEvent.getData());

		try {
			return new String(
				_jsonFormat.serialize(cloudEvent), StandardCharsets.UTF_8);
		}
		catch (EventSerializationException eventSerializationException) {
			throw new CloudEventValidationException(
				"Unable to serialize cloud event", eventSerializationException);
		}
	}

	private void _validate(CloudEvent cloudEvent)
		throws CloudEventValidationException {

		if (cloudEvent == null) {
			throw new CloudEventValidationException("Cloud event is null");
		}

		if (!_isJSON(cloudEvent.getDataContentType())) {
			throw new CloudEventValidationException(
				"Cloud event \"datacontenttype\" must be " +
					ContentTypes.APPLICATION_JSON + " or end with \"+json\"");
		}

		if (Validator.isNull(cloudEvent.getId())) {
			throw new CloudEventValidationException(
				"Cloud event \"id\" is null");
		}

		if (cloudEvent.getSource() == null) {
			throw new CloudEventValidationException(
				"Cloud event \"source\" is null");
		}

		if (cloudEvent.getSpecVersion() != SpecVersion.V1) {
			throw new CloudEventValidationException(
				"Cloud event \"specversion\" must be " + SpecVersion.V1);
		}

		if (Validator.isNull(cloudEvent.getType())) {
			throw new CloudEventValidationException(
				"Cloud event \"type\" is null");
		}
	}

	private void _validateData(CloudEventData cloudEventData)
		throws CloudEventValidationException {

		if (cloudEventData == null) {
			return;
		}

		String dataJSON = StringUtil.trim(
			new String(cloudEventData.toBytes(), StandardCharsets.UTF_8));

		try {
			if (dataJSON.startsWith(StringPool.OPEN_BRACKET)) {
				_jsonFactory.createJSONArray(dataJSON);
			}
			else {
				_jsonFactory.createJSONObject(dataJSON);
			}
		}
		catch (JSONException jsonException) {
			throw new CloudEventValidationException(
				"Cloud event data is not a JSON object or array",
				jsonException);
		}
	}

	private static final int _MAX_SIZE = 1024 * 1024;

	@Reference
	private CloudEventEntryLocalService _cloudEventEntryLocalService;

	@Reference
	private JSONFactory _jsonFactory;

	private final JsonFormat _jsonFormat = new JsonFormat();

}