/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.vulcan.jaxrs.exception;

import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.core.Response;

/**
 * @author Carlos Correa
 */
public class TooManyRequestsException extends ClientErrorException {

	public TooManyRequestsException(String message) {
		super(message, Response.Status.TOO_MANY_REQUESTS);
	}

}