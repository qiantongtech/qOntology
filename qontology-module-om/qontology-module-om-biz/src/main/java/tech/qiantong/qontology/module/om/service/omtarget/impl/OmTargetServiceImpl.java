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

package tech.qiantong.qontology.module.om.service.omtarget.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.om.controller.admin.omtarget.vo.OmTargetPageReqVO;
import tech.qiantong.qontology.module.om.controller.admin.omtarget.vo.OmTargetRespVO;
import tech.qiantong.qontology.module.om.controller.admin.omtarget.vo.OmTargetSaveReqVO;
import tech.qiantong.qontology.module.om.dal.dataobject.omtarget.OmObjectTypeTargetDO;
import tech.qiantong.qontology.module.om.dal.dataobject.omtarget.OmRelationTargetDO;
import tech.qiantong.qontology.module.om.dal.dataobject.omtarget.OmTargetDO;
import tech.qiantong.qontology.module.om.dal.mapper.omtarget.OmObjectTypeTargetMapper;
import tech.qiantong.qontology.module.om.dal.mapper.omtarget.OmRelationTargetMapper;
import tech.qiantong.qontology.module.om.dal.mapper.omtarget.OmTargetMapper;
import tech.qiantong.qontology.module.om.enums.AcceptStatusEnum;
import tech.qiantong.qontology.module.om.listener.OmVectorDocuments;
import tech.qiantong.qontology.module.om.listener.event.OmVectorDeleteEvent;
import tech.qiantong.qontology.module.om.listener.event.OmVectorIndexEvent;
import tech.qiantong.qontology.module.om.service.omtarget.IOmTargetService;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 建模目标Service业务层处理
 *
 * @author qOntology
 * @date 2026-10-13
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class OmTargetServiceImpl extends ServiceImpl<OmTargetMapper, OmTargetDO> implements IOmTargetService {

    @Resource
    private OmObjectTypeTargetMapper objectTypeTargetMapper;
    @Resource
    private OmRelationTargetMapper relationTargetMapper;
    @Resource
    private ApplicationEventPublisher eventPublisher;
    @Resource
    private OmVectorDocuments vectorDocuments;

    /**
     * 获得建模目标分页列表
     *
     * @param pageReqVO 分页请求
     * @return 建模目标分页列表
     */
    @Override
    public PageResult<OmTargetRespVO> getOmTargetPage(OmTargetPageReqVO pageReqVO) {
        // 统计
        PageResult<OmTargetDO> resultPage = baseMapper.selectPage(pageReqVO);
        List<OmTargetRespVO> respVOS = convertTargets(resultPage.getList());
        return new PageResult<>(respVOS, resultPage.getTotal());
    }

    /**
     * 转换为建模目标VO
     *
     * @param targets 建模目标
     * @return 建模目标VO
     */
    private List<OmTargetRespVO> convertTargets(List<OmTargetDO> targets) {
        if (targets.isEmpty()) return Collections.emptyList();
        List<Long> ids = targets.stream().map(OmTargetDO::getId).collect(Collectors.toList());
        Map<Long, Long> counts = objectTypeTargetMapper
                .selectList(new QueryWrapper<OmObjectTypeTargetDO>()
                        .in("target_id", ids).eq("valid_flag", true))
                .stream()
                .collect(
                        Collectors.groupingBy(OmObjectTypeTargetDO::getTargetId,
                        Collectors.mapping(OmObjectTypeTargetDO::getObjectTypeId,
                                Collectors.collectingAndThen(Collectors.toSet(), set -> (long) set.size()))));
        Map<Long, Long> relationCounts = relationTargetMapper.selectList(new QueryWrapper<OmRelationTargetDO>()
                        .in("target_id", ids).eq("valid_flag", true).isNotNull("relation_id")).stream()
                .collect(Collectors.groupingBy(OmRelationTargetDO::getTargetId,
                        Collectors.mapping(OmRelationTargetDO::getRelationId,
                                Collectors.collectingAndThen(Collectors.toSet(), set -> (long) set.size()))));
        List<OmTargetRespVO> result = new ArrayList<>();
        for (OmTargetDO target : targets) {
            OmTargetRespVO item = BeanUtils.toBean(target, OmTargetRespVO.class);
            item.setRelatedElementCount(counts.getOrDefault(target.getId(), 0L)
                    + relationCounts.getOrDefault(target.getId(), 0L));
            result.add(item);
        }
        return result;
    }


    /**
     * 创建建模目标
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    @Override
    public Long createOmTarget(OmTargetSaveReqVO createReqVO) {
        OmTargetDO omTarget = BeanUtils.toBean(createReqVO, OmTargetDO.class);
        omTarget.setAcceptStatus(AcceptStatusEnum.WAITING);
        baseMapper.insert(omTarget);
        eventPublisher.publishEvent(new OmVectorIndexEvent(vectorDocuments.target(omTarget)));
        return omTarget.getId();
    }

    /**
     * 更新建模目标
     *
     * @param updateReqVO 更新信息
     * @return 影响行数
     */
    @Override
    public int updateOmTarget(OmTargetSaveReqVO updateReqVO) {
        // 相关校验

        // 更新建模目标
        OmTargetDO updateObj = BeanUtils.toBean(updateReqVO, OmTargetDO.class);
        int rows = baseMapper.updateById(updateObj);
        if (rows > 0) {
            eventPublisher.publishEvent(new OmVectorIndexEvent(vectorDocuments.target(updateObj)));
        }
        return rows;
    }

    /**
     * 删除建模目标
     *
     * <p>已被对象类型或对象类型关系绑定（valid_flag=true）的建模目标不允许删除，
     * 这里只删除未被绑定的部分，作为前端“删除可删部分”交互的服务端兜底。
     *
     * @param idList 编号集合
     * @return 影响行数
     */
    @Override
    public int removeOmTarget(Collection<Long> idList) {
        if (idList == null || idList.isEmpty()) {
            return 0;
        }
        Set<Long> boundIds = getBoundTargetIds(idList);
        List<Long> deletableIds = idList.stream()
                .filter(id -> !boundIds.contains(id))
                .collect(Collectors.toList());
        if (deletableIds.isEmpty()) {
            return 0;
        }
        // 批量删除建模目标
        int rows = baseMapper.deleteByIds(deletableIds);
        if (rows > 0) {
            List<String> documentIds = deletableIds.stream()
                    .map(id -> OmVectorDocuments.documentId(OmVectorDocuments.TARGET_ELEMENT_TYPE, id))
                    .toList();
            eventPublisher.publishEvent(new OmVectorDeleteEvent(documentIds));
        }
        return rows;
    }

    /**
     * 查询给定目标中被对象类型或对象类型关系有效绑定的目标编号。
     *
     * @param idList 待删除的目标编号集合
     * @return 存在绑定的目标编号集合
     */
    private Set<Long> getBoundTargetIds(Collection<Long> idList) {
        Set<Long> boundIds = new HashSet<>();
        objectTypeTargetMapper.selectList(new QueryWrapper<OmObjectTypeTargetDO>()
                        .select("DISTINCT target_id").in("target_id", idList).eq("valid_flag", true))
                .forEach(record -> boundIds.add(record.getTargetId()));
        relationTargetMapper.selectList(new QueryWrapper<OmRelationTargetDO>()
                        .select("DISTINCT target_id").in("target_id", idList)
                        .eq("valid_flag", true).isNotNull("relation_id"))
                .forEach(record -> boundIds.add(record.getTargetId()));
        return boundIds;
    }

    /**
     * 获得建模目标
     *
     * @param id 编号
     * @return 建模目标
     */
    @Override
    public OmTargetRespVO getOmTargetById(Long id) {
        OmTargetDO omTargetDO = baseMapper.selectById(id);
        List<OmTargetRespVO> vos = this.convertTargets(Collections.singletonList(omTargetDO));
        return vos.get(0);
    }

    /**
     * 获得建模目标列表
     *
     * @return 建模目标列表
     */
    @Override
    public List<OmTargetDO> getOmTargetList() {
        return baseMapper.selectList();
    }

    /**
     * 获得建模目标 Map
     *
     * @return 建模目标 Map
     */
    @Override
    public Map<Long, OmTargetDO> getOmTargetMap() {
        List<OmTargetDO> omTargetList = baseMapper.selectList();
        return omTargetList.stream()
                .collect(Collectors.toMap(
                        OmTargetDO::getId,
                        omTargetDO -> omTargetDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }

}
