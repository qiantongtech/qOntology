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

package tech.qiantong.qontology.module.om.controller.admin.enumeration;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qontology.common.annotation.Log;
import tech.qiantong.qontology.common.enums.BusinessType;
import tech.qiantong.qontology.core.controller.BaseController;
import tech.qiantong.qontology.core.domain.AjaxResult;
import tech.qiantong.qontology.core.domain.CommonResult;
import tech.qiantong.qontology.core.page.PageParam;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.core.utils.poi.ExcelUtil;
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumTypePageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumTypeRespVO;
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumTypeSaveReqVO;
import tech.qiantong.qontology.module.om.convert.enumeration.OmEnumTypeConvert;
import tech.qiantong.qontology.module.om.dal.dataobject.enumeration.OmEnumTypeDO;
import tech.qiantong.qontology.module.om.service.enumeration.IOmEnumTypeService;

/**
 * 枚举类型Controller
 *
 * @author qOntology
 * @date 2026-10-10
 */
@Tag(name = "枚举类型")
@RestController
@RequestMapping("/om/enumType")
@Validated
public class OmEnumTypeController extends BaseController {

    @Resource
    private IOmEnumTypeService omEnumTypeService;

    /**
     * 查询枚举类型列表
     *
     * @param omEnumType 分页查询条件
     * @return 分页查询结果
     */
    @Operation(summary = "查询枚举类型列表")
    @PreAuthorize("@ss.hasPermi('om:enumeration:type:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<OmEnumTypeRespVO>> list(OmEnumTypePageReqVO omEnumType) {
        PageResult<OmEnumTypeDO> page = omEnumTypeService.getOmEnumTypePage(omEnumType);
        return CommonResult.success(BeanUtils.toBean(page, OmEnumTypeRespVO.class));
    }

    /**
     * 导出枚举类型数据
     *
     * @param response 文件下载响应
     * @param exportReqVO 导出筛选条件
     */
    @Operation(summary = "导出枚举类型列表")
    @PreAuthorize("@ss.hasPermi('om:enumeration:type:export')")
    @Log(title = "枚举类型", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, OmEnumTypePageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<OmEnumTypeDO> list = (List<OmEnumTypeDO>) omEnumTypeService.getOmEnumTypePage(exportReqVO).getRows();
        ExcelUtil<OmEnumTypeRespVO> util = new ExcelUtil<>(OmEnumTypeRespVO.class);
        util.exportExcel(response, OmEnumTypeConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    /**
     * 导入枚举类型数据
     *
     * @param file 导入文件
     * @param updateSupport 是否覆盖更新已有记录
     * @return 业务处理结果
     */
    @Operation(summary = "导入枚举类型列表")
    @PreAuthorize("@ss.hasPermi('om:enumeration:type:import')")
    @Log(title = "枚举类型", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<OmEnumTypeRespVO> util = new ExcelUtil<>(OmEnumTypeRespVO.class);
        List<OmEnumTypeRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = omEnumTypeService.importOmEnumType(importExcelList, updateSupport, operName);
        return success(message);
    }

    /**
     * 查询枚举类型详情
     *
     * @param enumId 枚举类型记录 ID
     * @return 业务处理结果
     */
    @Operation(summary = "获取枚举类型详细信息")
    @PreAuthorize("@ss.hasPermi('om:enumeration:type:query')")
    @GetMapping(value = "/{enumId}")
    public CommonResult<OmEnumTypeRespVO> getInfo(@PathVariable("enumId") Long enumId) {
        OmEnumTypeDO omEnumTypeDO = omEnumTypeService.getOmEnumTypeById(enumId);
        return CommonResult.success(BeanUtils.toBean(omEnumTypeDO, OmEnumTypeRespVO.class));
    }

    /**
     * 新增枚举类型
     *
     * @param omEnumType 新增或修改的业务信息
     * @return 业务处理结果
     */
    @Operation(summary = "新增枚举类型")
    @PreAuthorize("@ss.hasPermi('om:enumeration:type:add')")
    @Log(title = "枚举类型", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody OmEnumTypeSaveReqVO omEnumType) {
        omEnumType.setWorkspaceId(getWorkSpaceId());
        return CommonResult.toAjax(omEnumTypeService.createOmEnumType(omEnumType));
    }

    /**
     * 修改枚举类型
     *
     * @param omEnumType 新增或修改的业务信息
     * @return 业务处理结果
     */
    @Operation(summary = "修改枚举类型")
    @PreAuthorize("@ss.hasPermi('om:enumeration:type:edit')")
    @Log(title = "枚举类型", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody OmEnumTypeSaveReqVO omEnumType) {
        return CommonResult.toAjax(omEnumTypeService.updateOmEnumType(omEnumType));
    }

    /**
     * 删除枚举类型
     *
     * @param ids 记录 ID 数组
     * @return 业务处理结果
     */
    @Operation(summary = "删除枚举类型")
    @PreAuthorize("@ss.hasPermi('om:enumeration:type:remove')")
    @Log(title = "枚举类型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{enumIds}")
    public CommonResult<Integer> remove(@PathVariable("enumIds") Long[] ids) {
        return CommonResult.toAjax(omEnumTypeService.removeOmEnumType(Arrays.asList(ids)));
    }

    /**
     * 批量校验枚举类型是否可删除，返回编号到不可删除原因的映射（仅包含不可删除项）。
     *
     * @param ids 待校验的枚举类型编号集合
     * @return 编号到不可删除原因的映射
     */
    @Operation(summary = "校验枚举类型是否可删除")
    @PreAuthorize("@ss.hasPermi('om:enumeration:type:remove')")
    @PostMapping("/checkDeletable")
    public CommonResult<Map<Long, String>> checkDeletable(@RequestBody List<Long> ids) {
        return CommonResult.success(omEnumTypeService.checkDeletable(ids));
    }
}
