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

package tech.qiantong.qontology.module.basic.service.file;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.module.basic.controller.admin.file.vo.BasicFilePageReqVO;
import tech.qiantong.qontology.module.basic.controller.admin.file.vo.BasicFileRespVO;
import tech.qiantong.qontology.module.basic.controller.admin.file.vo.BasicFileSaveReqVO;
import tech.qiantong.qontology.module.basic.controller.admin.file.vo.BasicFileTrackReqVO;
import tech.qiantong.qontology.module.basic.dal.dataobject.file.BasicFileDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 模型数据文件Service接口
 *
 * @author qModel
 * @date 2026-08-18
 */
public interface IBasicFileService extends IService<BasicFileDO> {

    /**
     * 获得模型数据文件分页列表
     *
     * @param pageReqVO 分页请求
     * @return 模型数据文件分页列表
     */
    PageResult<BasicFileDO> getModelDataFilePage(BasicFilePageReqVO pageReqVO);

    /**
     * 创建模型数据文件
     *
     * @param createReqVO 模型数据文件信息
     * @return 模型数据文件编号
     */
    Long createModelDataFile(BasicFileSaveReqVO createReqVO);

    /**
     * 更新模型数据文件
     *
     * @param updateReqVO 模型数据文件信息
     */
    int updateModelDataFile(BasicFileSaveReqVO updateReqVO);

    /**
     * 删除模型数据文件
     *
     * @param idList 模型数据文件编号
     */
    int removeModelDataFile(Collection<Long> idList);

    /**
     * 获得模型数据文件详情
     *
     * @param id 模型数据文件编号
     * @return 模型数据文件
     */
    BasicFileDO getModelDataFileById(Long id);

    /**
     * 获得全部模型数据文件列表
     *
     * @return 模型数据文件列表
     */
    List<BasicFileDO> getModelDataFileList();

    /**
     * 获得全部模型数据文件 Map
     *
     * @return 模型数据文件 Map
     */
    Map<Long, BasicFileDO> getModelDataFileMap();


    /**
     * 导入模型数据文件数据
     *
     * @param importExcelList 模型数据文件数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    String importModelDataFile(List<BasicFileRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 获取多少种类型及每种类型下面的总文件数量
     *
     * @return
     */
    List<Map<String, Object>> getFileTypes();

    /**
     * 追踪文件
     *
     * @param documentTrackList
     * @param userId
     * @param userName
     * @return
     */
    Boolean trackCount(List<BasicFileTrackReqVO> documentTrackList, Long userId, String userName);
}
