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

package tech.qiantong.qontology.module.om.service.ai.aiTarget.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiTarget.vo.*;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiTarget.OmAiTargetDO;
import tech.qiantong.qontology.module.om.dal.mapper.ai.aiTarget.OmAiTargetMapper;
import tech.qiantong.qontology.module.om.service.ai.aiTarget.IOmAiTargetService;
import tech.qiantong.qontology.module.om.service.ai.OmAiCandidateDeleteGuard;
import tech.qiantong.qontology.module.om.enums.ai.OmAiAdoptStatusEnum;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;

/** AI候选建模目标 Service 实现类。 */
@Service
@Transactional(rollbackFor = Exception.class)
public class OmAiTargetServiceImpl extends ServiceImpl<OmAiTargetMapper, OmAiTargetDO> implements IOmAiTargetService {
    @Resource
    private OmAiTargetMapper mapper;

    @Resource
    private OmAiCandidateDeleteGuard deleteGuard;

    /** 获得AI候选建模目标分页列表。 */
    @Override
    public PageResult<OmAiTargetDO> getOmAiTargetPage(OmAiTargetPageReqVO reqVO) {
        PageResult<OmAiTargetDO> result = mapper.selectPage(reqVO);
        for (OmAiTargetDO target : result.getList()) {
            Map<String, Object> counts = mapper.selectRelatedElementCounts(target.getId());
            int objectCount = toCount(counts, "objectCount");
            int relationCount = toCount(counts, "relationCount");
            target.setObjectElementCount(objectCount);
            target.setRelationElementCount(relationCount);
            target.setRelatedElementCount(objectCount + relationCount);
        }
        return result;
    }

    /** 从分类计数结果中安全取出指定列的整型值。 */
    private int toCount(Map<String, Object> counts, String key) {
        Object value = counts == null ? null : counts.get(key);
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    /** 创建AI候选建模目标。 */
    @Override
    public Long createOmAiTarget(OmAiTargetSaveReqVO reqVO) {
        OmAiTargetDO data = BeanUtils.toBean(reqVO, OmAiTargetDO.class);
        if (data.getPriority() == null || data.getPriority() <= 0) {
            data.setPriority(1);
        }
        data.setAcceptStatus("0");
        data.setRelatedElementCount(0);
        data.setAdoptStatus(OmAiAdoptStatusEnum.PENDING.getCode());
        data.setDelFlag(false);
        mapper.insert(data);
        return data.getId();
    }

    /** 更新AI候选建模目标。 */
    @Override
    public int updateOmAiTarget(OmAiTargetSaveReqVO reqVO) {
        OmAiTargetDO existing = getRequired(reqVO.getId());
        if (OmAiAdoptStatusEnum.ADOPTED.getCode().equals(existing.getAdoptStatus())) {
            throw new ServiceException("已采纳数据不可修改");
        }
        OmAiTargetDO data = BeanUtils.toBean(reqVO, OmAiTargetDO.class);
        data.setAdoptStatus(OmAiAdoptStatusEnum.PENDING.getCode());
        data.setAdoptedId(null);
        data.setAdoptMessage(null);
        return mapper.updateById(data);
    }

    /** 批量删除AI候选建模目标：只删除未被绑定的可删部分。 */
    @Override
    public int removeOmAiTarget(Collection<Long> ids) {
        return deleteGuard.deleteCandidates("target", ids);
    }

    /** 获得AI候选建模目标详情。 */
    @Override
    public OmAiTargetDO getOmAiTargetById(Long id) {
        return getRequired(id);
    }

    /** 校验记录存在并返回数据。 */
    private OmAiTargetDO getRequired(Long id) {
        OmAiTargetDO data = mapper.selectById(id);
        if (data == null) {
            throw new ServiceException("AI候选建模目标不存在");
        }
        return data;
    }
}
