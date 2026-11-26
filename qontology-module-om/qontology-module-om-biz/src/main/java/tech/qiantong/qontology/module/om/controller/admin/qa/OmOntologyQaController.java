/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
 */
package tech.qiantong.qontology.module.om.controller.admin.qa;

import com.alibaba.fastjson2.JSON;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import tech.qiantong.qontology.core.controller.BaseController;
import tech.qiantong.qontology.core.domain.CommonResult;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaAskReqVO;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaMessageRespVO;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaSessionRespVO;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaStreamEventVO;
import tech.qiantong.qontology.module.om.service.qa.IOmOntologyQaService;
import tech.qiantong.qontology.module.om.service.qa.IOmQaSessionService;

/** 本体知识问答 Controller。 */
@Slf4j
@Tag(name = "本体知识问答")
@RestController
@RequestMapping("/om/qa")
@Validated
@RequiredArgsConstructor
public class OmOntologyQaController extends BaseController {

    private final IOmOntologyQaService qaService;
    private final IOmQaSessionService qaSessionService;

    /**
     * 通过 SSE 持续输出语义抽取、本体召回、图查询和回答增量，并按会话持久化问答内容。
     *
     * @param reqVO    问题、会话及知识范围
     * @param response HTTP 响应
     * @return 问答事件流
     */
    @Operation(summary = "本体知识问答（SSE）")
    @PostMapping(value = "/ask", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> ask(@Valid @RequestBody OmQaAskReqVO reqVO,
                                             HttpServletResponse response) {
        fillUserIdentity(reqVO);
        response.setHeader("X-Accel-Buffering", "no");
        response.setHeader("Cache-Control", "no-cache");
        return qaService.ask(reqVO).map(event -> ServerSentEvent.<String>builder()
                .event("message").data(JSON.toJSONString(event)).build());
    }

    /**
     * 查询当前用户的问答会话列表。
     *
     * @param title 标题模糊搜索关键字，可为空
     * @return 会话列表（按最后消息时间倒序）
     */
    @Operation(summary = "查询问答会话列表")
    @GetMapping("/sessions")
    public CommonResult<List<OmQaSessionRespVO>> sessions(
            @RequestParam(value = "title", required = false) String title) {
        return CommonResult.success(qaSessionService.listUserSessions(getUserId(), title));
    }

    /**
     * 查询指定会话的全部问答消息。
     *
     * @param sessionId 会话编号
     * @return 消息列表（按时间正序）
     */
    @Operation(summary = "查询会话消息")
    @GetMapping("/sessions/{sessionId}/messages")
    public CommonResult<List<OmQaMessageRespVO>> messages(@PathVariable("sessionId") Long sessionId) {
        return CommonResult.success(qaSessionService.listSessionMessages(sessionId, getUserId()));
    }

    /**
     * 删除指定会话及其消息。
     *
     * @param sessionId 会话编号
     * @return 删除结果
     */
    @Operation(summary = "删除问答会话")
    @DeleteMapping("/sessions/{sessionId}")
    public CommonResult<Boolean> removeSession(@PathVariable("sessionId") Long sessionId) {
        qaSessionService.deleteSession(sessionId, getUserId());
        return CommonResult.success(true);
    }

    /** 注入登录用户身份，供问答落库使用；无登录态时跳过持久化而不是阻断问答。 */
    private void fillUserIdentity(OmQaAskReqVO reqVO) {
        try {
            reqVO.setUserId(getUserId());
            reqVO.setWorkspaceId(getWorkSpaceId());
        } catch (Exception exception) {
            log.warn("qa_ask identity unavailable, persistence skipped: {}", exception.getMessage());
        }
    }
}
