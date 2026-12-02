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

package tech.qiantong.qontology.module.om.service.ai.aiTerm.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import java.util.Collection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiTerm.vo.*;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiTerm.OmAiTermDO;
import tech.qiantong.qontology.module.om.dal.mapper.ai.aiTerm.OmAiTermMapper;
import tech.qiantong.qontology.module.om.service.ai.aiTerm.IOmAiTermService;
import tech.qiantong.qontology.module.om.service.ai.OmAiCandidateDeleteGuard;
import tech.qiantong.qontology.module.om.enums.ai.OmAiAdoptStatusEnum;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;

/** AI候选术语 Service 实现类。 */
@Service
@Transactional(rollbackFor = Exception.class)
public class OmAiTermServiceImpl extends ServiceImpl<OmAiTermMapper, OmAiTermDO> implements IOmAiTermService {
    @Resource
    private OmAiTermMapper mapper;

    @Resource
    private OmAiCandidateDeleteGuard deleteGuard;

    /** 获得AI候选术语分页列表。 */
    @Override
    public PageResult<OmAiTermDO> getOmAiTermPage(OmAiTermPageReqVO reqVO) {
        return mapper.selectPage(reqVO);
    }

    /** 创建AI候选术语。 */
    @Override
    public Long createOmAiTerm(OmAiTermSaveReqVO reqVO) {
        OmAiTermDO data = BeanUtils.toBean(reqVO, OmAiTermDO.class);
        data.setAdoptStatus(OmAiAdoptStatusEnum.PENDING.getCode());
        data.setDelFlag(false);
        mapper.insert(data);
        return data.getId();
    }

    /** 更新AI候选术语。 */
    @Override
    public int updateOmAiTerm(OmAiTermSaveReqVO reqVO) {
        OmAiTermDO existing = getRequired(reqVO.getId());
        if (OmAiAdoptStatusEnum.ADOPTED.getCode().equals(existing.getAdoptStatus())) {
            throw new ServiceException("已采纳数据不可修改");
        }
        OmAiTermDO data = BeanUtils.toBean(reqVO, OmAiTermDO.class);
        data.setAdoptStatus(OmAiAdoptStatusEnum.PENDING.getCode());
        data.setAdoptedId(null);
        data.setAdoptMessage(null);
        return mapper.updateById(data);
    }

    /** 批量删除AI候选术语：只删除可删部分。 */
    @Override
    public int removeOmAiTerm(Collection<Long> ids) {
        return deleteGuard.deleteCandidates("term", ids);
    }

    /** 获得AI候选术语详情。 */
    @Override
    public OmAiTermDO getOmAiTermById(Long id) {
        return getRequired(id);
    }

    /** 校验记录存在并返回数据。 */
    private OmAiTermDO getRequired(Long id) {
        OmAiTermDO data = mapper.selectById(id);
        if (data == null) {
            throw new ServiceException("AI候选术语不存在");
        }
        return data;
    }
}
