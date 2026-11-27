/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
 */
package tech.qiantong.qontology.module.om.service.qa.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaMessageRespVO;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaSessionRespVO;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaSourceRespVO;
import tech.qiantong.qontology.module.om.dal.dataobject.qa.OmQaMessageDO;
import tech.qiantong.qontology.module.om.dal.dataobject.qa.OmQaSessionDO;
import tech.qiantong.qontology.module.om.dal.mapper.qa.OmQaMessageMapper;
import tech.qiantong.qontology.module.om.dal.mapper.qa.OmQaSessionMapper;
import tech.qiantong.qontology.module.om.service.qa.IOmQaSessionService;

/** 本体问答会话持久化服务实现。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OmQaSessionServiceImpl implements IOmQaSessionService {

    /** 新会话标题截取长度。 */
    private static final int TITLE_MAX_LENGTH = 30;

    private final OmQaSessionMapper sessionMapper;
    private final OmQaMessageMapper messageMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long resolveSessionAndSaveQuestion(Long requestSessionId, Long userId, Long workspaceId,
                                              Long projectId, Long versionId, String question) {
        OmQaSessionDO session;
        if (requestSessionId != null) {
            session = lockSession(requestSessionId);
            if (!userId.equals(session.getUserId())) {
                throw new ServiceException("会话不存在或无权访问", 601);
            }
        } else {
            session = OmQaSessionDO.builder()
                    .workspaceId(workspaceId)
                    .userId(userId)
                    .title(question.trim().length() > TITLE_MAX_LENGTH
                            ? question.trim().substring(0, TITLE_MAX_LENGTH) : question.trim())
                    .projectId(projectId)
                    .versionId(versionId)
                    .lastMessageTime(new Date())
                    .build();
            sessionMapper.insert(session);
        }
        appendMessageLocked(OmQaMessageDO.builder()
                .sessionId(session.getId())
                .role("user")
                .content(question)
                .status(OmQaMessageDO.STATUS_OK)
                .build());
        return session.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void appendMessage(OmQaMessageDO message) {
        lockSession(message.getSessionId());
        appendMessageLocked(message);
    }

    /** 会话行已加锁时写入消息并刷新最后消息时间。 */
    private void appendMessageLocked(OmQaMessageDO message) {
        messageMapper.insert(message);
        OmQaSessionDO update = new OmQaSessionDO();
        update.setId(message.getSessionId());
        update.setLastMessageTime(new Date());
        sessionMapper.updateById(update);
    }

    @Override
    public List<OmQaSessionRespVO> listUserSessions(Long userId, String title) {
        List<OmQaSessionDO> sessions = sessionMapper.selectList(Wrappers.<OmQaSessionDO>lambdaQuery()
                .eq(OmQaSessionDO::getUserId, userId)
                .like(title != null && !title.isBlank(), OmQaSessionDO::getTitle, title)
                .orderByDesc(OmQaSessionDO::getLastMessageTime)
                .orderByDesc(OmQaSessionDO::getId));
        return BeanUtils.toBean(sessions, OmQaSessionRespVO.class);
    }

    @Override
    public List<OmQaMessageRespVO> listSessionMessages(Long sessionId, Long userId) {
        requireOwnedSession(sessionId, userId);
        List<OmQaMessageDO> messages = messageMapper.selectList(Wrappers.<OmQaMessageDO>lambdaQuery()
                .eq(OmQaMessageDO::getSessionId, sessionId)
                .orderByAsc(OmQaMessageDO::getId));
        return messages.stream().map(this::toMessageRespVO).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSession(Long sessionId, Long userId) {
        OmQaSessionDO session = lockSession(sessionId);
        if (!session.getUserId().equals(userId)) {
            throw new ServiceException("会话不存在或无权访问", 601);
        }
        messageMapper.delete(Wrappers.<OmQaMessageDO>lambdaQuery()
                .eq(OmQaMessageDO::getSessionId, sessionId));
        sessionMapper.deleteById(sessionId);
    }

    @Override
    public OmQaSessionDO getSession(Long sessionId) {
        return sessionId == null ? null : sessionMapper.selectById(sessionId);
    }

    /** 锁定未删除的会话行，避免删除与并发写入交错。 */
    private OmQaSessionDO lockSession(Long sessionId) {
        OmQaSessionDO session = sessionMapper.selectOne(Wrappers.<OmQaSessionDO>lambdaQuery()
                .eq(OmQaSessionDO::getId, sessionId)
                .last("FOR UPDATE"));
        if (session == null) {
            throw new ServiceException("会话不存在或无权访问", 601);
        }
        return session;
    }

    /** 校验会话存在且属于当前用户。 */
    private OmQaSessionDO requireOwnedSession(Long sessionId, Long userId) {
        OmQaSessionDO session = getSession(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new ServiceException("会话不存在或无权访问", 601);
        }
        return session;
    }

    /** DO 转 Response VO，反序列化 JSON 列表字段。 */
    private OmQaMessageRespVO toMessageRespVO(OmQaMessageDO message) {
        OmQaMessageRespVO vo = new OmQaMessageRespVO();
        vo.setId(message.getId());
        vo.setRole(message.getRole());
        vo.setContent(message.getContent());
        vo.setStatus(message.getStatus());
        vo.setAnswerLevel(message.getAnswerLevel());
        vo.setCypher(message.getCypher());
        vo.setConfidence(message.getConfidence());
        vo.setCreateTime(message.getCreateTime());
        vo.setEntities(parseList(message.getEntities(), String.class));
        vo.setReasoningSteps(parseList(message.getReasoningSteps(), String.class));
        vo.setSources(parseList(message.getSources(), OmQaSourceRespVO.class));
        return vo;
    }

    /** 安全解析 JSON 数组字符串，异常数据降级为空列表。 */
    private <T> List<T> parseList(String json, Class<T> clazz) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return JSON.parseArray(json, clazz);
        } catch (RuntimeException exception) {
            log.warn("qa_message json field parse failed, type={}", clazz.getSimpleName(), exception);
            return List.of();
        }
    }
}
