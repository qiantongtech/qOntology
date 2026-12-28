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

package tech.qiantong.qontology.module.app.controller.admin.graph.vo;

import lombok.Data;

import java.util.List;

@Data
public class AppGraphVO {
    private Long entityId;//任务id
    private Integer entityType;//任务类型 1结构化 2非结构化 3故障
    private Integer releaseStatus;//发布状态 0未发布 1已发布
    private Integer graphId;
    private Long userId;

    private String relationId; // 关系编号
    private String startEntityName; // 主体名称
    private String endEntityName; // 客体名称
    private String startSchemaName; // 主体概念名称
    private String endSchemaName; // 客体概念名称
    private String relationName; // 关系名称
    private String beginTime; // 开始时间
    private String endTime;   // 结束时间
    private Integer pageSize;
    private Integer pageNum;
    private String orderByColumn; // 表格排序字段
    private String isAsc; // 表格排序方向
    private List<String> entityIds;//任务id集合

}
