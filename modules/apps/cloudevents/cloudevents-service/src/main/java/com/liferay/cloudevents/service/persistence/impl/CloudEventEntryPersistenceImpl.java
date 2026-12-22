/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cloudevents.service.persistence.impl;

import com.liferay.cloudevents.exception.NoSuchCloudEventEntryException;
import com.liferay.cloudevents.model.CloudEventEntry;
import com.liferay.cloudevents.model.CloudEventEntryTable;
import com.liferay.cloudevents.model.impl.CloudEventEntryImpl;
import com.liferay.cloudevents.model.impl.CloudEventEntryModelImpl;
import com.liferay.cloudevents.service.persistence.CloudEventEntryPersistence;
import com.liferay.cloudevents.service.persistence.CloudEventEntryUtil;
import com.liferay.cloudevents.service.persistence.impl.constants.CloudEventsPersistenceConstants;
import com.liferay.portal.kernel.configuration.Configuration;
import com.liferay.portal.kernel.dao.orm.EntityCache;
import com.liferay.portal.kernel.dao.orm.FinderCache;
import com.liferay.portal.kernel.dao.orm.Session;
import com.liferay.portal.kernel.dao.orm.SessionFactory;
import com.liferay.portal.kernel.security.auth.CompanyThreadLocal;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.ServiceContextThreadLocal;
import com.liferay.portal.kernel.service.persistence.impl.BasePersistenceImpl;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.SetUtil;

import java.io.Serializable;

import java.lang.reflect.InvocationHandler;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import javax.sql.DataSource;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;

/**
 * The persistence implementation for the cloud event entry service.
 *
 * <p>
 * Caching information and settings can be found in <code>portal.properties</code>
 * </p>
 *
 * @author Gregory Amerson
 * @generated
 */
@Component(service = CloudEventEntryPersistence.class)
public class CloudEventEntryPersistenceImpl
	extends BasePersistenceImpl<CloudEventEntry, NoSuchCloudEventEntryException>
	implements CloudEventEntryPersistence {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify or reference this class directly. Always use <code>CloudEventEntryUtil</code> to access the cloud event entry persistence. Modify <code>service.xml</code> and rerun ServiceBuilder to regenerate this class.
	 */
	public static final String FINDER_CLASS_NAME_ENTITY =
		CloudEventEntryImpl.class.getName();

	public static final String FINDER_CLASS_NAME_LIST_WITH_PAGINATION =
		FINDER_CLASS_NAME_ENTITY + ".List1";

	public static final String FINDER_CLASS_NAME_LIST_WITHOUT_PAGINATION =
		FINDER_CLASS_NAME_ENTITY + ".List2";

	public CloudEventEntryPersistenceImpl() {
		Map<String, String> dbColumnNames = new HashMap<String, String>();

		dbColumnNames.put("type", "type_");

		setDBColumnNames(dbColumnNames);

		setModelClass(CloudEventEntry.class);

		setModelImplClass(CloudEventEntryImpl.class);
		setModelPKClass(long.class);

		setTable(CloudEventEntryTable.INSTANCE);
	}

	/**
	 * Creates a new cloud event entry with the primary key. Does not add the cloud event entry to the database.
	 *
	 * @param cloudEventEntryId the primary key for the new cloud event entry
	 * @return the new cloud event entry
	 */
	@Override
	public CloudEventEntry create(long cloudEventEntryId) {
		CloudEventEntry cloudEventEntry = new CloudEventEntryImpl();

		cloudEventEntry.setNew(true);
		cloudEventEntry.setPrimaryKey(cloudEventEntryId);

		cloudEventEntry.setCompanyId(CompanyThreadLocal.getCompanyId());

		return cloudEventEntry;
	}

	/**
	 * Removes the cloud event entry with the primary key from the database. Also notifies the appropriate model listeners.
	 *
	 * @param cloudEventEntryId the primary key of the cloud event entry
	 * @return the cloud event entry that was removed
	 * @throws NoSuchCloudEventEntryException if a cloud event entry with the primary key could not be found
	 */
	@Override
	public CloudEventEntry remove(long cloudEventEntryId)
		throws NoSuchCloudEventEntryException {

		return remove((Serializable)cloudEventEntryId);
	}

	@Override
	protected CloudEventEntry removeImpl(CloudEventEntry cloudEventEntry) {
		Session session = null;

		try {
			session = openSession();

			if (!session.contains(cloudEventEntry)) {
				cloudEventEntry = (CloudEventEntry)session.get(
					CloudEventEntryImpl.class,
					cloudEventEntry.getPrimaryKeyObj());
			}

			if (cloudEventEntry != null) {
				session.delete(cloudEventEntry);
			}
		}
		catch (Exception exception) {
			throw processException(exception);
		}
		finally {
			closeSession(session);
		}

		if (cloudEventEntry != null) {
			clearCache(cloudEventEntry);
		}

		return cloudEventEntry;
	}

	@Override
	public CloudEventEntry updateImpl(CloudEventEntry cloudEventEntry) {
		boolean isNew = cloudEventEntry.isNew();

		if (!(cloudEventEntry instanceof CloudEventEntryModelImpl)) {
			InvocationHandler invocationHandler = null;

			if (ProxyUtil.isProxyClass(cloudEventEntry.getClass())) {
				invocationHandler = ProxyUtil.getInvocationHandler(
					cloudEventEntry);

				throw new IllegalArgumentException(
					"Implement ModelWrapper in cloudEventEntry proxy " +
						invocationHandler.getClass());
			}

			throw new IllegalArgumentException(
				"Implement ModelWrapper in custom CloudEventEntry implementation " +
					cloudEventEntry.getClass());
		}

		CloudEventEntryModelImpl cloudEventEntryModelImpl =
			(CloudEventEntryModelImpl)cloudEventEntry;

		ServiceContext serviceContext =
			ServiceContextThreadLocal.getServiceContext();

		Date date = new Date();

		if (isNew && (cloudEventEntry.getCreateDate() == null)) {
			if (serviceContext == null) {
				cloudEventEntry.setCreateDate(date);
			}
			else {
				cloudEventEntry.setCreateDate(
					serviceContext.getCreateDate(date));
			}
		}

		if (!cloudEventEntryModelImpl.hasSetModifiedDate()) {
			if (serviceContext == null) {
				cloudEventEntry.setModifiedDate(date);
			}
			else {
				cloudEventEntry.setModifiedDate(
					serviceContext.getModifiedDate(date));
			}
		}

		Session session = null;

		try {
			session = openSession();

			if (isNew) {
				session.save(cloudEventEntry);
			}
			else {
				cloudEventEntry = (CloudEventEntry)session.merge(
					cloudEventEntry);
			}
		}
		catch (Exception exception) {
			throw processException(exception);
		}
		finally {
			closeSession(session);
		}

		cacheUniqueFindersResult(cloudEventEntry, false);

		if (isNew) {
			cloudEventEntry.setNew(false);
		}

		cloudEventEntry.resetOriginalValues();

		return cloudEventEntry;
	}

	/**
	 * Returns the cloud event entry with the primary key or throws a <code>NoSuchCloudEventEntryException</code> if it could not be found.
	 *
	 * @param cloudEventEntryId the primary key of the cloud event entry
	 * @return the cloud event entry
	 * @throws NoSuchCloudEventEntryException if a cloud event entry with the primary key could not be found
	 */
	@Override
	public CloudEventEntry findByPrimaryKey(long cloudEventEntryId)
		throws NoSuchCloudEventEntryException {

		return findByPrimaryKey((Serializable)cloudEventEntryId);
	}

	/**
	 * Returns the cloud event entry with the primary key or returns <code>null</code> if it could not be found.
	 *
	 * @param cloudEventEntryId the primary key of the cloud event entry
	 * @return the cloud event entry, or <code>null</code> if a cloud event entry with the primary key could not be found
	 */
	@Override
	public CloudEventEntry fetchByPrimaryKey(long cloudEventEntryId) {
		return fetchByPrimaryKey((Serializable)cloudEventEntryId);
	}

	@Override
	public Set<String> getBadColumnNames() {
		return _badColumnNames;
	}

	@Override
	protected EntityCache getEntityCache() {
		return entityCache;
	}

	@Override
	protected String getPKDBName() {
		return "cloudEventEntryId";
	}

	@Override
	protected String getSelectSQL() {
		return _SQL_SELECT_CLOUDEVENTENTRY;
	}

	@Override
	protected Map<String, Integer> getTableColumnsMap() {
		return CloudEventEntryModelImpl.TABLE_COLUMNS_MAP;
	}

	/**
	 * Initializes the cloud event entry persistence.
	 */
	@Activate
	public void activate() {
		CloudEventEntryUtil.setPersistence(this);
	}

	@Deactivate
	public void deactivate() {
		CloudEventEntryUtil.setPersistence(null);

		entityCache.removeCache(CloudEventEntryImpl.class.getName());
	}

	@Override
	@Reference(
		target = CloudEventsPersistenceConstants.SERVICE_CONFIGURATION_FILTER,
		unbind = "-"
	)
	public void setConfiguration(Configuration configuration) {
	}

	@Override
	@Reference(
		target = CloudEventsPersistenceConstants.ORIGIN_BUNDLE_SYMBOLIC_NAME_FILTER,
		unbind = "-"
	)
	public void setDataSource(DataSource dataSource) {
		super.setDataSource(dataSource);
	}

	@Override
	@Reference(
		target = CloudEventsPersistenceConstants.ORIGIN_BUNDLE_SYMBOLIC_NAME_FILTER,
		unbind = "-"
	)
	public void setSessionFactory(SessionFactory sessionFactory) {
		super.setSessionFactory(sessionFactory);
	}

	@Reference
	protected EntityCache entityCache;

	@Reference
	protected FinderCache finderCache;

	private static final String _SQL_SELECT_CLOUDEVENTENTRY =
		"SELECT cloudEventEntry FROM CloudEventEntry cloudEventEntry";

	private static final Set<String> _badColumnNames = SetUtil.fromArray(
		new String[] {"type"});

	@Override
	protected FinderCache getFinderCache() {
		return finderCache;
	}

}
// LIFERAY-SERVICE-BUILDER-HASH:-1466020461