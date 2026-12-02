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

package tech.qiantong.qontology.module.om.controller.admin.ai.aiAxiom;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qontology.common.annotation.Log;
import tech.qiantong.qontology.common.enums.BusinessType;
import tech.qiantong.qontology.core.domain.CommonResult;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiAxiom.vo.OmAiAxiomPageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiAxiom.vo.OmAiAxiomRespVO;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiAxiom.vo.OmAiAxiomSaveReqVO;
import tech.qiantong.qontology.module.om.enums.ai.OmAiCandidateTypeEnum;
import tech.qiantong.qontology.module.om.service.ai.OmAiCandidateDeleteGuard;
import tech.qiantong.qontology.module.om.service.ai.aiAxiom.IOmAiAxiomService;
import tech.qiantong.qontology.module.om.service.ai.aiModeling.IOmAiModelingService;

/** AI候选模型公理接口。 */
@Tag(name = "AI候选模型公理")
@RestController
@RequestMapping("/om/aiAxiom")
public class OmAiAxiomController {

    @Resource
    private IOmAiAxiomService service;
    @Resource
    private IOmAiModelingService modelingService;

    @Resource
    private OmAiCandidateDeleteGuard deleteGuard;

    /** 查询候选模型公理。 */
    @Operation(summary = "查询候选模型公理")
    @PreAuthorize("@ss.hasPermi('om:aiModeling:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<OmAiAxiomRespVO>> list(OmAiAxiomPageReqVO reqVO) {
        return CommonResult.success(BeanUtils.toBean(service.getPage(reqVO), OmAiAxiomRespVO.class));
    }

    /** 获取候选模型公理详情。 */
    @GetMapping("/{id}")
    public CommonResult<OmAiAxiomRespVO> get(@PathVariable Long id) {
        return CommonResult.success(BeanUtils.toBean(service.get(id), OmAiAxiomRespVO.class));
    }

    /** 新增候选模型公理。 */
    @PostMapping
    @Log(title = "AI候选模型公理", businessType = BusinessType.INSERT)
    public CommonResult<Long> add(@Valid @RequestBody OmAiAxiomSaveReqVO reqVO) {
        return CommonResult.success(service.create(reqVO));
    }

    /** 修改候选模型公理。 */
    @PutMapping
    @Log(title = "AI候选模型公理", businessType = BusinessType.UPDATE)
    public CommonResult<Integer> edit(@Valid @RequestBody OmAiAxiomSaveReqVO reqVO) {
        return CommonResult.toAjax(service.update(reqVO));
    }

    /** 删除候选模型公理。 */
    @DeleteMapping("/{ids}")
    @Log(title = "AI候选模型公理", businessType = BusinessType.DELETE)
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(service.remove(Arrays.asList(ids)));
    }

    /** 删除前校验AI候选模型公理是否可删除，返回逐条不可删原因。 */
    @Operation(summary = "校验AI候选模型公理是否可删除")
    @PostMapping("/checkDeletable")
    public CommonResult<Map<Long, String>> checkDeletable(@RequestBody List<Long> ids) {
        return CommonResult.success(deleteGuard.checkDeletable(OmAiCandidateTypeEnum.AXIOM.getCode(), ids));
    }

    /** 查询候选模型公理的证据。 */
    @GetMapping("/{id}/evidence")
    public CommonResult<List<Map<String, Object>>> evidence(@PathVariable Long id) {
        return CommonResult.success(modelingService.evidence(OmAiCandidateTypeEnum.AXIOM.getCode(), id));
    }

    /** 采纳候选模型公理。 */
    @PostMapping("/{id}/adopt")
    public CommonResult<Integer> adopt(@PathVariable Long id) {
        return CommonResult.success(modelingService.adopt(OmAiCandidateTypeEnum.AXIOM.getCode(), id));
    }
}
