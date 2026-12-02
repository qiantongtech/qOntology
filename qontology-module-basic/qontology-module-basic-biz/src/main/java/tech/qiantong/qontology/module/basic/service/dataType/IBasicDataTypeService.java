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

package tech.qiantong.qontology.module.basic.service.dataType;

import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.basic.controller.admin.dataType.vo.BasicDataTypePageReqVO;
import tech.qiantong.qontology.module.basic.controller.admin.dataType.vo.BasicDataTypeRespVO;
import tech.qiantong.qontology.module.basic.controller.admin.dataType.vo.BasicDataTypeSaveReqVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.dataType.BasicDataTypeDO;

/**
 * 数据类型Service接口
 *
 * @author qOntology
 * @date 2026-10-16
 */
public interface IBasicDataTypeService extends IService<BasicDataTypeDO> {
    /**
     * 获得数据类型分页列表
     *
     * @param pageReqVO 分页请求
     * @return 数据类型分页列表
     */
    PageResult<BasicDataTypeDO> getBasicDataTypePage(BasicDataTypePageReqVO pageReqVO);

    /**
     * 创建数据类型
     *
     * @param createReqVO 数据类型信息
     * @return 数据类型编号
     */
    Long createBasicDataType(BasicDataTypeSaveReqVO createReqVO);

    /**
     * 更新数据类型
     *
     * @param updateReqVO 数据类型信息
     * @return 实际受影响的记录数
     */
    int updateBasicDataType(BasicDataTypeSaveReqVO updateReqVO);

    /**
     * 删除数据类型
     *
     * @param idList 数据类型编号
     * @return 实际受影响的记录数
     */
    int removeBasicDataType(Collection<Long> idList);

    /**
     * 获得数据类型详情
     *
     * @param id 数据类型编号
     * @return 数据类型
     */
    BasicDataTypeDO getBasicDataTypeById(Long id);
}
