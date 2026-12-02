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

package tech.qiantong.qontology.module.om.service.ai.aiDataRule.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import java.util.Collection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiDataRule.vo.OmAiDataRulePageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiDataRule.vo.OmAiDataRuleSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiDataRule.OmAiDataRuleDO;
import tech.qiantong.qontology.module.om.dal.mapper.ai.aiDataRule.OmAiDataRuleMapper;
import tech.qiantong.qontology.module.om.enums.ai.OmAiAdoptStatusEnum;
import tech.qiantong.qontology.module.om.service.ai.aiDataRule.IOmAiDataRuleService;
import tech.qiantong.qontology.module.om.service.ai.OmAiCandidateDeleteGuard;

/** AI候选数据规则服务实现。 */
@Service
@Transactional(rollbackFor = Exception.class)
public class OmAiDataRuleServiceImpl extends ServiceImpl<OmAiDataRuleMapper, OmAiDataRuleDO>
        implements IOmAiDataRuleService {

    @Resource
    private OmAiCandidateDeleteGuard deleteGuard;

    @Override
    public PageResult<OmAiDataRuleDO> getPage(OmAiDataRulePageReqVO req) {
        return baseMapper.selectPage(req);
    }

    @Override
    public Long create(OmAiDataRuleSaveReqVO req) {
        OmAiDataRuleDO data = BeanUtils.toBean(req, OmAiDataRuleDO.class);
        data.setAdoptStatus(OmAiAdoptStatusEnum.PENDING.getCode());
        data.setDelFlag(false);
        baseMapper.insert(data);
        return data.getId();
    }

    @Override
    public int update(OmAiDataRuleSaveReqVO req) {
        OmAiDataRuleDO existing = get(req.getId());
        if (OmAiAdoptStatusEnum.ADOPTED.getCode().equals(existing.getAdoptStatus())) {
            throw new ServiceException("已采纳数据不可修改");
        }
        OmAiDataRuleDO data = BeanUtils.toBean(req, OmAiDataRuleDO.class);
        data.setAdoptStatus(OmAiAdoptStatusEnum.PENDING.getCode());
        data.setAdoptedId(null);
        data.setAdoptMessage(null);
        return baseMapper.updateById(data);
    }

    @Override
    public int remove(Collection<Long> ids) {
        return deleteGuard.deleteCandidates("data_rule", ids);
    }

    @Override
    public OmAiDataRuleDO get(Long id) {
        OmAiDataRuleDO data = baseMapper.selectById(id);
        if (data == null) {
            throw new ServiceException("AI候选数据规则不存在");
        }
        return data;
    }
}
