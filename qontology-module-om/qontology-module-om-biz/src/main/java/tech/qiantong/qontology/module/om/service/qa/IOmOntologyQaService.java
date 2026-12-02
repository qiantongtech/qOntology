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

package tech.qiantong.qontology.module.om.service.qa;

import reactor.core.publisher.Flux;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaAskReqVO;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaStreamEventVO;

/** 本体知识问答服务。 */
public interface IOmOntologyQaService {

    /**
     * 按语义抽取、双路召回、查询生成、图执行和结果汇总执行问答。
     *
     * @param request 问题及项目版本范围
     * @return 持续输出的 SSE 事件流
     */
    Flux<OmQaStreamEventVO> ask(OmQaAskReqVO request);
}
