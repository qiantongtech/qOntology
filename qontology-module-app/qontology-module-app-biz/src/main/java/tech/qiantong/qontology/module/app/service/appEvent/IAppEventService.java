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

package tech.qiantong.qontology.module.app.service.appEvent;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.app.controller.admin.appEvent.vo.AppEventPageReqVO;
import tech.qiantong.qontology.module.app.controller.admin.appEvent.vo.AppEventRespVO;
import tech.qiantong.qontology.module.app.controller.admin.appEvent.vo.AppEventSaveReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appEvent.AppEventDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 事件管理Service接口
 *
 * @author qknow
 * @date 2025-11-11
 */
public interface IAppEventService extends IService<AppEventDO> {

    /**
     * 获得事件管理分页列表
     *
     * @param pageReqVO 分页请求
     * @return 事件管理分页列表
     */
    PageResult<AppEventDO> getAppEventPage(AppEventPageReqVO pageReqVO);

    /**
     * 创建事件管理
     *
     * @param createReqVO 事件管理信息
     * @return 事件管理编号
     */
    Long createAppEvent(AppEventSaveReqVO createReqVO);

    /**
     * 更新事件管理
     *
     * @param updateReqVO 事件管理信息
     */
    int updateAppEvent(AppEventSaveReqVO updateReqVO);

    /**
     * 删除事件管理
     *
     * @param idList 事件管理编号
     */
    int removeAppEvent(Collection<Long> idList);

    /**
     * 获得事件管理详情
     *
     * @param id 事件管理编号
     * @return 事件管理
     */
    AppEventDO getAppEventById(Long id);

    /**
     * 获得全部事件管理列表
     *
     * @return 事件管理列表
     */
    List<AppEventDO> getAppEventList();

    /**
     * 获得全部事件管理 Map
     *
     * @return 事件管理 Map
     */
    Map<Long, AppEventDO> getAppEventMap();


    /**
     * 导入事件管理数据
     *
     * @param importExcelList 事件管理数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    String importAppEvent(List<AppEventRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 获取实体关联的事件列表数据
     *
     * @return 事件管理列表
     */
    List<AppEventDO> getEventDataById(Long entityId);


}
