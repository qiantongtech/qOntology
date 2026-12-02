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

package tech.qiantong.qontology.module.om.controller.admin.qa;

import com.alibaba.fastjson2.JSON;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import reactor.core.Disposable;
import reactor.core.Disposables;
import reactor.core.publisher.Flux;
import tech.qiantong.qontology.core.controller.BaseController;
import tech.qiantong.qontology.core.domain.CommonResult;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaAskReqVO;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaMessageRespVO;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaSessionRespVO;
import tech.qiantong.qontology.module.om.service.qa.IOmOntologyQaService;
import tech.qiantong.qontology.module.om.service.qa.IOmQaSessionService;

import java.time.Duration;
import java.util.List;

/** 本体知识问答 Controller。 */
@Slf4j
@Tag(name = "本体知识问答")
@RestController
@RequestMapping("/om/qa")
@Validated
@RequiredArgsConstructor
public class OmOntologyQaController extends BaseController {

    private static final Duration SSE_HEARTBEAT_INTERVAL = Duration.ofSeconds(2);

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
        return Flux.create(sink -> {
            Disposable.Composite subscriptions = Disposables.composite();
            sink.onDispose(subscriptions);
            subscriptions.add(Flux.interval(SSE_HEARTBEAT_INTERVAL)
                    .map(tick -> ServerSentEvent.<String>builder().comment("heartbeat").build())
                    .subscribe(sink::next, sink::error));
            subscriptions.add(qaService.ask(reqVO)
                    .map(event -> ServerSentEvent.<String>builder()
                            .event("message").data(JSON.toJSONString(event)).build())
                    .subscribe(sink::next, sink::error, sink::complete));
        });
    }

    /** 客户端主动断开 SSE 时无需再返回错误响应。 */
    @ExceptionHandler(AsyncRequestNotUsableException.class)
    public void handleClientDisconnect(AsyncRequestNotUsableException exception) {
        log.debug("ontology_qa client disconnected: {}", exception.getMessage());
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

    /** 删除当前用户拥有的会话消息。 */
    @Operation(summary = "删除会话消息")
    @DeleteMapping("/sessions/{sessionId}/messages/{messageId}")
    public CommonResult<List<Long>> removeMessage(@PathVariable("sessionId") Long sessionId,
                                                  @PathVariable("messageId") Long messageId) {
        return CommonResult.success(qaSessionService.deleteMessage(sessionId, messageId, getUserId()));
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
