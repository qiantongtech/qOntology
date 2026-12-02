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

package tech.qiantong.qontology.graphis.core.wrapper.upsert;

import tech.qiantong.qontology.graphis.core.factory.ExecutorFactoryProvider;
import tech.qiantong.qontology.graphis.core.wrapper.AbstractGraphWrapper;

/**
 * 条件查询
 * @author wang
 * @date 2025/11/12 14:32
 **/
public class GraphUpsertWrapper<T> extends AbstractGraphWrapper<T> implements UpsertExecutor<T> {

    public GraphUpsertWrapper(Class<T> entityType) {
        super.delegate = ExecutorFactoryProvider.getFactory().createUpsertExecutor(entityType);
    }
}
