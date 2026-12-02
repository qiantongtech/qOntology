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

package tech.qiantong.qontology.module.om.api;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import tech.qiantong.qontology.core.domain.model.LoginUser;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.om.dal.dataobject.term.OmTermDO;
import tech.qiantong.qontology.module.om.dal.mapper.term.OmTermMapper;
import tech.qiantong.qontology.module.om.api.service.IProjectRepeatable;
import tech.qiantong.qontology.module.om.api.service.ProjectCopyContext;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OmTermApiServiceImpl implements IProjectRepeatable {

    @Resource
    private OmTermMapper omTermMapper;

    /**
     * 复制
     *
     * @param context 项目版本复制上下文
     * @return 是否复制成功
     */
    @Override
    public Boolean copy(ProjectCopyContext context) {
        Long sourceVersionId = context.getSourceVersionId();
        Long targetVersionId = context.getTargetVersionId();
        LoginUser currentUser = context.getCurrentUser();
        // 查询源版本下的全部术语
        LambdaQueryWrapper<OmTermDO> queryWrapper = Wrappers.lambdaQuery(OmTermDO.class)
                .eq(OmTermDO::getVersionId, sourceVersionId);
        List<OmTermDO> sourceList = omTermMapper.selectList(queryWrapper);
        if (CollUtil.isEmpty(sourceList)) {
            return true;
        }
        // 逐条复制为目标版本的新术语：主键置空由数据库重新生成，版本指向目标版本，工作区保持不变
        List<OmTermDO> targetList = sourceList.stream()
                .map(item -> {
                    OmTermDO termDO = BeanUtils.toBean(item, OmTermDO.class);
                    termDO.setId(null);
                    termDO.setVersionId(targetVersionId);
                    termDO.setCreatorId(currentUser.getUserId());
                    termDO.setCreateBy(currentUser.getUser().getNickName());
                    termDO.setCreateTime(new Date());
                    return termDO;
                })
                .collect(Collectors.toList());
        return omTermMapper.insertBatch(targetList);
    }
}
