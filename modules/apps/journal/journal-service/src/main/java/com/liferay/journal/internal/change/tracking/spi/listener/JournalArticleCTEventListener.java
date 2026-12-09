/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.journal.internal.change.tracking.spi.listener;

import com.liferay.asset.kernel.model.AssetEntry;
import com.liferay.asset.kernel.service.AssetEntryLocalService;
import com.liferay.change.tracking.constants.CTConstants;
import com.liferay.change.tracking.model.CTEntry;
import com.liferay.change.tracking.spi.exception.CTEventException;
import com.liferay.change.tracking.spi.listener.CTEventListener;
import com.liferay.journal.model.JournalArticle;
import com.liferay.journal.service.JournalArticleLocalService;
import com.liferay.journal.util.comparator.ArticleVersionComparator;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.change.tracking.CTCollectionThreadLocal;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.search.Indexer;
import com.liferay.portal.kernel.transaction.TransactionCallbackUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.workflow.WorkflowConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author David Truong
 */
@Component(service = CTEventListener.class)
public class JournalArticleCTEventListener implements CTEventListener {

	@Override
	public void onBeforeDiscard(
			long ctCollectionId, Map<Long, List<CTEntry>> relatedCTEntriesMap)
		throws CTEventException {

		Set<Long> removedArticleIds = new HashSet<>();

		for (CTEntry ctEntry :
				ListUtil.fromCollection(
					relatedCTEntriesMap.get(
						_portal.getClassNameId(JournalArticle.class)))) {

			if (ctEntry.getChangeType() !=
					CTConstants.CT_CHANGE_TYPE_ADDITION) {

				continue;
			}

			removedArticleIds.add(ctEntry.getModelClassPK());
		}

		if (removedArticleIds.isEmpty()) {
			return;
		}

		List<JournalArticle> remainingArticles = new ArrayList<>();

		try (SafeCloseable safeCloseable =
				CTCollectionThreadLocal.setCTCollectionIdWithSafeCloseable(
					ctCollectionId)) {

			Map<Long, JournalArticle> removedArticlesMap = new HashMap<>();

			for (long removedArticleId : removedArticleIds) {
				JournalArticle removedArticle =
					_journalArticleLocalService.fetchJournalArticle(
						removedArticleId);

				if (removedArticle == null) {
					continue;
				}

				removedArticlesMap.putIfAbsent(
					removedArticle.getResourcePrimKey(), removedArticle);
			}

			Set<Long> assetEntryIds = new HashSet<>();

			for (CTEntry ctEntry :
					ListUtil.fromCollection(
						relatedCTEntriesMap.get(
							_portal.getClassNameId(AssetEntry.class)))) {

				assetEntryIds.add(ctEntry.getModelClassPK());
			}

			for (JournalArticle removedArticle : removedArticlesMap.values()) {
				List<JournalArticle> articles =
					_journalArticleLocalService.getArticles(
						removedArticle.getGroupId(),
						removedArticle.getArticleId(), QueryUtil.ALL_POS,
						QueryUtil.ALL_POS,
						ArticleVersionComparator.getInstance(false));

				_updateAssetEntry(
					articles, assetEntryIds, removedArticleIds,
					removedArticle.getResourcePrimKey());

				for (JournalArticle article : articles) {
					if (removedArticleIds.contains(article.getId()) ||
						(article.getCtCollectionId() != ctCollectionId)) {

						continue;
					}

					remainingArticles.add(article);
				}
			}
		}
		catch (PortalException portalException) {
			throw new CTEventException(portalException);
		}

		if (remainingArticles.isEmpty()) {
			return;
		}

		TransactionCallbackUtil.registerCommitCallback(
			() -> {
				try (SafeCloseable safeCloseable =
						CTCollectionThreadLocal.
							setCTCollectionIdWithSafeCloseable(
								ctCollectionId)) {

					_journalArticleIndexer.reindex(remainingArticles);
				}

				return null;
			});
	}

	private void _updateAssetEntry(
			List<JournalArticle> articles, Set<Long> assetEntryIds,
			Set<Long> removedArticleIds, long resourcePrimKey)
		throws PortalException {

		JournalArticle latestApprovedArticle = null;
		JournalArticle previousApprovedArticle = null;

		for (JournalArticle article : articles) {
			if (article.getStatus() != WorkflowConstants.STATUS_APPROVED) {
				continue;
			}

			if (latestApprovedArticle == null) {
				latestApprovedArticle = article;
			}

			if (!removedArticleIds.contains(article.getId())) {
				previousApprovedArticle = article;

				break;
			}
		}

		if ((latestApprovedArticle == null) ||
			(previousApprovedArticle == null) ||
			!removedArticleIds.contains(latestApprovedArticle.getId())) {

			return;
		}

		AssetEntry assetEntry = _assetEntryLocalService.fetchEntry(
			JournalArticle.class.getName(), resourcePrimKey);

		if ((assetEntry == null) ||
			assetEntryIds.contains(assetEntry.getEntryId())) {

			return;
		}

		assetEntry.setListable(
			_journalArticleLocalService.isListable(latestApprovedArticle));
		assetEntry.setPublishDate(previousApprovedArticle.getDisplayDate());
		assetEntry.setExpirationDate(
			previousApprovedArticle.getExpirationDate());

		assetEntry = _assetEntryLocalService.updateVisible(assetEntry, true);

		assetEntry.setModifiedDate(previousApprovedArticle.getModifiedDate());
		assetEntry.setTitle(previousApprovedArticle.getTitleMapAsXML());

		_assetEntryLocalService.updateAssetEntry(assetEntry);
	}

	@Reference
	private AssetEntryLocalService _assetEntryLocalService;

	@Reference(
		target = "(indexer.class.name=com.liferay.journal.model.JournalArticle)"
	)
	private Indexer<JournalArticle> _journalArticleIndexer;

	@Reference
	private JournalArticleLocalService _journalArticleLocalService;

	@Reference
	private Portal _portal;

}