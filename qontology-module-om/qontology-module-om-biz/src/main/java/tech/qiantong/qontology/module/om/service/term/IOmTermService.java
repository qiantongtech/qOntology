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

package tech.qiantong.qontology.module.om.service.term;

import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.om.controller.admin.term.vo.OmTermPageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.term.vo.OmTermRespVO;
import tech.qiantong.qontology.module.om.controller.admin.term.vo.OmTermSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.term.OmTermDO;

/**
 * 术语Service接口
 *
 * @author qOntology
 * @date 2026-10-10
 */
public interface IOmTermService extends IService<OmTermDO> {
    /**
     * 获得术语分页列表
     *
     * @param pageReqVO 分页请求
     * @return 术语分页列表
     */
    PageResult<OmTermDO> getOmTermPage(OmTermPageReqVO pageReqVO);

    /**
     * 创建术语
     *
     * @param createReqVO 术语信息
     * @return 术语编号
     */
    Long createOmTerm(OmTermSaveReqVO createReqVO);

    /**
     * 更新术语
     *
     * @param updateReqVO 术语信息
     * @return 实际受影响的记录数
     */
    int updateOmTerm(OmTermSaveReqVO updateReqVO);

    /** 仅修改当前项目版本内术语的启用状态。 */
    int updateOmTermStatus(Long id, Long versionId, Integer status);

    /**
     * 删除术语
     *
     * @param idList 术语编号
     * @return 实际受影响的记录数
     */
    int removeOmTerm(Collection<Long> idList);

    /**
     * 获得术语详情
     *
     * @param id 术语编号
     * @return 术语
     */
    OmTermDO getOmTermById(Long id);

    /**
     * 获得全部术语列表
     *
     * @return 术语列表
     */
    List<OmTermDO> getOmTermList();

    /**
     * 获得全部术语 Map
     *
     * @return 术语 Map
     */
    Map<Long, OmTermDO> getOmTermMap();

    /**
     * 导入术语数据
     *
     * @param importExcelList 术语数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 导入处理结果说明
     */
    String importOmTerm(List<OmTermRespVO> importExcelList, boolean isUpdateSupport, String operName);
}
