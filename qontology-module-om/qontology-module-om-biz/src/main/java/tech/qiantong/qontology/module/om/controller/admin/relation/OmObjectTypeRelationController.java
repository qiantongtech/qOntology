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

package tech.qiantong.qontology.module.om.controller.admin.relation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qontology.common.annotation.Log;
import tech.qiantong.qontology.common.enums.BusinessType;
import tech.qiantong.qontology.core.controller.BaseController;
import tech.qiantong.qontology.core.domain.CommonResult;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.om.controller.admin.object.vo.OmObjectTypeTargetRespVO;
import tech.qiantong.qontology.module.om.controller.admin.omtarget.vo.OmTargetPageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.relation.vo.OmObjectTypeRelationPageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.relation.vo.OmObjectTypeRelationRespVO;
import tech.qiantong.qontology.module.om.controller.admin.relation.vo.OmObjectTypeRelationSaveReqVO;
import tech.qiantong.qontology.module.om.controller.admin.relation.vo.OmRelationTypeOptionRespVO;
import tech.qiantong.qontology.module.om.dal.dataobject.relation.OmObjectTypeRelationDO;
import tech.qiantong.qontology.module.om.service.omtarget.IOmObjectTypeTargetService;
import tech.qiantong.qontology.module.om.service.omtarget.IOmRelationTargetService;
import tech.qiantong.qontology.module.om.service.relation.IOmObjectTypeRelationService;

/**
 * 对象类型关系 Controller
 *
 * @author qOntology
 * @date 2026-10-13
 */
@Tag(name = "对象类型关系")
@RestController
@RequestMapping("/om/objectTypeRelation")
@Validated
public class OmObjectTypeRelationController extends BaseController {

    @Resource
    private IOmObjectTypeRelationService relationService;

    @Resource
    private IOmRelationTargetService relationTargetService;

    @Resource
    private IOmObjectTypeTargetService objectTypeTargetService;

    /**
     * 查询当前版本可关联的建模目标
     *
     * @param request 业务请求参数
     * @return 分页查询结果
     */
    @Operation(summary = "查询关系可关联的建模目标")
    @PreAuthorize("@ss.hasPermi('om:object:relation:add') or @ss.hasPermi('om:object:relation:edit')")
    @GetMapping("/targetOptions")
    public CommonResult<PageResult<OmObjectTypeTargetRespVO>> targetOptions(@Valid OmTargetPageReqVO request) {
        return CommonResult.success(objectTypeTargetService.getTargetOptions(request));
    }

    /**
     * 查询当前模型元素已关联的建模目标
     *
     * @param id 记录 ID
     * @return 业务处理结果
     */
    @Operation(summary = "查询关系已关联的建模目标")
    @PreAuthorize("@ss.hasPermi('om:object:relation:query') or @ss.hasPermi('om:object:relation:edit')")
    @GetMapping("/{id}/targets")
    public CommonResult<List<OmObjectTypeTargetRespVO>> targets(@PathVariable Long id) {
        return CommonResult.success(relationTargetService.getTargets(id, getWorkSpaceId()));
    }

    /**
     * 分页查询当前模型元素已关联的建模目标
     *
     * @param id 记录 ID
     * @param request 业务请求参数
     * @return 分页查询结果
     */
    @Operation(summary = "分页查询关系已关联的建模目标")
    @PreAuthorize("@ss.hasPermi('om:object:relation:query') or @ss.hasPermi('om:object:relation:edit')")
    @GetMapping("/{id}/targets/page")
    public CommonResult<PageResult<OmObjectTypeTargetRespVO>> targetsPage(
        @PathVariable Long id,
        @Valid OmTargetPageReqVO request
    ) {
        return CommonResult.success(relationTargetService.getTargetsPage(id, getWorkSpaceId(), request));
    }

    /**
     * 查询指定建模目标关联的对象关系
     *
     * @param targetId 建模目标 ID
     * @return 业务处理结果
     */
    @Operation(summary = "查询建模目标关联的对象类型关系")
    @PreAuthorize("@ss.hasPermi('om:target:target:query')")
    @GetMapping("/byTarget/{targetId}")
    public CommonResult<List<OmObjectTypeRelationRespVO>> byTarget(@PathVariable Long targetId) {
        return CommonResult.success(
            BeanUtils.toBean(
                relationTargetService.getRelations(targetId, getWorkSpaceId()),
                OmObjectTypeRelationRespVO.class
            )
        );
    }

    /**
     * 查询对象关系列表
     *
     * @param request 业务请求参数
     * @return 分页查询结果
     */
    @Operation(summary = "查询对象类型关系列表")
    @PreAuthorize("@ss.hasPermi('om:object:relation:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<OmObjectTypeRelationRespVO>> list(@Valid OmObjectTypeRelationPageReqVO request) {
        request.setWorkspaceId(getWorkSpaceId());
        PageResult<OmObjectTypeRelationDO> page = relationService.getOmObjectTypeRelationPage(request);
        return CommonResult.success(BeanUtils.toBean(page, OmObjectTypeRelationRespVO.class));
    }

    /**
     * 查询当前版本可用的关系起点、终点对象类型
     *
     * @param versionId 项目版本 ID
     * @return 业务处理结果
     */
    @Operation(summary = "查询关系的起点、终点类型候选列表")
    @PreAuthorize("@ss.hasPermi('om:object:relation:list')")
    @GetMapping("/typeOptions")
    public CommonResult<List<OmRelationTypeOptionRespVO>> typeOptions(@RequestParam(required = false) Long versionId) {
        return CommonResult.success(
            BeanUtils.toBean(
                relationService.getObjectTypeOptions(getWorkSpaceId(), versionId),
                OmRelationTypeOptionRespVO.class
            )
        );
    }

    /**
     * 查询对象关系详情
     *
     * @param id 记录 ID
     * @return 业务处理结果
     */
    @Operation(summary = "查询对象类型关系详情")
    @PreAuthorize("@ss.hasPermi('om:object:relation:query')")
    @GetMapping("/{id}")
    public CommonResult<OmObjectTypeRelationRespVO> getInfo(@PathVariable Long id) {
        OmObjectTypeRelationDO relation = relationService.getOmObjectTypeRelationById(id, getWorkSpaceId());
        return CommonResult.success(BeanUtils.toBean(relation, OmObjectTypeRelationRespVO.class));
    }

    /**
     * 新增对象关系
     *
     * @param request 业务请求参数
     * @return 业务处理结果
     */
    @Operation(summary = "新增对象类型关系")
    @PreAuthorize("@ss.hasPermi('om:object:relation:add')")
    @Log(title = "对象类型关系", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody OmObjectTypeRelationSaveReqVO request) {
        request.setWorkspaceId(getWorkSpaceId());
        return CommonResult.success(relationService.createOmObjectTypeRelation(request));
    }

    /**
     * 修改对象关系
     *
     * @param request 业务请求参数
     * @return 业务处理结果
     */
    @Operation(summary = "修改对象类型关系")
    @PreAuthorize("@ss.hasPermi('om:object:relation:edit')")
    @Log(title = "对象类型关系", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody OmObjectTypeRelationSaveReqVO request) {
        request.setWorkspaceId(getWorkSpaceId());
        return CommonResult.toAjax(relationService.updateOmObjectTypeRelation(request));
    }

    /**
     * 删除对象关系
     *
     * @param ids 记录 ID 数组
     * @return 业务处理结果
     */
    @Operation(summary = "删除对象类型关系")
    @PreAuthorize("@ss.hasPermi('om:object:relation:remove')")
    @Log(title = "对象类型关系", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(relationService.removeOmObjectTypeRelation(Arrays.asList(ids), getWorkSpaceId()));
    }

    /**
     * 批量校验对象类型关系是否可删除，返回编号到不可删除原因的映射（仅包含不可删除项）。
     *
     * @param ids 待校验的关系编号集合
     * @return 编号到不可删除原因的映射
     */
    @Operation(summary = "校验对象类型关系是否可删除")
    @PreAuthorize("@ss.hasPermi('om:object:relation:remove')")
    @PostMapping("/checkDeletable")
    public CommonResult<Map<Long, String>> checkDeletable(@RequestBody List<Long> ids) {
        return CommonResult.success(relationService.checkDeletable(ids, getWorkSpaceId()));
    }
}
