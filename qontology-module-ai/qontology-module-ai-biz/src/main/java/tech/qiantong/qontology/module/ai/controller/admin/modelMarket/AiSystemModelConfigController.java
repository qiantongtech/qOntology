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
package tech.qiantong.qontology.module.ai.controller.admin.modelMarket;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qontology.common.annotation.Log;
import tech.qiantong.qontology.common.enums.BusinessType;
import tech.qiantong.qontology.core.domain.CommonResult;
import tech.qiantong.qontology.module.ai.api.modelMarket.AiSystemModelConfigDTO;
import tech.qiantong.qontology.module.ai.service.modelMarket.IAiModelService;

/** 系统模型配置只有一条记录，只提供查询和修改。 */
@Tag(name = "系统模型配置")
@RestController
@RequestMapping("/ai/system-model-config")
public class AiSystemModelConfigController {

    @Resource
    private IAiModelService aiModelService;

    @Operation(summary = "查询系统模型配置")
    @PreAuthorize("@ss.hasPermi('ai:modelMarket:key:list')")
    @GetMapping
    public CommonResult<AiSystemModelConfigDTO> getConfig() {
        return CommonResult.success(aiModelService.getSystemModelConfig());
    }

    @Operation(summary = "修改系统模型配置")
    @PreAuthorize("@ss.hasPermi('ai:modelMarket:key:edit')")
    @Log(title = "系统模型配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Boolean> updateConfig(@RequestBody AiSystemModelConfigDTO config) {
        aiModelService.saveSystemModelConfig(config);
        return CommonResult.success(true);
    }
}
