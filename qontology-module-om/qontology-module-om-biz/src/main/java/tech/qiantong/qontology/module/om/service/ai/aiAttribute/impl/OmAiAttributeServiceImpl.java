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

package tech.qiantong.qontology.module.om.service.ai.aiAttribute.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import java.util.Collection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiAttribute.vo.*;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiAttribute.OmAiAttributeDO;
import tech.qiantong.qontology.module.om.dal.mapper.ai.aiAttribute.OmAiAttributeMapper;
import tech.qiantong.qontology.module.om.service.ai.aiAttribute.IOmAiAttributeService;
import tech.qiantong.qontology.module.om.service.ai.OmAiCandidateDeleteGuard;
import tech.qiantong.qontology.module.om.enums.ai.OmAiAdoptStatusEnum;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;

/** AI候选对象类型属性 Service 实现类。 */
@Service
@Transactional(rollbackFor = Exception.class)
public class OmAiAttributeServiceImpl extends ServiceImpl<OmAiAttributeMapper, OmAiAttributeDO> implements IOmAiAttributeService {
    @Resource
    private OmAiAttributeMapper mapper;

    @Resource
    private OmAiCandidateDeleteGuard deleteGuard;

    /** 获得AI候选对象类型属性分页列表。 */
    @Override
    public PageResult<OmAiAttributeDO> getOmAiAttributePage(OmAiAttributePageReqVO reqVO) {
        return mapper.selectPage(reqVO);
    }

    /** 创建AI候选对象类型属性。 */
    @Override
    public Long createOmAiAttribute(OmAiAttributeSaveReqVO reqVO) {
        OmAiAttributeDO data = BeanUtils.toBean(reqVO, OmAiAttributeDO.class);
        data.setAdoptStatus(OmAiAdoptStatusEnum.PENDING.getCode());
        data.setDelFlag(false);
        mapper.insert(data);
        return data.getId();
    }

    /** 更新AI候选对象类型属性。 */
    @Override
    public int updateOmAiAttribute(OmAiAttributeSaveReqVO reqVO) {
        OmAiAttributeDO existing = getRequired(reqVO.getId());
        if (OmAiAdoptStatusEnum.ADOPTED.getCode().equals(existing.getAdoptStatus())) {
            throw new ServiceException("已采纳数据不可修改");
        }
        OmAiAttributeDO data = BeanUtils.toBean(reqVO, OmAiAttributeDO.class);
        data.setAdoptStatus(OmAiAdoptStatusEnum.PENDING.getCode());
        data.setAdoptedId(null);
        data.setAdoptMessage(null);
        return mapper.updateById(data);
    }

    /** 批量删除AI候选对象类型属性：只删除可删部分。 */
    @Override
    public int removeOmAiAttribute(Collection<Long> ids) {
        return deleteGuard.deleteCandidates("attribute", ids);
    }

    /** 获得AI候选对象类型属性详情。 */
    @Override
    public OmAiAttributeDO getOmAiAttributeById(Long id) {
        return getRequired(id);
    }

    /** 校验记录存在并返回数据。 */
    private OmAiAttributeDO getRequired(Long id) {
        OmAiAttributeDO data = mapper.selectById(id);
        if (data == null) {
            throw new ServiceException("AI候选对象类型属性不存在");
        }
        return data;
    }
}
