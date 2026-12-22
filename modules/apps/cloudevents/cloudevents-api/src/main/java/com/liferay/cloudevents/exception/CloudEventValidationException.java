/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cloudevents.exception;

import com.liferay.portal.kernel.exception.PortalException;

/**
 * Thrown by {@link com.liferay.cloudevents.queue.CloudEventQueue#enqueue} so a
 * bad event fails the producer's transaction instead of the dispatcher.
 *
 * @author Gregory Amerson
 */
public class CloudEventValidationException extends PortalException {

	public CloudEventValidationException(String msg) {
		super(msg);
	}

	public CloudEventValidationException(String msg, Throwable throwable) {
		super(msg, throwable);
	}

}