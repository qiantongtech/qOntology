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

package tech.qiantong.qontology.module.om.service.ai.aiRelation.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import java.util.Collection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiRelation.vo.*;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiRelation.OmAiRelationDO;
import tech.qiantong.qontology.module.om.dal.mapper.ai.aiRelation.OmAiRelationMapper;
import tech.qiantong.qontology.module.om.service.ai.aiRelation.IOmAiRelationService;
import tech.qiantong.qontology.module.om.service.ai.OmAiCandidateDeleteGuard;
import tech.qiantong.qontology.module.om.enums.ai.OmAiAdoptStatusEnum;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;

/** AI候选对象类型关系 Service 实现类。 */
@Service
@Transactional(rollbackFor = Exception.class)
public class OmAiRelationServiceImpl extends ServiceImpl<OmAiRelationMapper, OmAiRelationDO> implements IOmAiRelationService {
    @Resource
    private OmAiRelationMapper mapper;

    @Resource
    private OmAiCandidateDeleteGuard deleteGuard;

    /** 获得AI候选对象类型关系分页列表。 */
    @Override
    public PageResult<OmAiRelationDO> getOmAiRelationPage(OmAiRelationPageReqVO reqVO) {
        return mapper.selectPage(reqVO);
    }

    /** 创建AI候选对象类型关系。 */
    @Override
    public Long createOmAiRelation(OmAiRelationSaveReqVO reqVO) {
        OmAiRelationDO data = BeanUtils.toBean(reqVO, OmAiRelationDO.class);
        data.setAdoptStatus(OmAiAdoptStatusEnum.PENDING.getCode());
        data.setDelFlag(false);
        mapper.insert(data);
        return data.getId();
    }

    /** 更新AI候选对象类型关系。 */
    @Override
    public int updateOmAiRelation(OmAiRelationSaveReqVO reqVO) {
        OmAiRelationDO existing = getRequired(reqVO.getId());
        if (OmAiAdoptStatusEnum.ADOPTED.getCode().equals(existing.getAdoptStatus())) {
            throw new ServiceException("已采纳数据不可修改");
        }
        OmAiRelationDO data = BeanUtils.toBean(reqVO, OmAiRelationDO.class);
        data.setAdoptStatus(OmAiAdoptStatusEnum.PENDING.getCode());
        data.setAdoptedId(null);
        data.setAdoptMessage(null);
        return mapper.updateById(data);
    }

    /** 批量删除AI候选对象类型关系：只删除可删部分，并级联解绑建模目标。 */
    @Override
    public int removeOmAiRelation(Collection<Long> ids) {
        return deleteGuard.deleteCandidates("relation", ids);
    }

    /** 获得AI候选对象类型关系详情。 */
    @Override
    public OmAiRelationDO getOmAiRelationById(Long id) {
        return getRequired(id);
    }

    /** 校验记录存在并返回数据。 */
    private OmAiRelationDO getRequired(Long id) {
        OmAiRelationDO data = mapper.selectById(id);
        if (data == null) {
            throw new ServiceException("AI候选对象类型关系不存在");
        }
        return data;
    }
}
