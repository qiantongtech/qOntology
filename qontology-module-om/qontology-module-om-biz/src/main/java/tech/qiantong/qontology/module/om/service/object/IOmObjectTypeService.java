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

package tech.qiantong.qontology.module.om.service.object;

import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.om.controller.admin.object.vo.OmObjectTypePageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.object.vo.OmObjectTypeRespVO;
import tech.qiantong.qontology.module.om.controller.admin.object.vo.OmObjectTypeSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeDO;

/**
 * 对象类型Service接口
 *
 * @author qOntology
 * @date 2026-10-12
 */
public interface IOmObjectTypeService extends IService<OmObjectTypeDO> {
    /**
     * 获得对象类型分页列表
     *
     * @param pageReqVO 分页请求
     * @return 对象类型分页列表
     */
    PageResult<OmObjectTypeDO> getOmObjectTypePage(OmObjectTypePageReqVO pageReqVO);

    /**
     * 创建对象类型
     *
     * @param createReqVO 对象类型信息
     * @return 对象类型编号
     */
    Long createOmObjectType(OmObjectTypeSaveReqVO createReqVO);

    /**
     * 更新对象类型
     *
     * @param updateReqVO 对象类型信息
     * @return 实际受影响的记录数
     */
    int updateOmObjectType(OmObjectTypeSaveReqVO updateReqVO);

    /**
     * 删除对象类型
     *
     * @param id 对象类型编号
     * @return 实际受影响的记录数
     */
    int removeOmObjectType(Long id);

    /**
     * 批量校验对象类型是否可删除，返回编号到不可删除原因的映射（仅包含不可删除项）。
     *
     * @param idList 待校验的对象类型编号集合
     * @return 编号到不可删除原因的映射
     */
    Map<Long, String> checkDeletable(Collection<Long> idList);

    /**
     * 获得对象类型详情
     *
     * @param id 对象类型编号
     * @return 对象类型
     */
    OmObjectTypeDO getOmObjectTypeById(Long id);

    /**
     * 获得全部对象类型列表
     *
     * @return 对象类型列表
     */
    List<OmObjectTypeDO> getOmObjectTypeList();

    /**
     * 获得同工作区的上级对象类型候选列表，排除自身及下级
     *
     * @param id 当前对象类型编号
     * @return 对象类型列表
     */
    List<OmObjectTypeDO> getOmObjectTypeListExcludeChild(Long id);

    /**
     * 获得全部对象类型 Map
     *
     * @return 对象类型 Map
     */
    Map<Long, OmObjectTypeDO> getOmObjectTypeMap();

    /**
     * 导入对象类型数据
     *
     * @param importExcelList 对象类型数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 导入处理结果说明
     */
    String importOmObjectType(List<OmObjectTypeRespVO> importExcelList, boolean isUpdateSupport, String operName);
}
