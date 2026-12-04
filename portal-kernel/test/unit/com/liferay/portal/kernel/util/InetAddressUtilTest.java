/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.util;

import java.net.InetAddress;

import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * @author Jiefeng Wu
 */
public class InetAddressUtilTest {

	@BeforeClass
	public static void setUpClass() {
		_propsUtilMockedStatic.when(
			() -> PropsUtil.get(PropsKeys.DNS_SECURITY_THREAD_LIMIT)
		).thenReturn(
			"1"
		);

		_propsUtilMockedStatic.when(
			() -> PropsUtil.get(PropsKeys.DNS_SECURITY_THREAD_QUEUE_LIMIT)
		).thenReturn(
			"1"
		);
	}

	@AfterClass
	public static void tearDownClass() {
		_propsUtilMockedStatic.close();
	}

	@Test
	public void testIsLocalInetAddress() throws Exception {
		_testIsLocalInetAddress("0.0.0.0", true);
		_testIsLocalInetAddress("10.0.0.1", true);
		_testIsLocalInetAddress("100.127.255.255", true);
		_testIsLocalInetAddress("100.128.0.0", false);
		_testIsLocalInetAddress("100.63.255.255", false);
		_testIsLocalInetAddress("100.64.0.0", true);
		_testIsLocalInetAddress("101.64.0.0", false);
		_testIsLocalInetAddress("127.0.0.1", true);
		_testIsLocalInetAddress("169.254.0.1", true);
		_testIsLocalInetAddress("172.16.0.1", true);
		_testIsLocalInetAddress("192.168.0.1", true);
		_testIsLocalInetAddress("2001:db8::1", false);
		_testIsLocalInetAddress("2002:808:808::1", false);
		_testIsLocalInetAddress("2002:a00:1::", true);
		_testIsLocalInetAddress("2002:a9fe:a9fe::1", true);
		_testIsLocalInetAddress("2003:a9fe:a9fe::1", false);
		_testIsLocalInetAddress("64:ff9b:1::a9fe:a9fe", false);
		_testIsLocalInetAddress("64:ff9b::10.0.0.1", true);
		_testIsLocalInetAddress("64:ff9b::808:808", false);
		_testIsLocalInetAddress("64:ff9b::a9fe:a9fe", true);
		_testIsLocalInetAddress("8.8.8.8", false);
		_testIsLocalInetAddress("99.64.0.0", false);
		_testIsLocalInetAddress("::", true);
		_testIsLocalInetAddress("::1", true);
		_testIsLocalInetAddress("::ffff:10.0.0.1", true);
		_testIsLocalInetAddress("::ffff:100.64.0.1", true);
		_testIsLocalInetAddress("::ffff:127.0.0.1", true);
		_testIsLocalInetAddress("::ffff:8.8.8.8", false);
		_testIsLocalInetAddress(
			"fbff:ffff:ffff:ffff:ffff:ffff:ffff:ffff", false);
		_testIsLocalInetAddress("fc00::", true);
		_testIsLocalInetAddress(
			"fdff:ffff:ffff:ffff:ffff:ffff:ffff:ffff", true);
		_testIsLocalInetAddress("fe00::", false);
		_testIsLocalInetAddress("fe80::1", true);
		_testIsLocalInetAddress("fec0::1", true);
	}

	private void _testIsLocalInetAddress(String hostName, boolean local)
		throws Exception {

		Assert.assertEquals(
			local,
			InetAddressUtil.isLocalInetAddress(
				InetAddress.getByName(hostName)));
	}

	private static final MockedStatic<PropsUtil> _propsUtilMockedStatic =
		Mockito.mockStatic(PropsUtil.class);

}