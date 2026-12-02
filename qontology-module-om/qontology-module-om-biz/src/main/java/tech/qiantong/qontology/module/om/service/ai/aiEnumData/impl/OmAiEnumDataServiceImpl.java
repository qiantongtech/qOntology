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

package tech.qiantong.qontology.module.om.service.ai.aiEnumData.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import java.util.Collection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiEnumData.vo.*;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiEnumData.OmAiEnumDataDO;
import tech.qiantong.qontology.module.om.dal.mapper.ai.aiEnumData.OmAiEnumDataMapper;
import tech.qiantong.qontology.module.om.service.ai.aiEnumData.IOmAiEnumDataService;
import tech.qiantong.qontology.module.om.service.ai.OmAiCandidateDeleteGuard;
import tech.qiantong.qontology.module.om.enums.ai.OmAiAdoptStatusEnum;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;

/** AI候选枚举数据 Service 实现类。 */
@Service
@Transactional(rollbackFor = Exception.class)
public class OmAiEnumDataServiceImpl extends ServiceImpl<OmAiEnumDataMapper, OmAiEnumDataDO> implements IOmAiEnumDataService {
    @Resource
    private OmAiEnumDataMapper mapper;

    @Resource
    private OmAiCandidateDeleteGuard deleteGuard;

    /** 获得AI候选枚举数据分页列表。 */
    @Override
    public PageResult<OmAiEnumDataDO> getOmAiEnumDataPage(OmAiEnumDataPageReqVO reqVO) {
        return mapper.selectPage(reqVO);
    }

    /** 创建AI候选枚举数据。 */
    @Override
    public Long createOmAiEnumData(OmAiEnumDataSaveReqVO reqVO) {
        OmAiEnumDataDO data = BeanUtils.toBean(reqVO, OmAiEnumDataDO.class);
        if (data.getStatus() == null) {
            data.setStatus("0");
        }
        data.setAdoptStatus(OmAiAdoptStatusEnum.PENDING.getCode());
        data.setDelFlag(false);
        mapper.insert(data);
        return data.getId();
    }

    /** 更新AI候选枚举数据。 */
    @Override
    public int updateOmAiEnumData(OmAiEnumDataSaveReqVO reqVO) {
        OmAiEnumDataDO existing = getRequired(reqVO.getId());
        if (OmAiAdoptStatusEnum.ADOPTED.getCode().equals(existing.getAdoptStatus())) {
            throw new ServiceException("已采纳数据不可修改");
        }
        OmAiEnumDataDO data = BeanUtils.toBean(reqVO, OmAiEnumDataDO.class);
        if (data.getStatus() == null) {
            data.setStatus(existing.getStatus());
        }
        data.setAdoptStatus(OmAiAdoptStatusEnum.PENDING.getCode());
        data.setAdoptedId(null);
        data.setAdoptMessage(null);
        return mapper.updateById(data);
    }

    /** 批量删除AI候选枚举数据：只删除可删部分。 */
    @Override
    public int removeOmAiEnumData(Collection<Long> ids) {
        return deleteGuard.deleteCandidates("enum_data", ids);
    }

    /** 获得AI候选枚举数据详情。 */
    @Override
    public OmAiEnumDataDO getOmAiEnumDataById(Long id) {
        return getRequired(id);
    }

    /** 校验记录存在并返回数据。 */
    private OmAiEnumDataDO getRequired(Long id) {
        OmAiEnumDataDO data = mapper.selectById(id);
        if (data == null) {
            throw new ServiceException("AI候选枚举数据不存在");
        }
        return data;
    }
}
