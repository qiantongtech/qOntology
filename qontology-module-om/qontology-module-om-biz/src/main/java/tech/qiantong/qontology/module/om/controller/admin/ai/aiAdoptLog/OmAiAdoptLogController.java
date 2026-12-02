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

package tech.qiantong.qontology.module.om.controller.admin.ai.aiAdoptLog;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.Arrays;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiAdoptLog.vo.*;
import tech.qiantong.qontology.module.om.service.ai.aiAdoptLog.IOmAiAdoptLogService;
import tech.qiantong.qontology.common.annotation.Log;
import tech.qiantong.qontology.common.enums.BusinessType;
import tech.qiantong.qontology.core.controller.BaseController;
import tech.qiantong.qontology.core.domain.CommonResult;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;


/** AI候选采纳日志 Controller。 */
@Tag(name = "AI候选采纳日志")
@RestController
@RequestMapping("/om/aiAdoptLog")
@Validated
public class OmAiAdoptLogController extends BaseController {
    @Resource
    private IOmAiAdoptLogService service;


    /** 查询AI候选采纳日志列表。 */
    @Operation(summary = "查询AI候选采纳日志列表")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<OmAiAdoptLogRespVO>> list(OmAiAdoptLogPageReqVO reqVO) {
        return CommonResult.success(BeanUtils.toBean(service.getOmAiAdoptLogPage(reqVO), OmAiAdoptLogRespVO.class));
    }

    /** 获取AI候选采纳日志详细信息。 */
    @Operation(summary = "获取AI候选采纳日志详细信息")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:list')")
    @GetMapping("/{id}")
    public CommonResult<OmAiAdoptLogRespVO> getInfo(@PathVariable Long id) {
        return CommonResult.success(BeanUtils.toBean(service.getOmAiAdoptLogById(id), OmAiAdoptLogRespVO.class));
    }

    /** 新增AI候选采纳日志。 */
    @Operation(summary = "新增AI候选采纳日志")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:add')")
    @Log(title = "AI候选采纳日志", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody OmAiAdoptLogSaveReqVO reqVO) {
        return CommonResult.toAjax(service.createOmAiAdoptLog(reqVO));
    }

    /** 修改AI候选采纳日志。 */
    @Operation(summary = "修改AI候选采纳日志")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:edit')")
    @Log(title = "AI候选采纳日志", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody OmAiAdoptLogSaveReqVO reqVO) {
        return CommonResult.toAjax(service.updateOmAiAdoptLog(reqVO));
    }

    /** 删除AI候选采纳日志。 */
    @Operation(summary = "删除AI候选采纳日志")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:remove')")
    @Log(title = "AI候选采纳日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(service.removeOmAiAdoptLog(Arrays.asList(ids)));
    }

}
