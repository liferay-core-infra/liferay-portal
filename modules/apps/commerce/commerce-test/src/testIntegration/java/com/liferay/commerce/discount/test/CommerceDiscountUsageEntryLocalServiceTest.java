/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.discount.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.discount.constants.CommerceDiscountConstants;
import com.liferay.commerce.discount.exception.CommerceDiscountLimitationTimesException;
import com.liferay.commerce.discount.model.CommerceDiscount;
import com.liferay.commerce.discount.service.CommerceDiscountLocalService;
import com.liferay.commerce.discount.service.CommerceDiscountUsageEntryLocalService;
import com.liferay.portal.kernel.dao.orm.ORMException;
import com.liferay.portal.kernel.exception.ModelListenerException;
import com.liferay.portal.kernel.exception.SystemException;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.transaction.Propagation;
import com.liferay.portal.kernel.transaction.TransactionConfig;
import com.liferay.portal.kernel.transaction.TransactionInvokerUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import jakarta.persistence.OptimisticLockException;

import java.math.BigDecimal;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.ServiceRegistration;

/**
 * @author Stefano Motta
 */
@RunWith(Arquillian.class)
public class CommerceDiscountUsageEntryLocalServiceTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Test
	public void testAddCommerceDiscountUsageEntry() throws Exception {
		ServiceContext serviceContext =
			ServiceContextTestUtil.getServiceContext();

		CommerceDiscount commerceDiscount = _addCommerceDiscount(
			CommerceDiscountConstants.LIMITATION_TYPE_LIMITED, serviceContext);

		Bundle bundle = FrameworkUtil.getBundle(
			CommerceDiscountUsageEntryLocalServiceTest.class);

		BundleContext bundleContext = bundle.getBundleContext();

		ServiceRegistration<ModelListener<CommerceDiscount>>
			serviceRegistration = bundleContext.registerService(
				(Class<ModelListener<CommerceDiscount>>)
					(Class<?>)ModelListener.class,
				new TestCommerceDiscountModelListener(), null);

		try {
			_commerceDiscountUsageEntryLocalService.
				addCommerceDiscountUsageEntry(
					RandomTestUtil.randomLong(), RandomTestUtil.randomLong(),
					commerceDiscount.getCommerceDiscountId(), serviceContext);

			Assert.fail();
		}
		catch (SystemException systemException) {
			ORMException ormException =
				(ORMException)systemException.getCause();

			Assert.assertTrue(
				ormException.getCause() instanceof OptimisticLockException);
		}
		finally {
			serviceRegistration.unregister();
		}

		_commerceDiscountUsageEntryLocalService.addCommerceDiscountUsageEntry(
			RandomTestUtil.randomLong(), RandomTestUtil.randomLong(),
			commerceDiscount.getCommerceDiscountId(), serviceContext);

		try {
			_commerceDiscountUsageEntryLocalService.
				addCommerceDiscountUsageEntry(
					RandomTestUtil.randomLong(), RandomTestUtil.randomLong(),
					commerceDiscount.getCommerceDiscountId(), serviceContext);

			Assert.fail();
		}
		catch (CommerceDiscountLimitationTimesException
					commerceDiscountLimitationTimesException) {

			Assert.assertNotNull(commerceDiscountLimitationTimesException);
		}

		commerceDiscount = _commerceDiscountLocalService.getCommerceDiscount(
			commerceDiscount.getCommerceDiscountId());

		Assert.assertEquals(1, commerceDiscount.getNumberOfUse());

		Assert.assertEquals(
			1,
			_commerceDiscountUsageEntryLocalService.
				getCommerceDiscountUsageEntriesCount(
					commerceDiscount.getCommerceDiscountId()));

		commerceDiscount = _addCommerceDiscount(
			CommerceDiscountConstants.LIMITATION_TYPE_UNLIMITED,
			serviceContext);

		_commerceDiscountUsageEntryLocalService.addCommerceDiscountUsageEntry(
			RandomTestUtil.randomLong(), RandomTestUtil.randomLong(),
			commerceDiscount.getCommerceDiscountId(), serviceContext);

		commerceDiscount = _commerceDiscountLocalService.getCommerceDiscount(
			commerceDiscount.getCommerceDiscountId());

		Assert.assertEquals(0, commerceDiscount.getNumberOfUse());

		Assert.assertEquals(
			1,
			_commerceDiscountUsageEntryLocalService.
				getCommerceDiscountUsageEntriesCount(
					commerceDiscount.getCommerceDiscountId()));
	}

	private CommerceDiscount _addCommerceDiscount(
			String limitationType, ServiceContext serviceContext)
		throws Exception {

		return _commerceDiscountLocalService.addCommerceDiscount(
			TestPropsValues.getUserId(), RandomTestUtil.randomString(),
			CommerceDiscountConstants.TARGET_PRODUCTS, false, null, true,
			BigDecimal.ONE, CommerceDiscountConstants.LEVEL_L1, BigDecimal.ONE,
			BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, limitationType,
			1, false, true, 1, 1, 2020, 0, 0, 0, 0, 0, 0, 0, true,
			serviceContext);
	}

	@Inject
	private CommerceDiscountLocalService _commerceDiscountLocalService;

	@Inject
	private CommerceDiscountUsageEntryLocalService
		_commerceDiscountUsageEntryLocalService;

	private class TestCommerceDiscountModelListener
		extends BaseModelListener<CommerceDiscount> {

		@Override
		public void onBeforeUpdate(
				CommerceDiscount originalCommerceDiscount,
				CommerceDiscount commerceDiscount)
			throws ModelListenerException {

			if (_updated) {
				return;
			}

			_updated = true;

			try {
				TransactionInvokerUtil.invoke(
					TransactionConfig.Factory.create(
						Propagation.REQUIRES_NEW,
						new Class<?>[] {Exception.class}),
					() -> {
						CommerceDiscount curCommerceDiscount =
							_commerceDiscountLocalService.getCommerceDiscount(
								commerceDiscount.getCommerceDiscountId());

						curCommerceDiscount.setTitle(
							RandomTestUtil.randomString());

						return _commerceDiscountLocalService.
							updateCommerceDiscount(curCommerceDiscount);
					});
			}
			catch (Throwable throwable) {
				throw new ModelListenerException(throwable);
			}
		}

		private boolean _updated;

	}

}