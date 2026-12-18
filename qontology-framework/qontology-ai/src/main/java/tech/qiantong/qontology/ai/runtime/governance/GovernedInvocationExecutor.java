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

package tech.qiantong.qontology.ai.runtime.governance;

import tech.qiantong.qontology.ai.enums.AiErrorCode;
import tech.qiantong.qontology.ai.core.exception.AiException;
import tech.qiantong.qontology.ai.core.exception.AiInvocationErrors;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Predicate;

/**
 * 受治理的调用执行器，负责超时控制和重试。
 *
 * @author qontology
 * @date 2026-10-14
 */
public final class GovernedInvocationExecutor {
    private final ExecutorService executorService;
    private final AiRuntimePolicy policy;
    private final AiInvocationObserver observer;

    public GovernedInvocationExecutor(
            ExecutorService executorService,
            AiRuntimePolicy policy,
            AiInvocationObserver observer) {
        this.executorService = executorService;
        this.policy = policy;
        this.observer = observer;
    }

    public <T> T execute(AiInvocation invocation, Callable<T> operation) {
        return execute(invocation, operation, policy.maxAttempts(), failure -> {
            AiErrorCode code = AiInvocationErrors.classify(failure).getCode();
            return code == AiErrorCode.INVOCATION_TIMEOUT || code == AiErrorCode.PROVIDER_UNAVAILABLE
                    || code == AiErrorCode.INVOCATION_CONNECTION_ERROR;
        });
    }

    public <T> T executeOnce(AiInvocation invocation, Callable<T> operation) {
        return execute(invocation, operation, 1, failure -> false);
    }

    public <T> T executeStream(AiInvocation invocation, Callable<T> operation,
                               Predicate<Throwable> retryableFailure) {
        return execute(invocation, operation, policy.maxAttempts(), retryableFailure);
    }

    private <T> T execute(AiInvocation invocation, Callable<T> operation, int maxAttempts,
                          Predicate<Throwable> retryableFailure) {
        long startedAt = System.nanoTime();
        Throwable lastFailure = null;
        int attempts = 0;
        while (attempts < maxAttempts) {
            attempts++;
            Future<T> future;
            try {
                future = executorService.submit(operation);
            } catch (RejectedExecutionException exception) {
                lastFailure = exception;
                break;
            }
            try {
                T value = future.get(policy.timeout().toMillis(), TimeUnit.MILLISECONDS);
                observer.onSuccess(invocation, elapsedMillis(startedAt), attempts);
                return value;
            } catch (TimeoutException exception) {
                future.cancel(true);
                lastFailure = new AiException(AiErrorCode.INVOCATION_TIMEOUT,
                        "模型调用超时，已超过 " + policy.timeout().toMillis() + " 毫秒。", exception);
            } catch (InterruptedException exception) {
                future.cancel(true);
                Thread.currentThread().interrupt();
                lastFailure = exception;
                break;
            } catch (ExecutionException exception) {
                lastFailure = exception.getCause() == null ? exception : exception.getCause();
            }
            if (attempts < maxAttempts && !retryableFailure.test(lastFailure)) {
                break;
            }
        }
        observer.onFailure(invocation, elapsedMillis(startedAt), attempts, lastFailure);
        if (lastFailure instanceof Error error) {
            throw error;
        }
        throw AiInvocationErrors.classify(lastFailure);
    }

    private static long elapsedMillis(long startedAt) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
    }
}
