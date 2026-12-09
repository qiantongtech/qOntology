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

package tech.qiantong.qontology.module.om.service.qa;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tech.qiantong.qontology.ai.api.knowledge.AiKnowledgeService;
import tech.qiantong.qontology.ai.api.knowledge.AiVectorDocument;
import tech.qiantong.qontology.ai.api.model.AiModelRef;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.module.ai.api.modelMarket.IAiModelApiService;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeAttributeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.omtarget.OmTargetDO;
import tech.qiantong.qontology.module.om.dal.dataobject.relation.OmObjectTypeRelationDO;
import tech.qiantong.qontology.module.om.dal.mapper.object.OmObjectTypeAttributeMapper;
import tech.qiantong.qontology.module.om.dal.mapper.object.OmObjectTypeMapper;
import tech.qiantong.qontology.module.om.dal.mapper.omtarget.OmTargetMapper;
import tech.qiantong.qontology.module.om.dal.mapper.relation.OmObjectTypeRelationMapper;
import tech.qiantong.qontology.module.om.listener.OmVectorDocuments;
import tech.qiantong.qontology.module.ai.api.modelMarket.AiSystemModelConfigChangedEvent;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import java.util.Objects;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;

/** 用当前系统默认向量模型重建已有本体元素的向量索引。 */
@Service
@RequiredArgsConstructor
public class OmQaVectorReindexService {

    private final AiKnowledgeService knowledgeService;
    private final IAiModelApiService modelApi;
    private final OmVectorDocuments vectorDocuments;
    private final OmTargetMapper targetMapper;
    private final OmObjectTypeMapper objectTypeMapper;
    private final OmObjectTypeAttributeMapper attributeMapper;
    private final OmObjectTypeRelationMapper relationMapper;
    private final AtomicBoolean rebuilding = new AtomicBoolean();

    public boolean isRebuilding() {
        return rebuilding.get();
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSystemModelConfigChanged(AiSystemModelConfigChangedEvent event) {
        if (!Objects.equals(event.previousEmbeddingModelId(), event.embeddingModelId())
                || !event.embeddingIndexReady()) {
            rebuild();
        }
    }

    public int rebuild() {
        if (!rebuilding.compareAndSet(false, true)) {
            throw new ServiceException("向量索引正在重建，请稍后再试");
        }
        try {
            AiModelRef model = modelApi.getDefaultEmbeddingModelRef();
            int count = 0;
            count += index(model, targetMapper.selectList(new QueryWrapper<OmTargetDO>()
                    .eq("valid_flag", true)), vectorDocuments::target);
            count += index(model, objectTypeMapper.selectList(new QueryWrapper<OmObjectTypeDO>()
                    .eq("valid_flag", true)), vectorDocuments::objectType);
            count += index(model, attributeMapper.selectList(new QueryWrapper<OmObjectTypeAttributeDO>()
                    .eq("valid_flag", true)), vectorDocuments::attribute);
            count += index(model, relationMapper.selectList(new QueryWrapper<OmObjectTypeRelationDO>()
                    .eq("valid_flag", true)), vectorDocuments::relation);
            modelApi.markDefaultEmbeddingIndexReady(model);
            return count;
        } finally {
            rebuilding.set(false);
        }
    }

    private <T> int index(AiModelRef model, List<T> source, Function<T, AiVectorDocument> convert) {
        List<AiVectorDocument> batch = new ArrayList<>(32);
        for (T item : source) {
            batch.add(convert.apply(item));
            if (batch.size() == 32) {
                knowledgeService.index(model, batch);
                batch.clear();
            }
        }
        if (!batch.isEmpty()) {
            knowledgeService.index(model, batch);
        }
        return source.size();
    }
}
