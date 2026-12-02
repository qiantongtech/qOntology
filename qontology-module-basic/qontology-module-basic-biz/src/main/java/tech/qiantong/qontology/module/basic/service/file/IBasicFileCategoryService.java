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

package tech.qiantong.qontology.module.basic.service.file;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.basic.controller.admin.file.vo.BasicFileCategoryPageReqVO;
import tech.qiantong.qontology.module.basic.controller.admin.file.vo.BasicFileCategorySaveReqVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.file.BasicFileCategoryDO;

import java.util.List;
import java.util.Map;

/**
 * 模型数据文件分类Service接口
 *
 * @author qModel
 * @date 2026-08-18
 */
public interface IBasicFileCategoryService extends IService<BasicFileCategoryDO> {

    /**
     * 获得模型数据文件分类分页列表
     *
     * @param pageReqVO 分页请求
     * @return 模型数据文件分类分页列表
     */
    PageResult<BasicFileCategoryDO> getModelDataCategoryPage(BasicFileCategoryPageReqVO pageReqVO);

    /**
     * 创建模型数据文件分类
     *
     * @param createReqVO 模型数据文件分类信息
     * @return 模型数据文件分类编号
     */
    Long createModelDataCategory(BasicFileCategorySaveReqVO createReqVO);

    /**
     * 更新模型数据文件分类
     *
     * @param updateReqVO 模型数据文件分类信息
     */
    int updateModelDataCategory(BasicFileCategorySaveReqVO updateReqVO);

    /**
     * 删除模型数据文件分类
     *
     * @param id 模型数据文件分类编号
     */
    int removeModelDataCategory(Long id);

    /**
     * 获得模型数据文件分类详情
     *
     * @param id 模型数据文件分类编号
     * @return 模型数据文件分类
     */
    BasicFileCategoryDO getModelDataCategoryById(Long id);

    /**
     * 获得全部模型数据文件分类列表
     *
     * @return 模型数据文件分类列表
     */
    List<BasicFileCategoryDO> getModelDataCategoryList();

    /**
     * 获得全部模型数据文件分类 Map
     *
     * @return 模型数据文件分类 Map
     */
    Map<Long, BasicFileCategoryDO> getModelDataCategoryMap();

    /**
     * 是否存在模型数据文件分类子节点
     *
     * @param id 模型数据文件分类id
     * @return 结果 true 存在 false 不存在
     */
    boolean hasChildByModelDataCategoryId(Long id);


}
