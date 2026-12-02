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

package tech.qiantong.qontology.module.om.controller.admin.ai.aiEnumType;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.Arrays;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiEnumType.vo.*;
import tech.qiantong.qontology.module.om.service.ai.aiEnumType.IOmAiEnumTypeService;
import tech.qiantong.qontology.common.annotation.Log;
import tech.qiantong.qontology.common.enums.BusinessType;
import tech.qiantong.qontology.core.controller.BaseController;
import tech.qiantong.qontology.core.domain.CommonResult;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import java.util.List;
import java.util.Map;
import tech.qiantong.qontology.module.om.service.ai.OmAiCandidateDeleteGuard;
import tech.qiantong.qontology.module.om.service.ai.aiModeling.IOmAiModelingService;


/** AI候选枚举类型 Controller。 */
@Tag(name = "AI候选枚举类型")
@RestController
@RequestMapping("/om/aiEnumType")
@Validated
public class OmAiEnumTypeController extends BaseController {
    @Resource
    private IOmAiEnumTypeService service;

    @Resource
    private IOmAiModelingService modelingService;

    @Resource
    private OmAiCandidateDeleteGuard deleteGuard;


    /** 查询AI候选枚举类型列表。 */
    @Operation(summary = "查询AI候选枚举类型列表")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<OmAiEnumTypeRespVO>> list(OmAiEnumTypePageReqVO reqVO) {
        return CommonResult.success(BeanUtils.toBean(service.getOmAiEnumTypePage(reqVO), OmAiEnumTypeRespVO.class));
    }

    /** 获取AI候选枚举类型详细信息。 */
    @Operation(summary = "获取AI候选枚举类型详细信息")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:list')")
    @GetMapping("/{id}")
    public CommonResult<OmAiEnumTypeRespVO> getInfo(@PathVariable Long id) {
        return CommonResult.success(BeanUtils.toBean(service.getOmAiEnumTypeById(id), OmAiEnumTypeRespVO.class));
    }

    /** 新增AI候选枚举类型。 */
    @Operation(summary = "新增AI候选枚举类型")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:add')")
    @Log(title = "AI候选枚举类型", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody OmAiEnumTypeSaveReqVO reqVO) {
        return CommonResult.toAjax(service.createOmAiEnumType(reqVO));
    }

    /** 修改AI候选枚举类型。 */
    @Operation(summary = "修改AI候选枚举类型")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:edit')")
    @Log(title = "AI候选枚举类型", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody OmAiEnumTypeSaveReqVO reqVO) {
        return CommonResult.toAjax(service.updateOmAiEnumType(reqVO));
    }

    /** 删除AI候选枚举类型。 */
    @Operation(summary = "删除AI候选枚举类型")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:remove')")
    @Log(title = "AI候选枚举类型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(service.removeOmAiEnumType(Arrays.asList(ids)));
    }

    /** 删除前校验AI候选枚举类型是否可删除，返回逐条不可删原因。 */
    @Operation(summary = "校验AI候选枚举类型是否可删除")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:remove')")
    @PostMapping("/checkDeletable")
    public CommonResult<Map<Long, String>> checkDeletable(@RequestBody List<Long> ids) {
        return CommonResult.success(deleteGuard.checkDeletable("enum_type", ids));
    }

    /** 查看AI候选枚举类型来源证据。 */
    @Operation(summary = "查看AI候选枚举类型来源证据")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:evidence')")
    @GetMapping("/{id}/evidence")
    public CommonResult<List<Map<String, Object>>> evidence(@PathVariable Long id) {
        return CommonResult.success(modelingService.evidence("enum_type", id));
    }

    /** 采纳AI候选枚举类型。 */
    @Operation(summary = "采纳AI候选枚举类型")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:adopt')")
    @Log(title = "AI候选枚举类型", businessType = BusinessType.UPDATE)
    @PostMapping("/{id}/adopt")
    public CommonResult<Integer> adopt(@PathVariable Long id) {
        return CommonResult.success(modelingService.adopt("enum_type", id));
    }

}
