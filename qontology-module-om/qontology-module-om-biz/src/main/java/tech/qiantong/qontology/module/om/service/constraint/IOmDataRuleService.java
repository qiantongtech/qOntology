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

package tech.qiantong.qontology.module.om.service.constraint;

import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.om.controller.admin.constraint.vo.OmDataRulePageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.constraint.vo.OmDataRuleRespVO;
import tech.qiantong.qontology.module.om.controller.admin.constraint.vo.OmDataRuleSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.constraint.OmDataRuleDO;

/**
 * 数据规则Service接口
 *
 * @author qOntology
 * @date 2026-10-28
 */
public interface IOmDataRuleService extends IService<OmDataRuleDO> {
    /**
     * 获得数据规则分页列表
     *
     * @param pageReqVO 分页请求
     * @return 数据规则分页列表
     */
    PageResult<OmDataRuleDO> getOmDataRulePage(OmDataRulePageReqVO pageReqVO);

    /**
     * 创建数据规则
     *
     * @param createReqVO 数据规则信息
     * @return 数据规则编号
     */
    Long createOmDataRule(OmDataRuleSaveReqVO createReqVO);

    /**
     * 更新数据规则
     *
     * @param updateReqVO 数据规则信息
     * @return 实际受影响的记录数
     */
    int updateOmDataRule(OmDataRuleSaveReqVO updateReqVO);

    /**
     * 删除数据规则
     *
     * @param idList 数据规则编号
     * @return 实际受影响的记录数
     */
    int removeOmDataRule(Collection<Long> idList);

    /**
     * 获得数据规则详情
     *
     * @param id 数据规则编号
     * @return 数据规则
     */
    OmDataRuleDO getOmDataRuleById(Long id);

    /**
     * 获得全部数据规则列表
     *
     * @return 数据规则列表
     */
    List<OmDataRuleDO> getOmDataRuleList();

    /**
     * 获得全部数据规则 Map
     *
     * @return 数据规则 Map
     */
    Map<Long, OmDataRuleDO> getOmDataRuleMap();

    /**
     * 导入数据规则数据
     *
     * @param importExcelList 数据规则数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 导入处理结果说明
     */
    String importOmDataRule(List<OmDataRuleRespVO> importExcelList, boolean isUpdateSupport, String operName);
}
