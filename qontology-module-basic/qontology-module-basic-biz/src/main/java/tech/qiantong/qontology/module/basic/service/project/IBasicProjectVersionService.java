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
import tech.qiantong.qontology.core.domain.entity.SysDictData;
import tech.qiantong.qontology.core.domain.model.LoginUser;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.basic.controller.admin.project.vo.BasicProjectVersionPageReqVO;
import tech.qiantong.qontology.module.basic.controller.admin.project.vo.BasicProjectVersionSaveReqVO;
import tech.qiantong.qontology.module.basic.controller.admin.project.vo.VersionDiffStatsVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.project.BasicProjectVersionDO;

import java.util.Collection;
import java.util.List;

/**
 * 项目版本Service接口
 *
 * @author qOntology
 * @date 2026-10-12
 */
public interface IBasicProjectVersionService extends IService<BasicProjectVersionDO> {

    /**
     * 获得项目版本分页列表
     *
     * @param pageReqVO 分页请求
     * @return 项目版本分页列表
     */
    PageResult<BasicProjectVersionDO> getBasicProjectVersionPage(BasicProjectVersionPageReqVO pageReqVO);

    /**
     * 创建项目版本
     *
     * @param createReqVO 项目版本信息
     * @return 项目版本编号
     */
    Long createBasicProjectVersion(BasicProjectVersionSaveReqVO createReqVO, LoginUser currentUser);

    /**
     * 更新项目版本
     *
     * @param updateReqVO 项目版本信息
     */
    int updateBasicProjectVersion(BasicProjectVersionSaveReqVO updateReqVO);

    /**
     * 修改项目版本启用状态
     *
     * @param id     项目版本编号
     * @param status 状态：0 禁用，1 启用
     * @return 影响行数
     */
    int updateBasicProjectVersionStatus(Long id, Integer status);

    /**
     * 删除项目版本
     *
     * @param idList 项目版本编号
     */
    int removeBasicProjectVersion(Collection<Long> idList);

    /**
     * 获得项目版本详情
     *
     * @param id 项目版本编号
     * @return 项目版本
     */
    BasicProjectVersionDO getBasicProjectVersionById(Long id);

    /**
     * 获得项目版本列表
     *
     * @param projectId 项目编号
     * @return 项目版本列表
     */
    List<SysDictData> queryProjectVersionDict(Long projectId);

    /**
     * 获得项目版本差异统计
     *
     * @param versionId 项目版本编号
     * @return 项目版本差异统计
     */
    VersionDiffStatsVO queryVersionDiffStats(Long versionId);
}
