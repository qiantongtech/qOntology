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

package tech.qiantong.qontology.module.basic.service.enumeration;

import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.basic.controller.admin.enumeration.vo.BasicEnumTypePageReqVO;
import tech.qiantong.qontology.module.basic.controller.admin.enumeration.vo.BasicEnumTypeRespVO;
import tech.qiantong.qontology.module.basic.controller.admin.enumeration.vo.BasicEnumTypeSaveReqVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.enumeration.BasicEnumTypeDO;

/**
 * 枚举类型Service接口
 *
 * @author qOntology
 * @date 2026-10-10
 */
public interface IBasicEnumTypeService extends IService<BasicEnumTypeDO> {
    /**
     * 获得枚举类型分页列表
     *
     * @param pageReqVO 分页请求
     * @return 枚举类型分页列表
     */
    PageResult<BasicEnumTypeDO> getBasicEnumTypePage(BasicEnumTypePageReqVO pageReqVO);

    /**
     * 创建枚举类型
     *
     * @param createReqVO 枚举类型信息
     * @return 枚举类型编号
     */
    Long createBasicEnumType(BasicEnumTypeSaveReqVO createReqVO);

    /**
     * 更新枚举类型
     *
     * @param updateReqVO 枚举类型信息
     * @return 实际受影响的记录数
     */
    int updateBasicEnumType(BasicEnumTypeSaveReqVO updateReqVO);

    /**
     * 删除枚举类型
     *
     * @param idList 枚举类型编号
     * @return 实际受影响的记录数
     */
    int removeBasicEnumType(Collection<Long> idList);

    /**
     * 获得枚举类型详情
     *
     * @param id 枚举类型编号
     * @return 枚举类型
     */
    BasicEnumTypeDO getBasicEnumTypeById(Long id);

    /**
     * 获得全部枚举类型列表
     *
     * @return 枚举类型列表
     */
    List<BasicEnumTypeDO> getBasicEnumTypeList();

    /**
     * 获得全部枚举类型 Map
     *
     * @return 枚举类型 Map
     */
    Map<Long, BasicEnumTypeDO> getBasicEnumTypeMap();

    /**
     * 获得枚举类型列表
     *
     * @return 枚举类型列表
     */
    List<BasicEnumTypeRespVO> queryEnumTypeDict();
}
