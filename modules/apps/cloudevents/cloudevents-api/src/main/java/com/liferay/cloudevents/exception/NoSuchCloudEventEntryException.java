/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cloudevents.exception;

import com.liferay.portal.kernel.exception.NoSuchModelException;

/**
 * @author Gregory Amerson
 */
public class NoSuchCloudEventEntryException extends NoSuchModelException {

	public NoSuchCloudEventEntryException() {
	}

	public NoSuchCloudEventEntryException(String msg) {
		super(msg);
	}

	public NoSuchCloudEventEntryException(String msg, Throwable throwable) {
		super(msg, throwable);
	}

	public NoSuchCloudEventEntryException(Throwable throwable) {
		super(throwable);
	}

}