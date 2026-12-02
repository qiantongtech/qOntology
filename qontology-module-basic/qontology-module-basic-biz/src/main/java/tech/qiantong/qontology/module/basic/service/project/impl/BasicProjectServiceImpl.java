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

package tech.qiantong.qontology.module.basic.service.project.impl;

import cn.hutool.core.collection.CollUtil;
import tech.qiantong.qontology.core.domain.entity.SysUser;
import tech.qiantong.qontology.module.system.service.ISysUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.Objects;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.transaction.annotation.Isolation;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.domain.model.LoginUser;
import tech.qiantong.qontology.module.basic.dal.dataobject.project.BasicProjectVersionDO;
import tech.qiantong.qontology.module.om.api.export.OntologyExportApi;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.core.domain.entity.SysDictData;
import tech.qiantong.qontology.core.domain.model.LoginUser;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.basic.controller.admin.project.vo.BasicProjectPageReqVO;
import tech.qiantong.qontology.module.basic.controller.admin.project.vo.BasicProjectSaveReqVO;
import tech.qiantong.qontology.module.basic.controller.admin.project.vo.BasicProjectVersionSaveReqVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.project.BasicProjectDO;
import tech.qiantong.qontology.module.basic.dal.dataobject.project.BasicProjectVersionDO;
import tech.qiantong.qontology.module.basic.dal.mapper.project.BasicProjectMapper;
import tech.qiantong.qontology.module.basic.service.project.IBasicProjectService;
import tech.qiantong.qontology.module.basic.service.project.IBasicProjectVersionService;
import tech.qiantong.qontology.module.om.api.export.OntologyExportApi;

/**
 * 项目管理Service业务层处理
 *
 * @author qOntology
 * @date 2026-10-12
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class BasicProjectServiceImpl
    extends ServiceImpl<BasicProjectMapper, BasicProjectDO>
    implements IBasicProjectService {

    /**
     * 命名空间的 W3C URI 格式（RFC 3986 绝对 URI）：
     * 必须以 http/https 开头，主机部分非空，且不含空白及 URI 非法字符
     */
    private static final Pattern NAMESPACE_URI_PATTERN = Pattern.compile(
        "^https?://[^\\s<>\"{}|^\\\\/?#]+(?:/[^\\s<>\"{}|^\\\\]*)?(?:\\?[^\\s<>\"{}|^\\\\#]*)?(?:#[^\\s<>\"{}|^\\\\]*)?$",
        Pattern.CASE_INSENSITIVE);

    @Resource
    private IBasicProjectVersionService projectVersionService;

    @Resource
    private OntologyExportApi ontologyExportApi;

    @Resource
    private ISysUserService sysUserService;

    /**
     * 获项目管理分页列表
     *
     * @param pageReqVO 分页查询
     * @return 项目管理分页列表
     */
    @Override
    public PageResult<BasicProjectDO> getBasicProjectPage(BasicProjectPageReqVO pageReqVO) {
        return baseMapper.selectPage(pageReqVO);
    }

    /**
     * 创建项目管理
     *
     * @param createReqVO 项目管理信息
     * @return 项目管理编号
     */
    @Override
    public Long createBasicProject(BasicProjectSaveReqVO createReqVO, LoginUser currentUser) {
        validateNamespace(createReqVO.getNamespace());
        LambdaQueryWrapper<BasicProjectDO> queryWrapper = Wrappers.lambdaQuery(BasicProjectDO.class)
                .eq(BasicProjectDO::getNamespace, createReqVO.getNamespace());
        if (super.count(queryWrapper) > 0){
            throw new ServiceException("命名空间不能重复");
        }
        BasicProjectDO dictType = BeanUtils.toBean(createReqVO, BasicProjectDO.class);
        applyResponsibleUser(dictType, createReqVO.getResponsibleUserId());
        baseMapper.insert(dictType);
        // 创建完成后需要同时创建版本信息
        BasicProjectVersionSaveReqVO versionReqVO = new BasicProjectVersionSaveReqVO();
        versionReqVO.setProjectId(dictType.getId());
        versionReqVO.setVersion(createReqVO.getCurrentVersion());
        projectVersionService.createBasicProjectVersion(versionReqVO,currentUser);
        return dictType.getId();
    }

    /**
     * 更新项目管理
     *
     * @param updateReqVO 项目管理信息
     * @return 影响行数
     */
    @Override
    public int updateBasicProject(BasicProjectSaveReqVO updateReqVO) {
        // 相关校验
        validateNamespace(updateReqVO.getNamespace());
        LambdaQueryWrapper<BasicProjectDO> queryWrapper = Wrappers.lambdaQuery(BasicProjectDO.class)
                .eq(BasicProjectDO::getNamespace, updateReqVO.getNamespace())
                .ne(BasicProjectDO::getId, updateReqVO.getId());
        if (super.count(queryWrapper) > 0){
            throw new ServiceException("命名空间不能重复");
        }
        // 更新项目管理
        BasicProjectDO updateObj = BeanUtils.toBean(updateReqVO, BasicProjectDO.class);
        // 直接按本次表单设置责任人，未选择时统一清空用户编号、姓名和电话。
        applyResponsibleUser(updateObj, updateReqVO.getResponsibleUserId());
        return baseMapper.updateById(updateObj);
    }

    /** 根据系统用户编号写入责任人和电话快照，拒绝不存在或已删除的用户，避免信任客户端联系信息。 */
    private void applyResponsibleUser(BasicProjectDO project, Long userId) {
        project.setResponsibleUserId(userId);
        project.setResponsiblePersonName(null);
        project.setResponsiblePersonPhone(null);
        if (userId == null) return;
        SysUser user = sysUserService.selectUserById(userId);
        if (user == null || "2".equals(user.getDelFlag())) {
            throw new ServiceException("责任人不存在或已删除，请重新选择");
        }
        project.setResponsiblePersonName(
                user.getNickName() == null || user.getNickName().isBlank() ? user.getUserName() : user.getNickName());
        project.setResponsiblePersonPhone(user.getPhonenumber());
    }

    /**
     * 删除项目管理
     *
     * @param idList 项目管理编号
     * @return 影响行数
     */
    @Override
    public int removeBasicProject(Collection<Long> idList) {
        // 批量删除项目管理
        return baseMapper.deleteByIds(idList);
    }

    /**
     * 根据编号获取项目管理
     *
     * @param id 编号
     * @return 项目管理
     */
    @Override
    public BasicProjectDO getBasicProjectById(Long id) {
        return baseMapper.selectById(id);
    }

    /**
     * 获得项目管理字典
     *
     * @return 项目管理字典
     */
    @Override
    public List<SysDictData> queryProjectDict() {
        List<BasicProjectDO> list = super.list();
        if (CollUtil.isEmpty(list)) {
            return new ArrayList<>(0);
        }
        return list
            .stream()
            .map(item -> {
                SysDictData dictData = new SysDictData();
                dictData.setDictLabel(item.getName());
                dictData.setDictValue(item.getId().toString());
                return dictData;
            })
            .collect(Collectors.toList());
    }

    /**
     * 当前项目可导出的版本
     *
     * @param projectId 项目 ID，用于校验当前工作区内的项目及版本归属
     * @return 可导出的版本选项列表
     */
    @Override
    public List<SysDictData> getOwlExportVersions(Long projectId) {
        requireExportProject(projectId);
        return projectVersionService
            .list(new QueryWrapper<BasicProjectVersionDO>().eq("project_id", projectId).orderByDesc("id"))
            .stream()
            .map(version -> {
                SysDictData option = new SysDictData();
                option.setDictValue(String.valueOf(version.getId()));
                option.setDictLabel(version.getVersion());
                return option;
            })
            .collect(Collectors.toList());
    }

    /**
     * 导出指定项目版本的 OWL 本体文档
     *
     * @param projectId 项目 ID，用于校验当前工作区内的项目及版本归属
     * @param versionId 待导出或查询的项目版本 ID
     * @return UTF-8 编码的本体文档字节数组
     */
    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public byte[] exportOwl(Long projectId, Long versionId) {
        return exportOntology(projectId, versionId, false);
    }

    /**
     * 导出指定项目版本的 Turtle 本体文档
     *
     * @param projectId 项目 ID，用于校验当前工作区内的项目及版本归属
     * @param versionId 待导出或查询的项目版本 ID
     * @return UTF-8 编码的本体文档字节数组
     */
    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public byte[] exportTurtle(Long projectId, Long versionId) {
        return exportOntology(projectId, versionId, true);
    }

    private byte[] exportOntology(Long projectId, Long versionId, boolean turtle) {
        BasicProjectDO project = requireExportProject(projectId);
        if (versionId == null || versionId <= 0) throw new ServiceException("请选择导出版本");
        BasicProjectVersionDO version = projectVersionService.getBasicProjectVersionById(versionId);
        if (version == null || !Objects.equals(version.getProjectId(), projectId)) {
            throw new ServiceException("导出版本不存在或不属于当前项目");
        }
        return turtle
            ? ontologyExportApi.exportTurtle(versionId, project.getNamespace(), project.getName(), version.getVersion())
            : ontologyExportApi.exportOwl(versionId, project.getNamespace(), project.getName(), version.getVersion());
    }

    /**
     * 校验命名空间是否符合 W3C 的 URI 格式
     *
     * @param namespace 命名空间
     */
    private void validateNamespace(String namespace) {
        if (namespace == null || namespace.trim().isEmpty()) {
            throw new ServiceException("命名空间不能为空");
        }
        if (!NAMESPACE_URI_PATTERN.matcher(namespace).matches()) {
            throw new ServiceException("命名空间需符合 W3C 的 URI 格式，例如：https://example.com/ontology#");
        }
    }

    private BasicProjectDO requireExportProject(Long projectId) {
        if (projectId == null || projectId <= 0) throw new ServiceException("项目编号无效");
        BasicProjectDO project = baseMapper.selectById(projectId);
        if (project == null) throw new ServiceException("项目不存在或已删除");
        return project;
    }
}
