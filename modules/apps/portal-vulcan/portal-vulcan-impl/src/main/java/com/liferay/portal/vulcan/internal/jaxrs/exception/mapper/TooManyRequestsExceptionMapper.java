/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.vulcan.internal.jaxrs.exception.mapper;

import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.vulcan.jaxrs.exception.TooManyRequestsException;
import com.liferay.portal.vulcan.jaxrs.exception.mapper.BaseExceptionMapper;
import com.liferay.portal.vulcan.jaxrs.exception.mapper.Problem;

import jakarta.ws.rs.core.Response;

/**
 * @author Carlos Correa
 */
public class TooManyRequestsExceptionMapper
	extends BaseExceptionMapper<TooManyRequestsException> {

	@Override
	protected Problem getProblem(
		TooManyRequestsException tooManyRequestsException) {

		if (_log.isWarnEnabled()) {
			_log.warn(
				"Too many requests: " + tooManyRequestsException.getMessage());
		}

		return new Problem(Response.Status.TOO_MANY_REQUESTS, null);
	}

	private static final Log _log = LogFactoryUtil.getLog(
		TooManyRequestsExceptionMapper.class);

}