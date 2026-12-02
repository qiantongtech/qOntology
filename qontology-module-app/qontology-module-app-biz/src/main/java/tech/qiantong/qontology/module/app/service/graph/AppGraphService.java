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

package tech.qiantong.qontology.module.app.service.graph;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import tech.qiantong.qontology.core.domain.AjaxResult;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.app.controller.admin.graph.vo.AppGraphPageReqVO;
import tech.qiantong.qontology.module.app.controller.admin.graph.vo.AppGraphRelationshipSaveReqVO;
import tech.qiantong.qontology.module.app.controller.admin.graph.vo.AppGraphVO;
import tech.qiantong.qontology.module.app.controller.admin.graph.vo.DeleteNodeAttributeVO;

import java.util.List;
import java.util.Map;

public interface AppGraphService {
    Map<String, Object> getGraph(AppGraphVO appGraphVO);

    PageResult<JSONObject> getGraphPage(AppGraphPageReqVO appGraphVO);

    AjaxResult getDynamicEntityList(AppGraphVO appGraphVO);

    /**
     * 查询结构化实体关联的源数据记录。
     *
     * @param nodeId 图谱实体编号
     * @return 数据源及字段值
     */
    Map<String, Object> getNodeDatasource(String nodeId);

    Map<String, Object> getGraphDataStatistics(AppGraphVO appGraphVO);

    /**
     * 新增实体
     *
     * @param jsonArray
     * @return
     */
    Boolean addNode(JSONArray jsonArray);

    /**
     * 编辑三元组
     *
     * @param graphRelationshipSaveReqVOList
     * @return
     */
    Boolean addTripletRel(List<AppGraphRelationshipSaveReqVO> graphRelationshipSaveReqVOList);

    AjaxResult deleteNodeAttributeById(DeleteNodeAttributeVO deleteNodeAttributeVO);

    AjaxResult updateReleaseStatus(AppGraphVO appGraphVO);

    AjaxResult deleteNode(String id);

    /**
     * 批量删除节点
     *
     * @param ids
     * @return
     */
    Boolean deleteNodeByIds(String[] ids);

    AjaxResult deleteRelationshipById(String id);

    AjaxResult deleteRelationshipsByIds(String[] ids);

    Map<String, Object> getTableGraph(AppGraphVO appGraphVO);
}
