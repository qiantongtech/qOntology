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
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumDataPageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumDataRespVO;
import tech.qiantong.qontology.module.om.controller.admin.enumeration.vo.OmEnumDataSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.enumeration.OmEnumDataDO;

/**
 * 枚举数据Service接口
 *
 * @author qOntology
 * @date 2026-10-10
 */
public interface IOmEnumDataService extends IService<OmEnumDataDO> {
    /**
     * 获得枚举数据分页列表
     *
     * @param pageReqVO 分页请求
     * @return 枚举数据分页列表
     */
    PageResult<OmEnumDataDO> getOmEnumDataPage(OmEnumDataPageReqVO pageReqVO);

    /**
     * 创建枚举数据
     *
     * @param createReqVO 枚举数据信息
     * @return 枚举数据编号
     */
    Long createOmEnumData(OmEnumDataSaveReqVO createReqVO);

    /**
     * 更新枚举数据
     *
     * @param updateReqVO 枚举数据信息
     * @return 实际受影响的记录数
     */
    int updateOmEnumData(OmEnumDataSaveReqVO updateReqVO);

    /**
     * 删除枚举数据
     *
     * @param idList 枚举数据编号
     * @return 实际受影响的记录数
     */
    int removeOmEnumData(Collection<Long> idList);

    /**
     * 获得枚举数据详情
     *
     * @param id 枚举数据编号
     * @return 枚举数据
     */
    OmEnumDataDO getOmEnumDataById(Long id);

    /**
     * 获得全部枚举数据列表
     *
     * @return 枚举数据列表
     */
    List<OmEnumDataDO> getOmEnumDataList();

    /**
     * 获得全部枚举数据 Map
     *
     * @return 枚举数据 Map
     */
    Map<Long, OmEnumDataDO> getOmEnumDataMap();

    /**
     * 导入枚举数据数据
     *
     * @param importExcelList 枚举数据数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 导入处理结果说明
     */
    String importOmEnumData(List<OmEnumDataRespVO> importExcelList, boolean isUpdateSupport, String operName);
}
