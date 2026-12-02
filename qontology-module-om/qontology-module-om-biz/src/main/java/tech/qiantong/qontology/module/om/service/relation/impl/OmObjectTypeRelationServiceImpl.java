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

package tech.qiantong.qontology.module.om.service.relation.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.om.api.constraint.ConstraintReferenceGuard;
import tech.qiantong.qontology.module.om.controller.admin.relation.vo.OmObjectTypeRelationPageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.relation.vo.OmObjectTypeRelationSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.object.OmObjectTypeDO;
import tech.qiantong.qontology.module.om.dal.dataobject.omtarget.OmRelationTargetDO;
import tech.qiantong.qontology.module.om.dal.dataobject.relation.OmObjectTypeRelationDO;
import tech.qiantong.qontology.module.om.dal.mapper.object.OmObjectTypeMapper;
import tech.qiantong.qontology.module.om.dal.mapper.relation.OmObjectTypeRelationMapper;
import tech.qiantong.qontology.module.om.listener.OmVectorDocuments;
import tech.qiantong.qontology.module.om.listener.event.OmVectorDeleteEvent;
import tech.qiantong.qontology.module.om.listener.event.OmVectorIndexEvent;
import tech.qiantong.qontology.module.om.service.omtarget.IOmRelationTargetService;
import tech.qiantong.qontology.module.om.service.relation.IOmObjectTypeRelationService;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 对象类型关系 Service 业务层处理
 *
 * @author qOntology
 * @date 2026-10-13
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class OmObjectTypeRelationServiceImpl
    extends ServiceImpl<OmObjectTypeRelationMapper, OmObjectTypeRelationDO>
    implements IOmObjectTypeRelationService {

    @Resource
    private ConstraintReferenceGuard constraintReferenceGuard;

    @Resource
    private OmObjectTypeRelationMapper omObjectTypeRelationMapper;

    @Resource
    private OmObjectTypeMapper objectTypeMapper;

    @Resource
    private IOmRelationTargetService relationTargetService;

    @Resource
    private ApplicationEventPublisher eventPublisher;

    @Resource
    private OmVectorDocuments vectorDocuments;

    @Override
    public PageResult<OmObjectTypeRelationDO> getOmObjectTypeRelationPage(OmObjectTypeRelationPageReqVO request) {
        requireWorkspace(request.getWorkspaceId());
        request.setName(request.getName() == null ? null : request.getName().trim());
        if (request.getVersionId() == null || request.getVersionId() <= 0) {
            throw new ServiceException("请选择项目版本后再查询", 601);
        }
        List<Long> linkedIds = null;
        if (request.getTargetIdList() != null && !request.getTargetIdList().isEmpty()) {
            linkedIds = relationTargetService
                .list(
                    new QueryWrapper<OmRelationTargetDO>()
                        .select("relation_id")
                        .eq("valid_flag", true)
                        .in("target_id", request.getTargetIdList())
                )
                .stream()
                .map(OmRelationTargetDO::getRelationId)
                .distinct()
                .collect(Collectors.toList());
            if (linkedIds.isEmpty()) return PageResult.empty();
        }
        PageResult<OmObjectTypeRelationDO> page = omObjectTypeRelationMapper.selectPageWithLinkedIds(
            request,
            linkedIds
        );
        fillObjectTypeNames(page.getList());
        return page;
    }

    @Override
    public OmObjectTypeRelationDO getOmObjectTypeRelationById(Long id, Long workspaceId) {
        OmObjectTypeRelationDO relation = requireRelation(id, workspaceId);
        fillObjectTypeNames(Collections.singletonList(relation));
        return relation;
    }

    @Override
    public Long createOmObjectTypeRelation(OmObjectTypeRelationSaveReqVO request) {
        request.setId(null);
        OmObjectTypeRelationDO relation = buildRelation(request);
        omObjectTypeRelationMapper.insert(relation);
        relationTargetService.saveTargets(relation, request.getTargetIds());
        eventPublisher.publishEvent(new OmVectorIndexEvent(vectorDocuments.relation(relation)));
        return relation.getId();
    }

    @Override
    public int updateOmObjectTypeRelation(OmObjectTypeRelationSaveReqVO request) {
        OmObjectTypeRelationDO current = requireRelation(request.getId(), request.getWorkspaceId());
        request.setVersionId(current.getVersionId());
        OmObjectTypeRelationDO relation = buildRelation(request);
        relation.setId(current.getId());
        relation.setVersionId(current.getVersionId());
        relation.setValidFlag(current.getValidFlag());
        if (request.getRemark() == null) {
            relation.setRemark(current.getRemark());
        }
        int rows = omObjectTypeRelationMapper.update(
            relation,
            new QueryWrapper<OmObjectTypeRelationDO>()
                .eq("id", current.getId())
                .eq("workspace_id", current.getWorkspaceId())
        );
        relationTargetService.saveTargets(relation, request.getTargetIds());
        if (rows > 0) {
            eventPublisher.publishEvent(new OmVectorIndexEvent(vectorDocuments.relation(relation)));
        }
        return rows;
    }

    @Override
    public int removeOmObjectTypeRelation(Collection<Long> idList, Long workspaceId) {
        if (idList == null || idList.isEmpty() || idList.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ServiceException("请选择需要删除的关系", 601);
        }
        Set<Long> ids = new HashSet<>(idList);
        List<OmObjectTypeRelationDO> relations = omObjectTypeRelationMapper.selectList(
            new QueryWrapper<OmObjectTypeRelationDO>()
                .eq("workspace_id", workspaceId)
                .in("id", ids)
                .last("FOR UPDATE")
        );
        if (relations.size() != ids.size()) {
            throw new ServiceException("部分关系已不存在，请刷新后重试", 601);
        }
        constraintReferenceGuard.checkRelations(ids);
        // 关系定义本身就要求关联建模目标，删除时级联清理其与建模目标的绑定，
        // 不再把“存在绑定”当作拦截条件（否则任何关系都无法删除）；真正的拦截依据是上方被公理/数据规则引用校验。
        relationTargetService.removeByRelations(ids, workspaceId);
        int rows = omObjectTypeRelationMapper.delete(
            new QueryWrapper<OmObjectTypeRelationDO>().eq("workspace_id", workspaceId).in("id", ids)
        );
        if (rows > 0) {
            eventPublisher.publishEvent(new OmVectorDeleteEvent(relations.stream()
                    .map(OmObjectTypeRelationDO::getId)
                    .map(id -> OmVectorDocuments.documentId(OmVectorDocuments.RELATION_ELEMENT_TYPE, id))
                    .toList()));
        }
        return rows;
    }

    @Override
    public Map<Long, String> checkDeletable(Collection<Long> idList, Long workspaceId) {
        Map<Long, String> blocked = new LinkedHashMap<>();
        if (idList == null || idList.isEmpty()) {
            return blocked;
        }
        requireWorkspace(workspaceId);
        for (Long id : idList) {
            if (id == null || id <= 0) {
                continue;
            }
            String reason = relationDeleteBlockReason(id, workspaceId);
            if (reason != null) {
                blocked.put(id, reason);
            }
        }
        return blocked;
    }

    /**
     * 计算对象类型关系不可删除的原因，可删除时返回 null。
     *
     * <p>与 {@link #removeOmObjectTypeRelation} 保持一致的拦截口径：仅当关系不存在或不属于当前工作区、
     * 或被模型公理 / 数据规则引用时不可删；“存在建模目标绑定”不作为拦截条件。</p>
     *
     * @param id 关系编号
     * @param workspaceId 工作区编号
     * @return 不可删除原因；可删除时为 null
     */
    private String relationDeleteBlockReason(Long id, Long workspaceId) {
        Long count = omObjectTypeRelationMapper.selectCount(
            new QueryWrapper<OmObjectTypeRelationDO>().eq("workspace_id", workspaceId).eq("id", id)
        );
        if (count == null || count == 0) {
            return "关系不存在或不属于当前工作区";
        }
        try {
            constraintReferenceGuard.checkRelations(Collections.singleton(id));
        } catch (ServiceException ex) {
            return ex.getMessage();
        }
        return null;
    }

    @Override
    public List<OmObjectTypeDO> getObjectTypeOptions(Long workspaceId, Long versionId) {
        requireWorkspace(workspaceId);
        QueryWrapper<OmObjectTypeDO> query = new QueryWrapper<OmObjectTypeDO>()
            .eq("workspace_id", workspaceId)
            .eq("valid_flag", 1)
            .orderByAsc("order_num", "id");
        if (versionId != null) {
            query.eq("version_id", versionId);
        }
        return objectTypeMapper.selectList(query);
    }

    @Override
    public Map<Long, Long> getOmObjectTypeRelationCounts(Collection<Long> objectTypeIds) {
        Map<Long, Long> counts = new HashMap<>();
        if (objectTypeIds == null || objectTypeIds.isEmpty()) {
            return counts;
        }
        Set<Long> ids = new HashSet<>(objectTypeIds);
        List<OmObjectTypeRelationDO> relations = omObjectTypeRelationMapper.selectList(
            new QueryWrapper<OmObjectTypeRelationDO>()
                .select("start_type_id", "end_type_id")
                .and(query -> query.in("start_type_id", ids).or().in("end_type_id", ids))
        );
        for (OmObjectTypeRelationDO relation : relations) {
            Long start = relation.getStartTypeId();
            Long end = relation.getEndTypeId();
            if (ids.contains(start)) {
                counts.merge(start, 1L, Long::sum);
            }
            if (!Objects.equals(start, end) && ids.contains(end)) {
                counts.merge(end, 1L, Long::sum);
            }
        }
        return counts;
    }

    /**
     * 校验对象关系存在且属于当前工作区
     *
     * @param id 记录 ID
     * @param workspaceId 工作区 ID
     * @return 经校验的业务数据
     */
    private OmObjectTypeRelationDO requireRelation(Long id, Long workspaceId) {
        requireWorkspace(workspaceId);
        if (id == null) {
            throw new ServiceException("关系id不能为空", 601);
        }
        OmObjectTypeRelationDO relation = omObjectTypeRelationMapper.selectOne(
            new QueryWrapper<OmObjectTypeRelationDO>().eq("id", id).eq("workspace_id", workspaceId)
        );
        if (relation == null) {
            throw new ServiceException("关系不存在或不属于当前工作区", 601);
        }
        return relation;
    }

    /**
     * 校验关系配置并构建待保存的对象关系
     *
     * @param request 业务请求参数
     * @return 待保存的对象关系
     */
    private OmObjectTypeRelationDO buildRelation(OmObjectTypeRelationSaveReqVO request) {
        requireWorkspace(request.getWorkspaceId());
        String name = trim(request.getName());
        String description = trim(request.getDescription());
        String reverseName = trim(request.getReverseName());
        if (name.isEmpty() || name.length() > 128) {
            throw new ServiceException("关系名称不能为空，长度不能超过128个字符", 601);
        }
        if (description.length() > 256) {
            throw new ServiceException("关系描述不能超过256个字符", 601);
        }
        if (reverseName.length() > 128) {
            throw new ServiceException("反向名称不能超过128个字符", 601);
        }
        Integer reversible = request.getReversibleFlag();
        if (reversible == null || reversible < 0 || reversible > 1) {
            throw new ServiceException("是否可逆只能为0或1", 601);
        }
        if (reversible == 1 && reverseName.isEmpty()) {
            throw new ServiceException("可逆关系的反向名称不能为空", 601);
        }
        if (reversible == 0) {
            reverseName = "";
        }
        requireType(request.getStartTypeId(), request.getWorkspaceId(), request.getVersionId());
        requireType(request.getEndTypeId(), request.getWorkspaceId(), request.getVersionId());
        QueryWrapper<OmObjectTypeRelationDO> duplicate = new QueryWrapper<OmObjectTypeRelationDO>()
            .eq("version_id", request.getVersionId())
            .eq("start_type_id", request.getStartTypeId())
            .eq("name", name).eq("end_type_id", request.getEndTypeId());
        if (request.getId() != null) duplicate.ne("id", request.getId());
        if (omObjectTypeRelationMapper.selectCount(duplicate) > 0) {
            throw new ServiceException("当前项目版本已存在相同的起始对象类型、关系名称和结束对象类型，请勿重复添加", 601);
        }
        String remark = trim(request.getRemark());
        if (remark.length() > 512) {
            throw new ServiceException("备注不能超过512个字符", 601);
        }
        OmObjectTypeRelationDO relation = OmObjectTypeRelationDO.builder()
            .workspaceId(request.getWorkspaceId())
            .versionId(request.getVersionId())
            .name(name)
            .description(description)
            .startTypeId(request.getStartTypeId())
            .endTypeId(request.getEndTypeId())
            .reversibleFlag(reversible)
            .reverseName(reverseName)
            .build();
        relation.setRemark(remark);
        return relation;
    }

    /**
     * 校验对象类型存在且属于指定工作区和版本
     *
     * @param id 记录 ID
     * @param workspaceId 工作区 ID
     * @param versionId 项目版本 ID
     */
    private void requireType(Long id, Long workspaceId, Long versionId) {
        if (id == null) {
            throw new ServiceException("请选择起点和终点类型", 601);
        }
        OmObjectTypeDO type = objectTypeMapper.selectById(id);
        if (
            type == null ||
            Boolean.FALSE.equals(type.getValidFlag()) ||
            !Objects.equals(type.getWorkspaceId(), workspaceId) ||
            !Objects.equals(type.getVersionId(), versionId)
        ) {
            throw new ServiceException("起点、终点类型必须有效且属于当前项目版本", 601);
        }
    }

    /**
     * 批量补齐关系起点、终点的对象类型名称
     *
     * @param relations 待补齐起终点名称的对象关系列表
     */
    private void fillObjectTypeNames(List<OmObjectTypeRelationDO> relations) {
        Set<Long> ids = new HashSet<>();
        for (OmObjectTypeRelationDO relation : relations) {
            if (relation.getStartTypeId() != null) {
                ids.add(relation.getStartTypeId());
            }
            if (relation.getEndTypeId() != null) {
                ids.add(relation.getEndTypeId());
            }
        }
        if (ids.isEmpty()) {
            return;
        }
        Map<Long, String> names = objectTypeMapper
            .selectList(new QueryWrapper<OmObjectTypeDO>().in("id", ids))
            .stream()
            .filter(type -> type.getName() != null)
            .collect(Collectors.toMap(OmObjectTypeDO::getId, OmObjectTypeDO::getName, (left, right) -> left));
        for (OmObjectTypeRelationDO relation : relations) {
            relation.setStartTypeName(names.get(relation.getStartTypeId()));
            relation.setEndTypeName(names.get(relation.getEndTypeId()));
        }
    }

    /**
     * 校验工作区参数
     *
     * @param id 记录 ID
     */
    private void requireWorkspace(Long id) {
        if (id == null) {
            throw new ServiceException("工作区id不能为空", 601);
        }
    }

    /**
     * 去除文本首尾空白，并将空值转换为空字符串
     *
     * @param value 待处理的文本
     * @return 处理后的文本，原值为 null 时返回空字符串
     */
    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
