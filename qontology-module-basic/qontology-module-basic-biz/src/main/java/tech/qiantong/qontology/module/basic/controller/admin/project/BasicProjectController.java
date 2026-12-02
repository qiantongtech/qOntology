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

package tech.qiantong.qontology.module.basic.controller.admin.project;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qontology.common.annotation.Log;
import tech.qiantong.qontology.common.enums.BusinessType;
import tech.qiantong.qontology.core.controller.BaseController;
import tech.qiantong.qontology.core.domain.CommonResult;
import tech.qiantong.qontology.core.domain.entity.SysDictData;
import tech.qiantong.qontology.core.domain.model.LoginUser;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.basic.controller.admin.project.vo.BasicProjectOwlExportReqVO;
import tech.qiantong.qontology.module.basic.controller.admin.project.vo.BasicProjectPageReqVO;
import tech.qiantong.qontology.module.basic.controller.admin.project.vo.BasicProjectRespVO;
import tech.qiantong.qontology.module.basic.controller.admin.project.vo.BasicProjectSaveReqVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.project.BasicProjectDO;
import tech.qiantong.qontology.module.basic.service.project.IBasicProjectService;

/**
 * 项目管理Controller
 *
 * @author qOntology
 * @date 2026-10-12
 */
@Tag(name = "项目管理")
@RestController
@RequestMapping("/basic/project")
@Validated
public class BasicProjectController extends BaseController {

    @Resource
    private IBasicProjectService basicProjectService;

    @Operation(summary = "查询项目管理列表")
    @PreAuthorize("@ss.hasPermi('basic:project:project:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<BasicProjectRespVO>> list(BasicProjectPageReqVO basicProject) {
        PageResult<BasicProjectDO> page = basicProjectService.getBasicProjectPage(basicProject);
        return CommonResult.success(BeanUtils.toBean(page, BasicProjectRespVO.class));
    }

    @Operation(summary = "获取项目管理详细信息")
    @PreAuthorize("@ss.hasPermi('basic:project:project:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<BasicProjectRespVO> getInfo(@PathVariable("id") Long id) {
        BasicProjectDO basicProjectDO = basicProjectService.getBasicProjectById(id);
        BasicProjectRespVO basicProjectRespVO = BeanUtils.toBean(basicProjectDO, BasicProjectRespVO.class);
        return CommonResult.success(basicProjectRespVO);
    }

    @Operation(summary = "新增项目管理")
    @PreAuthorize("@ss.hasPermi('basic:project:project:add')")
    @Log(title = "项目管理", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody BasicProjectSaveReqVO basicProject) {
        LoginUser currentUser = super.getLoginUser();
        return CommonResult.toAjax(basicProjectService.createBasicProject(basicProject,currentUser));
    }

    @Operation(summary = "修改项目管理")
    @PreAuthorize("@ss.hasPermi('basic:project:project:edit')")
    @Log(title = "项目管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody BasicProjectSaveReqVO basicProject) {
        return CommonResult.toAjax(basicProjectService.updateBasicProject(basicProject));
    }

    @Operation(summary = "删除项目管理")
    @PreAuthorize("@ss.hasPermi('basic:project:project:remove')")
    @Log(title = "项目管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(basicProjectService.removeBasicProject(Arrays.asList(ids)));
    }

    @Operation(summary = "获取所有项目字典")
    @GetMapping(value = "projectDict")
    public CommonResult<List<SysDictData>> getProjectDict() {
        return CommonResult.success(basicProjectService.queryProjectDict());
    }

    /**
     * 查询项目下可导出的版本选项
     *
     * @param id 记录 ID
     * @return 可导出的版本选项列表
     */
    @Operation(summary = "查询项目可导出的本体版本")
    @GetMapping("/{id}/export/versions")
    public CommonResult<List<SysDictData>> exportVersions(@PathVariable Long id) {
        return CommonResult.success(basicProjectService.getOwlExportVersions(id));
    }

    /**
     * 导出指定项目版本的 OWL 本体文档
     *
     * @param id 记录 ID
     * @param request 项目导出请求，包含版本 ID 和导出格式
     * @return 包含本体文件内容及下载响应头的 HTTP 响应
     */
    @Operation(summary = "导出指定项目版本的本体，支持Turtle和RDF/XML")
    @Log(title = "项目本体导出", businessType = BusinessType.EXPORT)
    @PostMapping({ "/{id}/export", "/{id}/export/owl" })
    public ResponseEntity<byte[]> exportOwl(
        @PathVariable Long id,
        @Valid @RequestBody BasicProjectOwlExportReqVO request
    ) {
        boolean turtle = "TURTLE".equals(request.getFormat());
        byte[] content = turtle
            ? basicProjectService.exportTurtle(id, request.getVersionId())
            : basicProjectService.exportOwl(id, request.getVersionId());
        String fileName =
            request.getFileName().trim().replaceFirst("(?i)\\.(owl|ttl)$", "") + (turtle ? ".ttl" : ".owl");
        return ResponseEntity.ok()
            .contentType(
                MediaType.parseMediaType(turtle ? "text/turtle;charset=UTF-8" : "application/rdf+xml;charset=UTF-8")
            )
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename(fileName, StandardCharsets.UTF_8).build().toString()
            )
            .body(content);
    }
}
