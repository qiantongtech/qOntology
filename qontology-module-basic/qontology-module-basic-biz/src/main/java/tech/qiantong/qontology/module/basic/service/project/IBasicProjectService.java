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

package tech.qiantong.qontology.module.basic.service.project;

import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Collection;
import java.util.List;
import tech.qiantong.qontology.core.domain.entity.SysDictData;
import tech.qiantong.qontology.core.domain.model.LoginUser;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.basic.controller.admin.project.vo.BasicProjectPageReqVO;
import tech.qiantong.qontology.module.basic.controller.admin.project.vo.BasicProjectSaveReqVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.project.BasicProjectDO;

/**
 * 项目管理Service接口
 *
 * @author qOntology
 * @date 2026-10-12
 */
public interface IBasicProjectService extends IService<BasicProjectDO> {
    /**
     * 获得项目管理分页列表
     *
     * @param pageReqVO 分页请求
     * @return 项目管理分页列表
     */
    PageResult<BasicProjectDO> getBasicProjectPage(BasicProjectPageReqVO pageReqVO);

    /**
     * 创建项目管理
     *
     * @param createReqVO 项目管理信息
     * @return 项目管理编号
     */
    Long createBasicProject(BasicProjectSaveReqVO createReqVO, LoginUser currentUser);

    /**
     * 更新项目管理
     *
     * @param updateReqVO 项目管理信息
     */
    int updateBasicProject(BasicProjectSaveReqVO updateReqVO);

    /**
     * 删除项目管理
     *
     * @param idList 项目管理编号
     */
    int removeBasicProject(Collection<Long> idList);

    /**
     * 获得项目管理详情
     *
     * @param id 项目管理编号
     * @return 项目管理
     */
    BasicProjectDO getBasicProjectById(Long id);

    /**
     * 获得项目管理字典
     *
     * @return 项目管理字典
     */
    List<SysDictData> queryProjectDict();
    /**
     * 当前项目可导出的版本
     *
     * @param projectId 项目 ID，用于校验当前工作区内的项目及版本归属
     * @return 可导出的版本选项列表
     */
    List<SysDictData> getOwlExportVersions(Long projectId);

    /**
     * 导出指定项目版本的 OWL 本体文档
     *
     * @param projectId 项目 ID，用于校验当前工作区内的项目及版本归属
     * @param versionId 待导出或查询的项目版本 ID
     * @return UTF-8 编码的本体文档字节数组
     */
    byte[] exportOwl(Long projectId, Long versionId);

    /**
     * 导出指定项目版本的 Turtle 本体文档
     *
     * @param projectId 项目 ID，用于校验当前工作区内的项目及版本归属
     * @param versionId 待导出或查询的项目版本 ID
     * @return UTF-8 编码的本体文档字节数组
     */
    byte[] exportTurtle(Long projectId, Long versionId);
}
