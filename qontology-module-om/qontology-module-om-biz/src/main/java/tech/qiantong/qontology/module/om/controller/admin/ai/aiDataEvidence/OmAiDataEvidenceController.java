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

package tech.qiantong.qontology.module.om.controller.admin.ai.aiDataEvidence;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.Arrays;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiDataEvidence.vo.*;
import tech.qiantong.qontology.module.om.service.ai.aiDataEvidence.IOmAiDataEvidenceService;
import tech.qiantong.qontology.common.annotation.Log;
import tech.qiantong.qontology.common.enums.BusinessType;
import tech.qiantong.qontology.core.controller.BaseController;
import tech.qiantong.qontology.core.domain.CommonResult;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;


/** AI候选数据证据关联 Controller。 */
@Tag(name = "AI候选数据证据关联")
@RestController
@RequestMapping("/om/aiDataEvidence")
@Validated
public class OmAiDataEvidenceController extends BaseController {
    @Resource
    private IOmAiDataEvidenceService service;


    /** 查询AI候选数据证据关联列表。 */
    @Operation(summary = "查询AI候选数据证据关联列表")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<OmAiDataEvidenceRespVO>> list(OmAiDataEvidencePageReqVO reqVO) {
        return CommonResult.success(BeanUtils.toBean(service.getOmAiDataEvidencePage(reqVO), OmAiDataEvidenceRespVO.class));
    }

    /** 获取AI候选数据证据关联详细信息。 */
    @Operation(summary = "获取AI候选数据证据关联详细信息")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:list')")
    @GetMapping("/{id}")
    public CommonResult<OmAiDataEvidenceRespVO> getInfo(@PathVariable Long id) {
        return CommonResult.success(BeanUtils.toBean(service.getOmAiDataEvidenceById(id), OmAiDataEvidenceRespVO.class));
    }

    /** 新增AI候选数据证据关联。 */
    @Operation(summary = "新增AI候选数据证据关联")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:add')")
    @Log(title = "AI候选数据证据关联", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody OmAiDataEvidenceSaveReqVO reqVO) {
        return CommonResult.toAjax(service.createOmAiDataEvidence(reqVO));
    }

    /** 修改AI候选数据证据关联。 */
    @Operation(summary = "修改AI候选数据证据关联")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:edit')")
    @Log(title = "AI候选数据证据关联", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody OmAiDataEvidenceSaveReqVO reqVO) {
        return CommonResult.toAjax(service.updateOmAiDataEvidence(reqVO));
    }

    /** 删除AI候选数据证据关联。 */
    @Operation(summary = "删除AI候选数据证据关联")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:remove')")
    @Log(title = "AI候选数据证据关联", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(service.removeOmAiDataEvidence(Arrays.asList(ids)));
    }

}
