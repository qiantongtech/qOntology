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


package tech.qiantong.qontology.arangodb.core.wrapper.core;

import java.util.Collection;

/**
 * @description: map字段查询
 * @author: jinwang
 * @create: 2025-11-11
 */
public interface MapFieldQuery<T, R, Children> {

     Children eq(R propertyFunction, String key, Object value);

     Children like(R propertyFunction, String key, Object value);

     Children gt(R propertyFunction, String key, Object value);

     Children ge(R propertyFunction, String key, Object value);

     Children lt(R propertyFunction, String key, Object value);

     Children le(R propertyFunction, String key, Object value);

     Children in(R propertyFunction, String key, Collection<?> values);

     Children notIn(R propertyFunction, String key, Collection<?> values);

     Children between(R propertyFunction, String key, Object start, Object end);

     /**
      * 模糊匹配集合
      * @param propertyName
      * @param value
      * @return
      */
     Children any(R propertyName,  String key, Collection<?> value);
}
