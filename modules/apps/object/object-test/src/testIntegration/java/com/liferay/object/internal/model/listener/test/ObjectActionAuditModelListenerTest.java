/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.object.internal.model.listener.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.object.constants.ObjectActionExecutorConstants;
import com.liferay.object.constants.ObjectActionTriggerConstants;
import com.liferay.object.model.ObjectAction;
import com.liferay.object.model.ObjectDefinition;
import com.liferay.object.service.ObjectActionLocalService;
import com.liferay.object.test.util.ObjectActionTestUtil;
import com.liferay.object.test.util.ObjectDefinitionTestUtil;
import com.liferay.portal.kernel.audit.AuditMessage;
import com.liferay.portal.kernel.audit.AuditRouter;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.model.ModelListener;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.UnicodePropertiesBuilder;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.util.LinkedList;
import java.util.Queue;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

/**
 * @author Nathaly Gomes
 */
@RunWith(Arquillian.class)
public class ObjectActionAuditModelListenerTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		_auditRouter = (AuditRouter)ReflectionTestUtil.getAndSetFieldValue(
			_objectActionModelListener, "auditRouter",
			ProxyUtil.newProxyInstance(
				AuditRouter.class.getClassLoader(),
				new Class<?>[] {AuditRouter.class},
				(proxy, method, arguments) -> {
					_auditMessages.add((AuditMessage)arguments[0]);

					return null;
				}));

		_objectDefinition = ObjectDefinitionTestUtil.publishObjectDefinition();
	}

	@After
	public void tearDown() throws Exception {
		ReflectionTestUtil.setFieldValue(
			_objectActionModelListener, "auditRouter", _auditRouter);
	}

	@Test
	public void testOnBeforeUpdate() throws Exception {
		ObjectAction objectAction = ObjectActionTestUtil.addObjectAction(
			ObjectActionExecutorConstants.KEY_WEBHOOK,
			ObjectActionTriggerConstants.KEY_ON_AFTER_ADD, _objectDefinition,
			UnicodePropertiesBuilder.put(
				"url", RandomTestUtil.randomString()
			).build());

		_auditMessages.clear();

		String externalReferenceCode = objectAction.getExternalReferenceCode();

		objectAction.setExternalReferenceCode(RandomTestUtil.randomString());

		objectAction = _objectActionLocalService.updateObjectAction(
			objectAction);

		Assert.assertEquals(
			_auditMessages.toString(), 1, _auditMessages.size());

		AuditMessage auditMessage = _auditMessages.poll();

		JSONAssert.assertEquals(
			JSONUtil.put(
				"attributes",
				JSONUtil.putAll(
					JSONUtil.put(
						"name", "externalReferenceCode"
					).put(
						"newValue", objectAction.getExternalReferenceCode()
					).put(
						"oldValue", externalReferenceCode
					))
			).toString(),
			String.valueOf(auditMessage.getAdditionalInfo()),
			JSONCompareMode.STRICT_ORDER);

		_objectActionLocalService.updateObjectAction(objectAction);

		Assert.assertEquals(
			_auditMessages.toString(), 0, _auditMessages.size());
	}

	private final Queue<AuditMessage> _auditMessages = new LinkedList<>();
	private AuditRouter _auditRouter;

	@Inject
	private ObjectActionLocalService _objectActionLocalService;

	@Inject(
		filter = "component.name=com.liferay.object.internal.model.listener.ObjectActionAuditModelListener"
	)
	private ModelListener<ObjectAction> _objectActionModelListener;

	@DeleteAfterTestRun
	private ObjectDefinition _objectDefinition;

}