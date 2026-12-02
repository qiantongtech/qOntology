/*
 * This file is part of qOntology.
 *
 * Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qOntology logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qontology.cn/business/policy.html
 */

package tech.qiantong.qontology.module.om.service.qa;

import java.util.List;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaMessageRespVO;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaSessionRespVO;
import tech.qiantong.qontology.module.om.dal.dataobject.qa.OmQaMessageDO;
import tech.qiantong.qontology.module.om.dal.dataobject.qa.OmQaSessionDO;

/** 本体问答会话持久化服务。 */
public interface IOmQaSessionService {

    /**
     * 解析或创建会话，并在同一事务内保存本轮用户问题。
     *
     * @param requestSessionId 前端传入的会话ID，可为空
     * @param userId           当前用户ID
     * @param workspaceId      工作区ID
     * @param projectId        项目ID
     * @param versionId        项目版本ID
     * @param question         本轮问题（用于新会话标题和消息内容）
     * @return 会话ID
     */
    Long resolveSessionAndSaveQuestion(Long requestSessionId, Long userId, Long workspaceId,
                                       Long projectId, Long versionId, String question);

    /** 落库一条问答消息，并刷新会话的最后消息时间。 */
    void appendMessage(OmQaMessageDO message);

    /** 查询当前用户的会话列表，按最后消息时间倒序。 */
    List<OmQaSessionRespVO> listUserSessions(Long userId, String title);

    /** 查询会话内的全部消息（校验归属）。 */
    List<OmQaMessageRespVO> listSessionMessages(Long sessionId, Long userId);

    /** 删除会话及其全部消息（校验归属）。 */
    void deleteSession(Long sessionId, Long userId);

    /** 删除指定消息，用户问题连同其后同轮回答一起删除。 */
    List<Long> deleteMessage(Long sessionId, Long messageId, Long userId);

    /** 按ID查询会话，不存在时返回空。 */
    OmQaSessionDO getSession(Long sessionId);
}
