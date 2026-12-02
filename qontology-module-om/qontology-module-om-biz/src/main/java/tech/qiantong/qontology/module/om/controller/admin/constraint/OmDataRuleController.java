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

package tech.qiantong.qontology.module.om.controller.admin.constraint;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;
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
import tech.qiantong.qontology.module.om.controller.admin.constraint.vo.OmDataRulePageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.constraint.vo.OmDataRuleRespVO;
import tech.qiantong.qontology.module.om.controller.admin.constraint.vo.OmDataRuleSaveReqVO;
import tech.qiantong.qontology.module.om.convert.constraint.OmDataRuleConvert;
import tech.qiantong.qontology.module.om.dal.dataobject.constraint.OmDataRuleDO;
import tech.qiantong.qontology.module.om.service.constraint.IOmDataRuleService;

/**
 * 数据规则Controller
 *
 * @author qOntology
 * @date 2026-10-28
 */
@Tag(name = "数据规则")
@RestController
@RequestMapping("/om/dataRule")
@Validated
public class OmDataRuleController extends BaseController {

    @Resource
    private IOmDataRuleService omDataRuleService;

    /**
     * 查询数据规则列表
     *
     * @param omDataRule 分页查询和筛选条件
     * @return 包含记录列表和总数的分页结果
     */
    @Operation(summary = "查询数据规则列表")
    @PreAuthorize("@ss.hasPermi('om:constraint:datarule:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<OmDataRuleRespVO>> list(OmDataRulePageReqVO omDataRule) {
        PageResult<OmDataRuleDO> page = omDataRuleService.getOmDataRulePage(omDataRule);
        return CommonResult.success(BeanUtils.toBean(page, OmDataRuleRespVO.class));
    }

    /**
     * 导出数据规则列表
     *
     * @param response 用于写出 Excel 文件的 HTTP 响应
     * @param exportReqVO 导出筛选条件
     */
    @Operation(summary = "导出数据规则列表")
    @PreAuthorize("@ss.hasPermi('om:constraint:datarule:export')")
    @Log(title = "数据规则", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, OmDataRulePageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<OmDataRuleDO> list = (List<OmDataRuleDO>) omDataRuleService.getOmDataRulePage(exportReqVO).getRows();
        ExcelUtil<OmDataRuleRespVO> util = new ExcelUtil<>(OmDataRuleRespVO.class);
        util.exportExcel(response, OmDataRuleConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    /**
     * 导入数据规则列表
     *
     * @param file 待导入的 Excel 文件
     * @param updateSupport 是否允许更新已存在的数据
     * @return 包含导入处理结果说明的响应
     * @throws Exception Excel 文件读取或解析失败
     */
    @Operation(summary = "导入数据规则列表")
    @PreAuthorize("@ss.hasPermi('om:constraint:datarule:import')")
    @Log(title = "数据规则", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<OmDataRuleRespVO> util = new ExcelUtil<>(OmDataRuleRespVO.class);
        List<OmDataRuleRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = omDataRuleService.importOmDataRule(importExcelList, updateSupport, operName);
        return success(message);
    }

    /**
     * 获取数据规则详细信息
     *
     * @param id 记录 ID
     * @return 查询或转换后的记录信息
     */
    @Operation(summary = "获取数据规则详细信息")
    @PreAuthorize("@ss.hasPermi('om:constraint:datarule:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<OmDataRuleRespVO> getInfo(@PathVariable("id") Long id) {
        OmDataRuleDO omDataRuleDO = omDataRuleService.getOmDataRuleById(id);
        return CommonResult.success(BeanUtils.toBean(omDataRuleDO, OmDataRuleRespVO.class));
    }

    /**
     * 新增数据规则
     *
     * @param omDataRule 新增记录的信息
     * @return 新增记录的 ID
     */
    @Operation(summary = "新增数据规则")
    @PreAuthorize("@ss.hasPermi('om:constraint:datarule:add')")
    @Log(title = "数据规则", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody OmDataRuleSaveReqVO omDataRule) {
        return CommonResult.toAjax(omDataRuleService.createOmDataRule(omDataRule));
    }

    /**
     * 修改数据规则
     *
     * @param omDataRule 待修改记录的 ID 和信息
     * @return 包含实际受影响记录数的响应结果
     */
    @Operation(summary = "修改数据规则")
    @PreAuthorize("@ss.hasPermi('om:constraint:datarule:edit')")
    @Log(title = "数据规则", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody OmDataRuleSaveReqVO omDataRule) {
        return CommonResult.toAjax(omDataRuleService.updateOmDataRule(omDataRule));
    }

    /**
     * 删除数据规则
     *
     * @param ids 待删除的记录 ID 数组
     * @return 包含实际受影响记录数的响应结果
     */
    @Operation(summary = "删除数据规则")
    @PreAuthorize("@ss.hasPermi('om:constraint:datarule:remove')")
    @Log(title = "数据规则", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(omDataRuleService.removeOmDataRule(Arrays.asList(ids)));
    }
}
