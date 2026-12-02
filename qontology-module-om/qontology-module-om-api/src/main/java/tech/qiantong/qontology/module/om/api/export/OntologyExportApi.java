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

package tech.qiantong.qontology.module.om.api.export;

/**
 * 本体模型导出接口
 *
 * 只读导出指定版本的本体模型，项目及版本归属由调用方校验
 */
public interface OntologyExportApi {
    /**
     * 导出指定项目版本的 OWL 本体文档
     *
     * @param versionId 待导出的项目版本 ID
     * @param namespace 本体命名空间，作为导出资源标识的前缀
     * @param projectName 写入本体标签的项目名称
     * @param versionName 写入本体版本信息的版本名称
     * @return UTF-8 编码的本体文档字节数组
     */
    byte[] exportOwl(Long versionId, String namespace, String projectName, String versionName);

    /**
     * 导出指定项目版本的 Turtle 本体文档
     *
     * @param versionId 待导出的项目版本 ID
     * @param namespace 本体命名空间，作为导出资源标识的前缀
     * @param projectName 写入本体标签的项目名称
     * @param versionName 写入本体版本信息的版本名称
     * @return UTF-8 编码的本体文档字节数组
     */
    byte[] exportTurtle(Long versionId, String namespace, String projectName, String versionName);
}
