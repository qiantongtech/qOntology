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

package tech.qiantong.qontology.module.om.controller.admin.omtarget;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qontology.common.annotation.Log;
import tech.qiantong.qontology.common.enums.BusinessType;
import tech.qiantong.qontology.core.controller.BaseController;
import tech.qiantong.qontology.core.domain.CommonResult;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.om.controller.admin.omtarget.vo.OmTargetTaskPageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.omtarget.vo.OmTargetTaskRespVO;
import tech.qiantong.qontology.module.om.controller.admin.omtarget.vo.OmTargetTaskSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.omtarget.OmTargetTaskDO;
import tech.qiantong.qontology.module.om.service.omtarget.IOmTargetTaskService;

import java.util.Arrays;

/**
 * 建模目标验证任务Controller
 *
 * @author qOntology
 * @date 2026-10-13
 */
@Tag(name = "建模目标验证任务")
@RestController
@RequestMapping("/om/targetTask")
@Validated
public class OmTargetTaskController extends BaseController {
    @Resource
    private IOmTargetTaskService omTargetTaskService;

    @Operation(summary = "查询建模目标验证任务列表")
    @PreAuthorize("@ss.hasPermi('om:omtarget:targettask:query')")
    @GetMapping("/list")
    public CommonResult<PageResult<OmTargetTaskRespVO>> list(OmTargetTaskPageReqVO omTargetTask) {
        PageResult<OmTargetTaskDO> page = omTargetTaskService.getOmTargetTaskPage(omTargetTask);
        return CommonResult.success(BeanUtils.toBean(page, OmTargetTaskRespVO.class));
    }

    @Operation(summary = "获取建模目标验证任务详细信息")
    @PreAuthorize("@ss.hasPermi('om:omtarget:targettask:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<OmTargetTaskRespVO> getInfo(@PathVariable("id") Long id) {
        OmTargetTaskDO omTargetTaskDO = omTargetTaskService.getOmTargetTaskById(id);
        return CommonResult.success(BeanUtils.toBean(omTargetTaskDO, OmTargetTaskRespVO.class));
    }

    @Operation(summary = "新增建模目标验证任务")
    @PreAuthorize("@ss.hasPermi('om:omtarget:targettask:add')")
    @Log(title = "建模目标验证任务", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody OmTargetTaskSaveReqVO omTargetTask) {
        return CommonResult.toAjax(omTargetTaskService.createOmTargetTask(omTargetTask));
    }

}
