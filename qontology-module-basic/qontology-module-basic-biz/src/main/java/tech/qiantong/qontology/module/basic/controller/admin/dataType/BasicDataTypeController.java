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

package tech.qiantong.qontology.module.basic.controller.admin.dataType;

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
import tech.qiantong.qontology.module.basic.controller.admin.dataType.vo.BasicDataTypePageReqVO;
import tech.qiantong.qontology.module.basic.controller.admin.dataType.vo.BasicDataTypeRespVO;
import tech.qiantong.qontology.module.basic.controller.admin.dataType.vo.BasicDataTypeSaveReqVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.dataType.BasicDataTypeDO;
import tech.qiantong.qontology.module.basic.service.dataType.IBasicDataTypeService;

import java.util.Arrays;

/**
 * 数据类型Controller
 *
 * @author qOntology
 * @date 2026-10-16
 */
@Tag(name = "数据类型")
@RestController
@RequestMapping("/basic/dataType")
@Validated
public class BasicDataTypeController extends BaseController {
    @Resource
    private IBasicDataTypeService basicDataTypeService;

    @Operation(summary = "查询数据类型列表")
    @PreAuthorize("@ss.hasPermi('basic:dataType:datatype:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<BasicDataTypeRespVO>> list(@Valid BasicDataTypePageReqVO basicDataType) {
        PageResult<BasicDataTypeDO> page = basicDataTypeService.getBasicDataTypePage(basicDataType);
        return CommonResult.success(BeanUtils.toBean(page, BasicDataTypeRespVO.class));
    }


    @Operation(summary = "获取数据类型详细信息")
    @PreAuthorize("@ss.hasPermi('basic:dataType:datatype:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<BasicDataTypeRespVO> getInfo(@PathVariable("id") Long id) {
        BasicDataTypeDO basicDataTypeDO = basicDataTypeService.getBasicDataTypeById(id);
        return CommonResult.success(BeanUtils.toBean(basicDataTypeDO, BasicDataTypeRespVO.class));
    }

    @Operation(summary = "新增数据类型")
    @PreAuthorize("@ss.hasPermi('basic:dataType:datatype:add')")
    @Log(title = "数据类型", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody BasicDataTypeSaveReqVO basicDataType) {
        return CommonResult.toAjax(basicDataTypeService.createBasicDataType(basicDataType));
    }

    @Operation(summary = "修改数据类型")
    @PreAuthorize("@ss.hasPermi('basic:dataType:datatype:edit')")
    @Log(title = "数据类型", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody BasicDataTypeSaveReqVO basicDataType) {
        return CommonResult.toAjax(basicDataTypeService.updateBasicDataType(basicDataType));
    }

    @Operation(summary = "修改业务数据类型状态")
    @PreAuthorize("@ss.hasPermi('basic:dataType:datatype:edit')")
    @Log(title = "业务数据类型状态", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/status")
    public CommonResult<Integer> updateStatus(
            @PathVariable Long id,
            @RequestParam @jakarta.validation.constraints.Min(0) @jakarta.validation.constraints.Max(1) int status) {
        boolean updated = basicDataTypeService.lambdaUpdate()
                .eq(BasicDataTypeDO::getId, id)
                .set(BasicDataTypeDO::getStatus, status)
                .update();
        return CommonResult.toAjax(updated ? 1 : 0);
    }

    @Operation(summary = "删除数据类型")
    @PreAuthorize("@ss.hasPermi('basic:dataType:datatype:remove')")
    @Log(title = "数据类型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(basicDataTypeService.removeBasicDataType(Arrays.asList(ids)));
    }

}
