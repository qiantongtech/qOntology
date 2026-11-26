/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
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
