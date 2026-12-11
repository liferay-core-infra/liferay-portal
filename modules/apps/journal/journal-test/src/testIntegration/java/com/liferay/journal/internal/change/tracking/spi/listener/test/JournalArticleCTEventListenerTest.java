/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.journal.internal.change.tracking.spi.listener.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.asset.kernel.model.AssetEntry;
import com.liferay.asset.kernel.service.AssetEntryLocalService;
import com.liferay.change.tracking.constants.CTConstants;
import com.liferay.change.tracking.model.CTCollection;
import com.liferay.change.tracking.service.CTCollectionLocalService;
import com.liferay.change.tracking.service.CTEntryLocalService;
import com.liferay.journal.configuration.JournalServiceConfiguration;
import com.liferay.journal.constants.JournalArticleConstants;
import com.liferay.journal.model.JournalArticle;
import com.liferay.journal.test.util.JournalTestUtil;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.change.tracking.CTCollectionThreadLocal;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.settings.CompanyServiceSettingsLocator;
import com.liferay.portal.kernel.settings.FallbackKeysSettingsUtil;
import com.liferay.portal.kernel.settings.ModifiableSettings;
import com.liferay.portal.kernel.settings.Settings;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.search.model.uid.UIDFactory;
import com.liferay.portal.search.searcher.SearchRequestBuilder;
import com.liferay.portal.search.searcher.SearchRequestBuilderFactory;
import com.liferay.portal.search.searcher.SearchResponse;
import com.liferay.portal.search.searcher.Searcher;
import com.liferay.portal.search.test.rule.SearchTestRule;
import com.liferay.portal.search.test.util.DocumentsAssert;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.util.Arrays;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author David Truong
 */
@RunWith(Arquillian.class)
public class JournalArticleCTEventListenerTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		_ctCollection = _ctCollectionLocalService.addCTCollection(
			null, TestPropsValues.getCompanyId(), TestPropsValues.getUserId(),
			0, RandomTestUtil.randomString(), null);
		_group = GroupTestUtil.addGroup();

		Settings settings = FallbackKeysSettingsUtil.getSettings(
			new CompanyServiceSettingsLocator(
				TestPropsValues.getCompanyId(),
				JournalServiceConfiguration.class.getName()));

		ModifiableSettings modifiableSettings =
			settings.getModifiableSettings();

		_originalIndexAllArticleVersionsEnabled = GetterUtil.getBoolean(
			modifiableSettings.getValue(
				"indexAllArticleVersionsEnabled", "true"));
	}

	@After
	public void tearDown() throws Exception {
		_updateJournalServiceConfiguration(
			_originalIndexAllArticleVersionsEnabled);
	}

	@Test
	public void testOnBeforeDiscard() throws Exception {
		JournalArticle journalArticle1 = null;
		JournalArticle journalArticle2 = null;

		try (SafeCloseable safeCloseable =
				CTCollectionThreadLocal.setCTCollectionIdWithSafeCloseable(
					_ctCollection.getCtCollectionId())) {

			journalArticle1 = JournalTestUtil.addArticle(
				_group.getGroupId(), RandomTestUtil.randomString(),
				RandomTestUtil.randomString());

			journalArticle2 = JournalTestUtil.updateArticle(
				journalArticle1, RandomTestUtil.randomString());
		}

		_discardCTEntries(journalArticle2);

		_assertAssetEntryTitle(
			_ctCollection.getCtCollectionId(), journalArticle1);
		_assertHits(journalArticle1, true);
	}

	@Test
	public void testOnBeforeDiscardWithDraftVersion() throws Exception {
		JournalArticle journalArticle1 = null;
		JournalArticle journalArticle2 = null;
		JournalArticle journalArticle3 = null;

		try (SafeCloseable safeCloseable =
				CTCollectionThreadLocal.setCTCollectionIdWithSafeCloseable(
					_ctCollection.getCtCollectionId())) {

			journalArticle1 = JournalTestUtil.addArticle(
				_group.getGroupId(), RandomTestUtil.randomString(),
				RandomTestUtil.randomString());

			journalArticle2 = JournalTestUtil.updateArticle(
				journalArticle1, RandomTestUtil.randomString());

			journalArticle3 = JournalTestUtil.updateArticle(
				journalArticle2, RandomTestUtil.randomString(),
				journalArticle2.getContent(), true, false,
				ServiceContextTestUtil.getServiceContext(_group.getGroupId()));
		}

		_discardCTEntries(journalArticle3);

		_assertAssetEntryTitle(
			_ctCollection.getCtCollectionId(), journalArticle2);
		_assertHits(journalArticle2, true);
	}

	@Test
	public void testOnBeforeDiscardWithIndexAllArticleVersionsDisabled()
		throws Exception {

		_updateJournalServiceConfiguration(false);

		JournalArticle journalArticle1 = null;
		JournalArticle journalArticle2 = null;

		try (SafeCloseable safeCloseable =
				CTCollectionThreadLocal.setCTCollectionIdWithSafeCloseable(
					_ctCollection.getCtCollectionId())) {

			journalArticle1 = JournalTestUtil.addArticle(
				_group.getGroupId(), RandomTestUtil.randomString(),
				RandomTestUtil.randomString());

			journalArticle2 = JournalTestUtil.updateArticle(
				journalArticle1, RandomTestUtil.randomString());
		}

		_discardCTEntries(journalArticle2);

		_assertAssetEntryTitle(
			_ctCollection.getCtCollectionId(), journalArticle1);
		_assertHits(journalArticle1, false);
	}

	@Test
	public void testOnBeforeDiscardWithProductionVersion() throws Exception {
		JournalArticle journalArticle1 = JournalTestUtil.addArticle(
			_group.getGroupId(), RandomTestUtil.randomString(),
			RandomTestUtil.randomString());
		JournalArticle journalArticle2 = null;
		JournalArticle journalArticle3 = null;

		try (SafeCloseable safeCloseable =
				CTCollectionThreadLocal.setCTCollectionIdWithSafeCloseable(
					_ctCollection.getCtCollectionId())) {

			journalArticle2 = JournalTestUtil.updateArticle(
				journalArticle1, RandomTestUtil.randomString());

			journalArticle3 = JournalTestUtil.updateArticle(
				journalArticle2, RandomTestUtil.randomString());
		}

		_discardCTEntries(journalArticle3);

		_assertAssetEntryTitle(
			CTConstants.CT_COLLECTION_ID_PRODUCTION, journalArticle1);
		_assertAssetEntryTitle(
			_ctCollection.getCtCollectionId(), journalArticle2);
	}

	@Test
	public void testOnBeforeDiscardWithProductionVersionAndAllPublicationVersions()
		throws Exception {

		JournalArticle journalArticle1 = JournalTestUtil.addArticle(
			_group.getGroupId(), RandomTestUtil.randomString(),
			RandomTestUtil.randomString());
		JournalArticle journalArticle2 = null;
		JournalArticle journalArticle3 = null;

		try (SafeCloseable safeCloseable =
				CTCollectionThreadLocal.setCTCollectionIdWithSafeCloseable(
					_ctCollection.getCtCollectionId())) {

			journalArticle2 = JournalTestUtil.updateArticle(
				journalArticle1, RandomTestUtil.randomString());

			journalArticle3 = JournalTestUtil.updateArticle(
				journalArticle2, RandomTestUtil.randomString());
		}

		_discardCTEntries(journalArticle2, journalArticle3);

		_assertAssetEntryTitle(
			_ctCollection.getCtCollectionId(), journalArticle1);
	}

	@Rule
	public SearchTestRule searchTestRule = new SearchTestRule();

	private void _assertAssetEntryTitle(
		long ctCollectionId, JournalArticle journalArticle) {

		try (SafeCloseable safeCloseable =
				CTCollectionThreadLocal.setCTCollectionIdWithSafeCloseable(
					ctCollectionId)) {

			AssetEntry assetEntry = _assetEntryLocalService.fetchEntry(
				JournalArticle.class.getName(),
				journalArticle.getResourcePrimKey());

			Assert.assertEquals(
				journalArticle.getTitleMapAsXML(), assetEntry.getTitle());
		}
	}

	private void _assertHits(JournalArticle journalArticle, boolean latest)
		throws Exception {

		try (SafeCloseable safeCloseable =
				CTCollectionThreadLocal.setCTCollectionIdWithSafeCloseable(
					_ctCollection.getCtCollectionId())) {

			long userId = TestPropsValues.getUserId();

			SearchRequestBuilder searchRequestBuilder =
				_searchRequestBuilderFactory.builder(
				).companyId(
					_group.getCompanyId()
				).emptySearchEnabled(
					true
				).entryClassNames(
					JournalArticle.class.getName()
				).groupIds(
					_group.getGroupId()
				).modelIndexerClasses(
					JournalArticle.class
				).withSearchContext(
					searchContext -> {
						searchContext.setAttribute(
							Field.CLASS_NAME_ID,
							JournalArticleConstants.CLASS_NAME_ID_DEFAULT);
						searchContext.setAttribute(
							Field.STATUS, WorkflowConstants.STATUS_ANY);
						searchContext.setAttribute("head", Boolean.FALSE);
						searchContext.setAttribute("latest", latest);
						searchContext.setEnd(QueryUtil.ALL_POS);
						searchContext.setStart(QueryUtil.ALL_POS);
						searchContext.setUserId(userId);
					}
				);

			SearchResponse searchResponse = _searcher.search(
				searchRequestBuilder.build());

			DocumentsAssert.assertValuesIgnoreRelevance(
				searchResponse.getRequestString(),
				searchResponse.getDocuments(), Field.UID,
				Arrays.asList(
					_uidFactory.getUID(
						JournalArticle.class.getName(),
						journalArticle.getPrimaryKey(),
						_ctCollection.getCtCollectionId())));
		}
	}

	private void _discardCTEntries(JournalArticle... journalArticles)
		throws Exception {

		_ctCollectionLocalService.discardCTEntry(
			_ctCollection.getCtCollectionId(),
			TransformUtil.transformToList(
				journalArticles,
				journalArticle -> _ctEntryLocalService.fetchCTEntry(
					_ctCollection.getCtCollectionId(),
					_portal.getClassNameId(JournalArticle.class),
					journalArticle.getId())),
			false);
	}

	private void _updateJournalServiceConfiguration(
			boolean indexAllArticleVersionsEnabled)
		throws Exception {

		Settings settings = FallbackKeysSettingsUtil.getSettings(
			new CompanyServiceSettingsLocator(
				TestPropsValues.getCompanyId(),
				JournalServiceConfiguration.class.getName()));

		ModifiableSettings modifiableSettings =
			settings.getModifiableSettings();

		modifiableSettings.setValue(
			"indexAllArticleVersionsEnabled",
			String.valueOf(indexAllArticleVersionsEnabled));

		modifiableSettings.store();
	}

	@Inject
	private AssetEntryLocalService _assetEntryLocalService;

	@DeleteAfterTestRun
	private CTCollection _ctCollection;

	@Inject
	private CTCollectionLocalService _ctCollectionLocalService;

	@Inject
	private CTEntryLocalService _ctEntryLocalService;

	@DeleteAfterTestRun
	private Group _group;

	private boolean _originalIndexAllArticleVersionsEnabled;

	@Inject
	private Portal _portal;

	@Inject
	private SearchRequestBuilderFactory _searchRequestBuilderFactory;

	@Inject
	private Searcher _searcher;

	@Inject
	private UIDFactory _uidFactory;

}