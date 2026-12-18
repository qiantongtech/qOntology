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

package tech.qiantong.qontology.ai.core.exception;

import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.core.codec.DecodingException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.UnknownContentTypeException;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.netty.http.client.PrematureCloseException;
import tech.qiantong.qontology.ai.enums.AiErrorCode;

import javax.net.ssl.SSLException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.net.http.HttpTimeoutException;
import java.util.Locale;
import java.util.concurrent.CancellationException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 将模型调用边界的异常转换为可安全展示的错误。 */
public final class AiInvocationErrors {
    private static final Pattern SPRING_AI_STATUS = Pattern.compile("^([45]\\d{2})\\s+-");

    private AiInvocationErrors() {
    }

    public static AiException classify(Throwable failure) {
        boolean connectionFailure = false;
        for (Throwable cause = failure; cause != null && cause.getCause() != cause; cause = cause.getCause()) {
            if (cause instanceof AiException aiException) {
                return aiException;
            }
            if (cause instanceof RejectedExecutionException) {
                return new AiException(AiErrorCode.INVOCATION_BUSY, "系统模型调用资源繁忙，请稍后重试。", failure);
            }
            if (cause instanceof InterruptedException || cause instanceof CancellationException) {
                return new AiException(AiErrorCode.INVOCATION_INTERRUPTED, "模型调用已中断，请重新发起任务。", failure);
            }
            int status = httpStatus(cause);
            if (status >= 400) {
                return httpFailure(status, responseDetail(cause), failure);
            }
            if (cause instanceof SocketTimeoutException || cause instanceof HttpTimeoutException
                    || cause instanceof TimeoutException || cause instanceof io.netty.handler.timeout.TimeoutException) {
                return new AiException(AiErrorCode.INVOCATION_TIMEOUT, "访问模型服务超时，请稍后重试。", failure);
            }
            if (cause instanceof SSLException) {
                return new AiException(AiErrorCode.INVOCATION_CONNECTION_ERROR,
                        "连接模型服务时 TLS 校验或握手失败，请联系管理员检查证书和网络配置。", failure);
            }
            if (cause instanceof DecodingException || cause instanceof UnknownContentTypeException) {
                return new AiException(AiErrorCode.INVALID_MODEL_RESPONSE, "模型服务响应格式无法解析。", failure);
            }
            connectionFailure |= cause instanceof ResourceAccessException || cause instanceof WebClientRequestException
                    || cause instanceof SocketException || cause instanceof UnknownHostException
                    || cause instanceof PrematureCloseException;
        }
        return connectionFailure ? new AiException(AiErrorCode.INVOCATION_CONNECTION_ERROR,
                        "连接模型服务失败，请检查网络或服务地址后重试。", failure)
                : new AiException(AiErrorCode.INVOCATION_FAILED,
                        "系统执行模型调用失败，请联系管理员查看任务日志。", failure);
    }

    private static String responseDetail(Throwable cause) {
        if (cause instanceof RestClientResponseException response) {
            return response.getResponseBodyAsString();
        }
        if (cause instanceof WebClientResponseException response) {
            return response.getResponseBodyAsString();
        }
        return cause.getMessage();
    }

    private static int httpStatus(Throwable cause) {
        if (cause instanceof RestClientResponseException response) {
            return response.getStatusCode().value();
        }
        if (cause instanceof WebClientResponseException response) {
            return response.getStatusCode().value();
        }
        if (cause instanceof TransientAiException || cause instanceof NonTransientAiException) {
            String message = cause.getMessage();
            Matcher matcher = SPRING_AI_STATUS.matcher(message == null ? "" : message);
            if (matcher.find()) {
                return Integer.parseInt(matcher.group(1));
            }
        }
        return 0;
    }

    private static AiException httpFailure(int status, String message, Throwable failure) {
        String detail = message == null ? "" : message.toLowerCase(Locale.ROOT);
        if (status == 413 || ((status == 400 || status == 422) && (detail.contains("context length")
                || detail.contains("maximum context") || detail.contains("context_length_exceeded")
                || detail.contains("input too long") || detail.contains("上下文长度") || detail.contains("输入过长")))) {
            return new AiException(AiErrorCode.CONTEXT_LIMIT_EXCEEDED, "模型输入超过服务允许的长度，请缩小输入范围。", failure);
        }
        return switch (status) {
            case 400, 422 -> new AiException(AiErrorCode.PROVIDER_REQUEST_REJECTED,
                    "模型服务拒绝了请求参数，请检查模型支持的参数和输入格式。", failure);
            case 401 -> new AiException(AiErrorCode.PROVIDER_REQUEST_REJECTED,
                    "模型服务鉴权失败，请检查 API 密钥。", failure);
            case 402 -> new AiException(AiErrorCode.PROVIDER_REQUEST_REJECTED,
                    "模型服务账户余额不足，请检查账户计费状态。", failure);
            case 403 -> new AiException(AiErrorCode.PROVIDER_REQUEST_REJECTED,
                    "模型服务拒绝访问，请检查 API 密钥权限和模型授权。", failure);
            case 404 -> new AiException(AiErrorCode.PROVIDER_REQUEST_REJECTED,
                    "模型服务地址或模型不存在，请检查模型配置。", failure);
            case 408, 504 -> new AiException(AiErrorCode.INVOCATION_TIMEOUT,
                    "模型服务请求超时，请稍后重试。", failure);
            case 429 -> new AiException(AiErrorCode.PROVIDER_RATE_LIMITED,
                    "模型服务触发限流，请稍后重试。", failure);
            default -> status >= 500
                    ? new AiException(AiErrorCode.PROVIDER_UNAVAILABLE,
                            "模型服务或上游网关暂时不可用，请稍后重试（HTTP " + status + "）。", failure)
                    : new AiException(AiErrorCode.PROVIDER_ERROR,
                            "模型服务拒绝了请求（HTTP " + status + "）。", failure);
        };
    }
}
