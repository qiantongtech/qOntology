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

package tech.qiantong.qontology.module.basic.api.file;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.basic.api.dto.file.BasicFileRespDTO;
import tech.qiantong.qontology.module.basic.api.service.file.IBasicFileApiService;
import tech.qiantong.qontology.module.basic.service.file.IBasicFileService;
import java.util.List;

/** 文件管理跨模块 API 实现。 */
@Service
public class BasicFileApiServiceImpl implements IBasicFileApiService {
    @Resource
    private IBasicFileService basicFileService;
    /** 根据文件 ID 批量查询文件元数据。 */
    @Override
    public List<BasicFileRespDTO> getFileListByIds(List<Long> idList) {
        return BeanUtils.toBean(basicFileService.listByIds(idList), BasicFileRespDTO.class);
    }
}
