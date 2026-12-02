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

package tech.qiantong.qontology.module.om.service.ai.aiStage.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import java.util.Collection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiStage.vo.*;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiStage.OmAiStageDO;
import tech.qiantong.qontology.module.om.dal.mapper.ai.aiStage.OmAiStageMapper;
import tech.qiantong.qontology.module.om.service.ai.aiStage.IOmAiStageService;
import tech.qiantong.qontology.module.om.enums.ai.OmAiAdoptStatusEnum;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;

/** AI解析阶段记录 Service 实现类。 */
@Service
@Transactional(rollbackFor = Exception.class)
public class OmAiStageServiceImpl extends ServiceImpl<OmAiStageMapper, OmAiStageDO> implements IOmAiStageService {
    @Resource
    private OmAiStageMapper mapper;

    /** 获得AI解析阶段记录分页列表。 */
    @Override
    public PageResult<OmAiStageDO> getOmAiStagePage(OmAiStagePageReqVO reqVO) {
        return mapper.selectPage(reqVO);
    }

    /** 创建AI解析阶段记录。 */
    @Override
    public Long createOmAiStage(OmAiStageSaveReqVO reqVO) {
        OmAiStageDO data = BeanUtils.toBean(reqVO, OmAiStageDO.class);

        mapper.insert(data);
        return data.getId();
    }

    /** 更新AI解析阶段记录。 */
    @Override
    public int updateOmAiStage(OmAiStageSaveReqVO reqVO) {
        OmAiStageDO existing = getRequired(reqVO.getId());

        OmAiStageDO data = BeanUtils.toBean(reqVO, OmAiStageDO.class);

        return mapper.updateById(data);
    }

    /** 批量删除AI解析阶段记录。 */
    @Override
    public int removeOmAiStage(Collection<Long> ids) {

        return mapper.deleteBatchIds(ids);
    }

    /** 获得AI解析阶段记录详情。 */
    @Override
    public OmAiStageDO getOmAiStageById(Long id) {
        return getRequired(id);
    }

    /** 校验记录存在并返回数据。 */
    private OmAiStageDO getRequired(Long id) {
        OmAiStageDO data = mapper.selectById(id);
        if (data == null) {
            throw new ServiceException("AI解析阶段记录不存在");
        }
        return data;
    }
}
