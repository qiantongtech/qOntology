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

import java.util.List;

/**
 * 组合观察者，广播到所有注册的观察者。
 *
 * @author qontology
 * @date 2026-10-14
 */
public final class CompositeAiInvocationObserver implements AiInvocationObserver {
    private final List<AiInvocationObserver> observers;

    public CompositeAiInvocationObserver(List<AiInvocationObserver> observers) {
        this.observers = List.copyOf(observers);
    }

    @Override
    public void onSuccess(AiInvocation invocation, long durationMillis, int attempts) {
        observers.forEach(observer -> observer.onSuccess(invocation, durationMillis, attempts));
    }

    @Override
    public void onFailure(AiInvocation invocation, long durationMillis, int attempts, Throwable failure) {
        observers.forEach(observer -> observer.onFailure(invocation, durationMillis, attempts, failure));
    }
}
