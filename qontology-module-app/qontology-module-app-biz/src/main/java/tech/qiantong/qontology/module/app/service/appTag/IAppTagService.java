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

package tech.qiantong.qontology.module.app.service.appTag;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.app.controller.admin.appTag.vo.AppTagPageReqVO;
import tech.qiantong.qontology.module.app.controller.admin.appTag.vo.AppTagRespVO;
import tech.qiantong.qontology.module.app.controller.admin.appTag.vo.AppTagSaveReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appTag.AppTagDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 知识标签Service接口
 *
 * @author qknow
 * @date 2025-11-13
 */
public interface IAppTagService extends IService<AppTagDO> {

    /**
     * 获得知识标签分页列表
     *
     * @param pageReqVO 分页请求
     * @return 知识标签分页列表
     */
    PageResult<AppTagDO> getAppTagPage(AppTagPageReqVO pageReqVO);

    /**
     * 创建知识标签
     *
     * @param createReqVO 知识标签信息
     * @return 知识标签编号
     */
    Long createAppTag(AppTagSaveReqVO createReqVO);

    /**
     * 更新知识标签
     *
     * @param updateReqVO 知识标签信息
     */
    int updateAppTag(AppTagSaveReqVO updateReqVO);

    /**
     * 删除知识标签
     *
     * @param idList 知识标签编号
     */
    int removeAppTag(Collection<Long> idList);

    /**
     * 获得知识标签详情
     *
     * @param id 知识标签编号
     * @return 知识标签
     */
    AppTagDO getAppTagById(Long id);

    /**
     * 获得全部知识标签列表
     *
     * @return 知识标签列表
     */
    List<AppTagDO> getAppTagList();

    /**
     * 获得全部知识标签 Map
     *
     * @return 知识标签 Map
     */
    Map<Long, AppTagDO> getAppTagMap();


    /**
     * 导入知识标签数据
     *
     * @param importExcelList 知识标签数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    String importAppTag(List<AppTagRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
