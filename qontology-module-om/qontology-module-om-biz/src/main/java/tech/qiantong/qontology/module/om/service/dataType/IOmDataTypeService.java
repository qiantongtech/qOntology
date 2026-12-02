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

package tech.qiantong.qontology.module.om.service.dataType;

import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.om.controller.admin.dataType.vo.OmDataTypeEnumOptionRespVO;
import tech.qiantong.qontology.module.om.controller.admin.dataType.vo.OmDataTypePageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.dataType.vo.OmDataTypeRespVO;
import tech.qiantong.qontology.module.om.controller.admin.dataType.vo.OmDataTypeSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.dataType.OmDataTypeDO;

/**
 * 数据类型Service接口
 *
 * @author qOntology
 * @date 2026-10-16
 */
public interface IOmDataTypeService extends IService<OmDataTypeDO> {

    /** 仅更新指定版本下业务数据类型的启用状态。 */
    int updateOmDataTypeStatus(Long id, Long versionId, Integer status);
    /**
     * 获得数据类型分页列表
     *
     * @param pageReqVO 分页请求
     * @return 数据类型分页列表
     */
    PageResult<OmDataTypeDO> getOmDataTypePage(OmDataTypePageReqVO pageReqVO);

    /**
     * 创建数据类型
     *
     * @param createReqVO 数据类型信息
     * @return 数据类型编号
     */
    Long createOmDataType(OmDataTypeSaveReqVO createReqVO);

    /**
     * 更新数据类型
     *
     * @param updateReqVO 数据类型信息
     * @return 实际受影响的记录数
     */
    int updateOmDataType(OmDataTypeSaveReqVO updateReqVO);

    /**
     * 删除数据类型
     *
     * @param idList 数据类型编号
     * @param versionId 项目版本 ID
     * @return 实际受影响的记录数
     */
    int removeOmDataType(Collection<Long> idList, Long versionId);

    /**
     * 批量校验业务数据类型是否可删除。
     *
     * <p>启用中、被对象类型属性引用、被公理/规则引用的业务数据类型不可删除。</p>
     *
     * @param idList 待校验的数据类型编号集合
     * @param versionId 项目版本 ID
     * @return 编号到不可删除原因的映射，仅包含不可删除的数据类型
     */
    Map<Long, String> checkDeletable(Collection<Long> idList, Long versionId);

    /**
     * 获得数据类型详情
     *
     * @param id 数据类型编号
     * @param versionId 项目版本 ID
     * @return 数据类型
     */
    OmDataTypeDO getOmDataTypeById(Long id, Long versionId);

    /**
     * 按来源查询当前项目版本或全局可用的枚举类型
     *
     * @param versionId 项目版本 ID
     * @param enumSource 枚举来源，PROJECT 当前项目版本，GLOBAL 全局
     * @return 枚举类型选项集合
     */
    List<OmDataTypeEnumOptionRespVO> getEnumOptions(Long versionId, String enumSource);
}
