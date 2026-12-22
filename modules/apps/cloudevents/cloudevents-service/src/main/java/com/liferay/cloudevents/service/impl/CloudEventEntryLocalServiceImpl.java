/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cloudevents.service.impl;

import com.liferay.cloudevents.constants.CloudEventEntryConstants;
import com.liferay.cloudevents.model.CloudEventEntry;
import com.liferay.cloudevents.service.base.CloudEventEntryLocalServiceBaseImpl;
import com.liferay.portal.aop.AopService;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.service.UserLocalService;

import java.util.Date;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Gregory Amerson
 */
@Component(
	property = "model.class.name=com.liferay.cloudevents.model.CloudEventEntry",
	service = AopService.class
)
public class CloudEventEntryLocalServiceImpl
	extends CloudEventEntryLocalServiceBaseImpl {

	@Override
	public CloudEventEntry addCloudEventEntry(
			long userId, String cloudEventJSON, String eventId, String subject,
			String type)
		throws PortalException {

		User user = _userLocalService.getUser(userId);

		Date date = new Date();

		CloudEventEntry cloudEventEntry = cloudEventEntryPersistence.create(
			counterLocalService.increment());

		cloudEventEntry.setCompanyId(user.getCompanyId());
		cloudEventEntry.setUserId(user.getUserId());
		cloudEventEntry.setCreateDate(date);
		cloudEventEntry.setModifiedDate(date);
		cloudEventEntry.setAttempts(0);
		cloudEventEntry.setCloudEventJSON(cloudEventJSON);
		cloudEventEntry.setEventId(eventId);
		cloudEventEntry.setNextAttemptDate(date);
		cloudEventEntry.setSubject(subject);
		cloudEventEntry.setType(type);
		cloudEventEntry.setStatus(CloudEventEntryConstants.STATUS_PENDING);

		return cloudEventEntryPersistence.update(cloudEventEntry);
	}

	@Reference
	private UserLocalService _userLocalService;

}