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
import tech.qiantong.qontology.module.om.api.service.IProjectRepeatable;
import tech.qiantong.qontology.module.om.api.service.ProjectCopyContext;
import tech.qiantong.qontology.module.om.dal.dataobject.constraint.OmModelAxiomDO;
import tech.qiantong.qontology.module.om.dal.mapper.constraint.OmModelAxiomMapper;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 模型公理项目版本复制服务
 */
@Service
public class OmModelAxiomApiServiceImpl implements IProjectRepeatable {

    @Resource
    private OmModelAxiomMapper omModelAxiomMapper;

    /**
     * 将源版本的模型公理复制到目标版本
     *
     * @param context 项目版本复制上下文，承载源/目标版本、操作用户及跨表ID映射
     * @return 是否复制成功
     */
    @Override
    public Boolean copy(ProjectCopyContext context) {
        Long sourceVersionId = context.getSourceVersionId();
        Long targetVersionId = context.getTargetVersionId();
        LoginUser currentUser = context.getCurrentUser();
        // 按源版本查询，由逻辑删除机制排除已删除记录。
        LambdaQueryWrapper<OmModelAxiomDO> queryWrapper = Wrappers.lambdaQuery(OmModelAxiomDO.class)
                .eq(OmModelAxiomDO::getVersionId, sourceVersionId);
        List<OmModelAxiomDO> sourceList = omModelAxiomMapper.selectList(queryWrapper);
        if (CollUtil.isEmpty(sourceList)) {
            return true;
        }
        // 沿用现有复制约定：重新生成主键，更新版本和创建信息，其余配置原样复制。
        List<OmModelAxiomDO> targetList = sourceList.stream()
                .map(item -> {
                    OmModelAxiomDO target = BeanUtils.toBean(item, OmModelAxiomDO.class);
                    target.setId(null);
                    target.setVersionId(targetVersionId);
                    target.setCreatorId(currentUser.getUserId());
                    target.setCreateBy(currentUser.getUser().getNickName());
                    target.setCreateTime(new Date());
                    return target;
                })
                .collect(Collectors.toList());
        return omModelAxiomMapper.insertBatch(targetList);
    }
}
