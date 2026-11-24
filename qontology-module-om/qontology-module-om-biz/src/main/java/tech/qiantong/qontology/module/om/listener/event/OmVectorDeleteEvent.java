/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * This file is part of qOntology Ontology Engineering Platform (Open Source Edition).
 *
 * qOntology is licensed under Apache License 2.0 with additional qOntology terms.
 * You may use qOntology for commercial purposes, but you may not remove, hide,
 * modify, or replace the qOntology logo, copyright notices, license notices,
 * or attribution information without a separate commercial license.
 *
 * White-label use, OEM distribution, rebranding, or presenting qOntology as
 * another product requires separate commercial authorization from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * Business License: https://community.qontology.ai/business/policy.html
 * See the LICENSE file in the project root for full license information.
 */

package tech.qiantong.qontology.module.om.listener.event;

import java.util.List;

/**
 * 向量文档批量删除事件。
 *
 * @author qOntology
 * @date 2026-11-24
 * @param documentIds 待删除的向量文档 ID 集合
 */
public record OmVectorDeleteEvent(List<String> documentIds) {

    public OmVectorDeleteEvent {
        documentIds = List.copyOf(documentIds);
    }
}
