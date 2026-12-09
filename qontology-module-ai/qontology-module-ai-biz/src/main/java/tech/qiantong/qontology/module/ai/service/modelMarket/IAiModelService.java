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

package tech.qiantong.qontology.module.ai.service.modelMarket;

import com.alibaba.fastjson2.JSONArray;
import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qontology.ai.api.model.AiModelRef;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.ai.controller.admin.modelMarket.vo.AiModelPageReqVO;
import tech.qiantong.qontology.module.ai.controller.admin.modelMarket.vo.AiModelSaveReqVO;
import tech.qiantong.qontology.module.ai.dal.dataobject.modelMarket.AiModelDO;
import tech.qiantong.qontology.module.ai.api.modelMarket.AiSystemModelConfigDTO;


/**
 * AI 模型Service接口
 *
 * @author qontology
 * @date 2025-12-23
 */
public interface IAiModelService extends IService<AiModelDO> {

    /**
     * 创建AI 模型
     *
     * @param createReqVO AI 模型信息
     * @return AI 模型编号
     */
    Long createAiModel(AiModelSaveReqVO createReqVO);

    /**
     * 删除AI 模型
     *
     * @param keyId     密钥id
     * @param modelName 模型名称
     */
    int removeAiModel(Long keyId, String modelName);

    /**
     * 更改模型的启用状态
     *
     * @param aiModel
     * @return
     */
    Boolean changeModelEnable(AiModelSaveReqVO aiModel);

    boolean isDefaultEmbeddingIndexReady();

    void markDefaultEmbeddingIndexReady(AiModelRef model);

    AiSystemModelConfigDTO getSystemModelConfig();

    AiModelRef getDefaultChatModelRef();

    AiModelRef getDefaultEmbeddingModelRef();

    void saveSystemModelConfig(AiSystemModelConfigDTO config);

    AiModelRef resolveEnabledModelRef(Long modelId, Integer modelType);

    /**
     * 获取 qontology-ai 使用的模型引用。
     */
    AiModelRef getModelRef(Long keyId, String modelName);

    /**
     * 获取模型字典
     *
     * @param type 模型类型
     */
    JSONArray getModelDict(Integer type);

    /** 获取指定工作区已启用的模型字典。 */
    JSONArray getModelDict(Integer type, Long workspaceId);

    /**
     * 获取模型分页列表
     *
     * @param modelPage 模型分页参数
     * @return 模型列表
     */
    PageResult<AiModelDO> getModelPage(AiModelPageReqVO modelPage);
}
