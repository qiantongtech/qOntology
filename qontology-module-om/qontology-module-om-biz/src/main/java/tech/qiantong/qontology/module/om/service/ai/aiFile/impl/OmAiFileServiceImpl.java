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

package tech.qiantong.qontology.module.om.service.ai.aiFile.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import java.util.Collection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.module.om.controller.admin.ai.aiFile.vo.*;
import tech.qiantong.qontology.module.om.dal.dataobject.ai.aiFile.OmAiFileDO;
import tech.qiantong.qontology.module.om.dal.mapper.ai.aiFile.OmAiFileMapper;
import tech.qiantong.qontology.module.om.service.ai.aiFile.IOmAiFileService;
import tech.qiantong.qontology.module.om.enums.ai.OmAiAdoptStatusEnum;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;

/** AI辅助建模文件 Service 实现类。 */
@Service
@Transactional(rollbackFor = Exception.class)
public class OmAiFileServiceImpl extends ServiceImpl<OmAiFileMapper, OmAiFileDO> implements IOmAiFileService {
    @Resource
    private OmAiFileMapper mapper;

    /** 获得AI辅助建模文件分页列表。 */
    @Override
    public PageResult<OmAiFileDO> getOmAiFilePage(OmAiFilePageReqVO reqVO) {
        return mapper.selectPage(reqVO);
    }

    /** 创建AI辅助建模文件。 */
    @Override
    public Long createOmAiFile(OmAiFileSaveReqVO reqVO) {
        OmAiFileDO data = BeanUtils.toBean(reqVO, OmAiFileDO.class);

        mapper.insert(data);
        return data.getId();
    }

    /** 更新AI辅助建模文件。 */
    @Override
    public int updateOmAiFile(OmAiFileSaveReqVO reqVO) {
        OmAiFileDO existing = getRequired(reqVO.getId());

        OmAiFileDO data = BeanUtils.toBean(reqVO, OmAiFileDO.class);

        return mapper.updateById(data);
    }

    /** 批量删除AI辅助建模文件。 */
    @Override
    public int removeOmAiFile(Collection<Long> ids) {

        return mapper.deleteBatchIds(ids);
    }

    /** 获得AI辅助建模文件详情。 */
    @Override
    public OmAiFileDO getOmAiFileById(Long id) {
        return getRequired(id);
    }

    /** 校验记录存在并返回数据。 */
    private OmAiFileDO getRequired(Long id) {
        OmAiFileDO data = mapper.selectById(id);
        if (data == null) {
            throw new ServiceException("AI辅助建模文件不存在");
        }
        return data;
    }
}
