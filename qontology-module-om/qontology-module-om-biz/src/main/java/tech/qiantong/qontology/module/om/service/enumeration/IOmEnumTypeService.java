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

package tech.qiantong.qontology.module.om.service.enumeration;

import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumTypePageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumTypeRespVO;
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumTypeSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.enumeration.OmEnumTypeDO;

/**
 * 枚举类型Service接口
 *
 * @author qOntology
 * @date 2026-10-10
 */
public interface IOmEnumTypeService extends IService<OmEnumTypeDO> {
    /**
     * 获得枚举类型分页列表
     *
     * @param pageReqVO 分页请求
     * @return 枚举类型分页列表
     */
    PageResult<OmEnumTypeDO> getOmEnumTypePage(OmEnumTypePageReqVO pageReqVO);

    /**
     * 创建枚举类型
     *
     * @param createReqVO 枚举类型信息
     * @return 枚举类型编号
     */
    Long createOmEnumType(OmEnumTypeSaveReqVO createReqVO);

    /**
     * 更新枚举类型
     *
     * @param updateReqVO 枚举类型信息
     * @return 实际受影响的记录数
     */
    int updateOmEnumType(OmEnumTypeSaveReqVO updateReqVO);

    /**
     * 删除枚举类型
     *
     * @param idList 枚举类型编号
     * @return 实际受影响的记录数
     */
    int removeOmEnumType(Collection<Long> idList);

    /**
     * 批量校验枚举类型是否可删除。
     *
     * <p>启用中、存在枚举数据、被对象类型属性引用、被业务数据类型引用、被公理/规则引用的枚举不可删除。</p>
     *
     * @param idList 待校验的枚举类型编号集合
     * @return 编号到不可删除原因的映射，仅包含不可删除的枚举；未命中的编号代可删除
     */
    Map<Long, String> checkDeletable(Collection<Long> idList);

    /**
     * 获得枚举类型详情
     *
     * @param id 枚举类型编号
     * @return 枚举类型
     */
    OmEnumTypeDO getOmEnumTypeById(Long id);

    /**
     * 获得全部枚举类型列表
     *
     * @return 枚举类型列表
     */
    List<OmEnumTypeDO> getOmEnumTypeList();

    /**
     * 获得全部枚举类型 Map
     *
     * @return 枚举类型 Map
     */
    Map<Long, OmEnumTypeDO> getOmEnumTypeMap();

    /**
     * 导入枚举类型数据
     *
     * @param importExcelList 枚举类型数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 导入处理结果说明
     */
    String importOmEnumType(List<OmEnumTypeRespVO> importExcelList, boolean isUpdateSupport, String operName);
}
