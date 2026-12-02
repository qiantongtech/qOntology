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

package tech.qiantong.qontology.module.basic.api.service.file;

import java.util.List;
import tech.qiantong.qontology.module.basic.api.dto.file.BasicFileRespDTO;

/**
 * 文件管理跨模块查询接口
 */
public interface IBasicFileApiService {

    /**
     * 根据文件 ID 批量查询文件元数据
     *
     * @param idList 文件 ID 集合
     * @return 文件元数据集合
     */
    List<BasicFileRespDTO> getFileListByIds(List<Long> idList);
}
