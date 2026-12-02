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
import tech.qiantong.qontology.module.om.controller.admin.omtarget.vo.OmTargetPageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.omtarget.vo.OmTargetRespVO;
import tech.qiantong.qontology.module.om.controller.admin.omtarget.vo.OmTargetSaveReqVO;
import tech.qiantong.qontology.module.om.service.omtarget.IOmTargetService;

import java.util.Arrays;

/**
 * 建模目标Controller
 *
 * @author qOntology
 * @date 2026-10-13
 */
@Tag(name = "建模目标")
@RestController
@RequestMapping("/om/target")
@Validated
public class OmTargetController extends BaseController {
    @Resource
    private IOmTargetService omTargetService;

    @Operation(summary = "查询建模目标列表")
    @PreAuthorize("@ss.hasPermi('om:target:target:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<OmTargetRespVO>> list(OmTargetPageReqVO omTarget) {
        PageResult<OmTargetRespVO> page = omTargetService.getOmTargetPage(omTarget);
        return CommonResult.success(page);
    }

    @Operation(summary = "获取建模目标详细信息")
    @PreAuthorize("@ss.hasPermi('om:target:target:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<OmTargetRespVO> getInfo(@PathVariable("id") Long id) {
        OmTargetRespVO omTargetDO = omTargetService.getOmTargetById(id);
        return CommonResult.success(BeanUtils.toBean(omTargetDO, OmTargetRespVO.class));
    }

    @Operation(summary = "新增建模目标")
    @PreAuthorize("@ss.hasPermi('om:target:target:add')")
    @Log(title = "建模目标", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody OmTargetSaveReqVO omTarget) {
        return CommonResult.toAjax(omTargetService.createOmTarget(omTarget));
    }

    @Operation(summary = "修改建模目标")
    @PreAuthorize("@ss.hasPermi('om:target:target:edit')")
    @Log(title = "建模目标", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody OmTargetSaveReqVO omTarget) {
        return CommonResult.toAjax(omTargetService.updateOmTarget(omTarget));
    }

    @Operation(summary = "删除建模目标")
    @PreAuthorize("@ss.hasPermi('om:target:target:remove')")
    @Log(title = "建模目标", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(omTargetService.removeOmTarget(Arrays.asList(ids)));
    }

}
