/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cloudevents.queue;

import com.liferay.portal.kernel.exception.PortalException;

import io.cloudevents.CloudEvent;

import org.osgi.annotation.versioning.ProviderType;

/**
 * Transactional outbox for outbound CloudEvents. A producer enqueues an event
 * inside its own transaction; the event exists if and only if that
 * transaction commits. Delivery happens later, outside DXP, by a dispatcher
 * that drains the outbox. The queue knows nothing about destinations, OAuth2
 * applications or routes, and never performs I/O to a consumer.
 *
 * @author Gregory Amerson
 */
@ProviderType
public interface CloudEventQueue {

	/**
	 * Persists the event in the current transaction. Rolls back with the
	 * caller.
	 *
	 * @param  userId the user the event acts as when it is delivered; its
	 *         company is the virtual instance that emits the event
	 * @param  cloudEvent the event; must carry id, source, type and
	 *         specversion 1.0, with a JSON data content type and data that is
	 *         a JSON object or array, and must serialize to at most 1 MB
	 * @return the primary key of the stored outbox row
	 * @throws PortalException if the event is invalid or the user does not
	 *         exist
	 */
	public long enqueue(long userId, CloudEvent cloudEvent)
		throws PortalException;

}