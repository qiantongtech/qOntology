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

package tech.qiantong.qontology.module.om.controller.admin.dataType;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qontology.common.annotation.Log;
import tech.qiantong.qontology.common.enums.BusinessType;
import tech.qiantong.qontology.core.controller.BaseController;
import tech.qiantong.qontology.core.domain.CommonResult;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.om.controller.admin.dataType.vo.OmDataTypeEnumOptionRespVO;
import tech.qiantong.qontology.module.om.controller.admin.dataType.vo.OmDataTypePageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.dataType.vo.OmDataTypeRespVO;
import tech.qiantong.qontology.module.om.controller.admin.dataType.vo.OmDataTypeSaveReqVO;
import tech.qiantong.qontology.module.om.controller.admin.dataType.vo.OmDataTypeStatusReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.dataType.OmDataTypeDO;
import tech.qiantong.qontology.module.om.service.dataType.IOmDataTypeService;

/**
 * 数据类型Controller
 *
 * @author qOntology
 * @date 2026-10-16
 */
@Tag(name = "数据类型")
@RestController
@RequestMapping("/om/dataType")
@Validated
public class OmDataTypeController extends BaseController {

    @Resource
    private IOmDataTypeService omDataTypeService;

    /**
     * 查询业务数据类型列表
     *
     * @param omDataType 分页查询条件
     * @return 分页查询结果
     */
    @Operation(summary = "查询数据类型列表")
    @PreAuthorize("@ss.hasPermi('om:dataType:datatype:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<OmDataTypeRespVO>> list(@Valid OmDataTypePageReqVO omDataType) {
        PageResult<OmDataTypeDO> page = omDataTypeService.getOmDataTypePage(omDataType);
        return CommonResult.success(BeanUtils.toBean(page, OmDataTypeRespVO.class));
    }

    /**
     * 按指定来源查询当前版本或全局可用的枚举类型
     *
     * @param versionId 项目版本 ID
     * @param enumSource 枚举来源，PROJECT 当前项目版本，GLOBAL 全局
     * @return 业务处理结果
     */
    @Operation(summary = "查询当前项目和全局枚举选项")
    @PreAuthorize("@ss.hasPermi('om:dataType:datatype:list')")
    @GetMapping("/enumOptions")
    public CommonResult<List<OmDataTypeEnumOptionRespVO>> enumOptions(
        @RequestParam("versionId") Long versionId,
        @RequestParam(value = "enumSource", defaultValue = "PROJECT") String enumSource
    ) {
        return CommonResult.success(omDataTypeService.getEnumOptions(versionId, enumSource));
    }

    /**
     * 查询业务数据类型详情
     *
     * @param id 记录 ID
     * @param versionId 项目版本 ID
     * @return 业务处理结果
     */
    @Operation(summary = "获取数据类型详细信息")
    @PreAuthorize("@ss.hasPermi('om:dataType:datatype:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<OmDataTypeRespVO> getInfo(
        @PathVariable("id") Long id,
        @RequestParam("versionId") Long versionId
    ) {
        OmDataTypeDO omDataTypeDO = omDataTypeService.getOmDataTypeById(id, versionId);
        return CommonResult.success(BeanUtils.toBean(omDataTypeDO, OmDataTypeRespVO.class));
    }

    /**
     * 新增业务数据类型
     *
     * @param omDataType 新增或修改的业务信息
     * @return 业务处理结果
     */
    @Operation(summary = "新增数据类型")
    @PreAuthorize("@ss.hasPermi('om:dataType:datatype:add')")
    @Log(title = "数据类型", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody OmDataTypeSaveReqVO omDataType) {
        return CommonResult.toAjax(omDataTypeService.createOmDataType(omDataType));
    }

    /**
     * 修改业务数据类型
     *
     * @param omDataType 新增或修改的业务信息
     * @return 业务处理结果
     */
    @Operation(summary = "修改数据类型")
    @PreAuthorize("@ss.hasPermi('om:dataType:datatype:edit')")
    @Log(title = "数据类型", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody OmDataTypeSaveReqVO omDataType) {
        return CommonResult.toAjax(omDataTypeService.updateOmDataType(omDataType));
    }

    @Operation(summary = "修改业务数据类型状态")
    @PreAuthorize("@ss.hasPermi('om:dataType:datatype:edit')")
    @Log(title = "业务数据类型状态", businessType = BusinessType.UPDATE)
    @PutMapping("/status")
    public CommonResult<Integer> updateStatus(
        @Valid @RequestBody OmDataTypeStatusReqVO request
    ) {
        return CommonResult.toAjax(omDataTypeService.updateOmDataTypeStatus(
            request.getId(), request.getVersionId(), request.getStatus()));
    }

    /**
     * 删除业务数据类型
     *
     * @param ids 记录 ID 数组
     * @param versionId 项目版本 ID
     * @return 业务处理结果
     */
    @Operation(summary = "删除数据类型")
    @PreAuthorize("@ss.hasPermi('om:dataType:datatype:remove')")
    @Log(title = "数据类型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable("ids") Long[] ids, @RequestParam("versionId") Long versionId) {
        return CommonResult.toAjax(omDataTypeService.removeOmDataType(Arrays.asList(ids), versionId));
    }

    /**
     * 批量校验业务数据类型是否可删除，返回编号到不可删除原因的映射（仅包含不可删除项）。
     *
     * @param ids 待校验的业务数据类型编号集合
     * @param versionId 项目版本 ID
     * @return 编号到不可删除原因的映射
     */
    @Operation(summary = "校验业务数据类型是否可删除")
    @PreAuthorize("@ss.hasPermi('om:dataType:datatype:remove')")
    @PostMapping("/checkDeletable")
    public CommonResult<Map<Long, String>> checkDeletable(@RequestBody List<Long> ids, @RequestParam("versionId") Long versionId) {
        return CommonResult.success(omDataTypeService.checkDeletable(ids, versionId));
    }
}
