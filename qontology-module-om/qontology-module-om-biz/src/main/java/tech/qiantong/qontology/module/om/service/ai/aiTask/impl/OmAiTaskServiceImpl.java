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

package tech.qiantong.qontology.module.om.service.ai.aiTask.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import java.util.Collection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiTask.vo.*;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiTask.OmAiTaskDO;
import tech.qiantong.qontology.module.om.dal.mapper.ai.aiTask.OmAiTaskMapper;
import tech.qiantong.qontology.module.om.service.ai.aiTask.IOmAiTaskService;
import tech.qiantong.qontology.module.om.enums.ai.OmAiAdoptStatusEnum;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;

/** AI辅助建模任务 Service 实现类。 */
@Service
@Transactional(rollbackFor = Exception.class)
public class OmAiTaskServiceImpl extends ServiceImpl<OmAiTaskMapper, OmAiTaskDO> implements IOmAiTaskService {
    @Resource
    private OmAiTaskMapper mapper;

    /** 获得AI辅助建模任务分页列表。 */
    @Override
    public PageResult<OmAiTaskDO> getOmAiTaskPage(OmAiTaskPageReqVO reqVO) {
        return mapper.selectPage(reqVO);
    }

    /** 创建AI辅助建模任务。 */
    @Override
    public Long createOmAiTask(OmAiTaskSaveReqVO reqVO) {
        OmAiTaskDO data = BeanUtils.toBean(reqVO, OmAiTaskDO.class);

        mapper.insert(data);
        return data.getId();
    }

    /** 更新AI辅助建模任务。 */
    @Override
    public int updateOmAiTask(OmAiTaskSaveReqVO reqVO) {
        OmAiTaskDO existing = getRequired(reqVO.getId());

        OmAiTaskDO data = BeanUtils.toBean(reqVO, OmAiTaskDO.class);

        return mapper.updateById(data);
    }

    /** 批量删除AI辅助建模任务。 */
    @Override
    public int removeOmAiTask(Collection<Long> ids) {

        return mapper.deleteBatchIds(ids);
    }

    /** 获得AI辅助建模任务详情。 */
    @Override
    public OmAiTaskDO getOmAiTaskById(Long id) {
        return getRequired(id);
    }

    /** 校验记录存在并返回数据。 */
    private OmAiTaskDO getRequired(Long id) {
        OmAiTaskDO data = mapper.selectById(id);
        if (data == null) {
            throw new ServiceException("AI辅助建模任务不存在");
        }
        return data;
    }
}
