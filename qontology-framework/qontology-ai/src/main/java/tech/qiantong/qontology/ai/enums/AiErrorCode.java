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

package tech.qiantong.qontology.ai.enums;

/**
 * AI 错误码枚举。
 *
 * <p>用于 {@code AiException} 的错误标识，区分配置缺失、供应商不可达、
 * 能力不支持、调用超时等不同故障类型，便于业务模块做差异化处理。
 *
 * @author qontology
 * @date 2026-10-14
 */
public enum AiErrorCode {
    /**
     * 模型配置未找到。
     *
     * <p>当通过 {@code AiModelRef} 指定的配置 ID 在
     * {@link tech.qiantong.qontology.ai.core.spi.AiModelConfigProvider} 中不存在时抛出。
     * 通常意味着 YAML 命名配置缺失或业务模块未注册对应配置。
     */
    MODEL_CONFIG_NOT_FOUND,

    /**
     * AI 供应商未找到。
     *
     * <p>当 {@link tech.qiantong.qontology.ai.core.routing.ProviderRegistry} 按编码或别名
     * 无法解析到任何已注册的 {@link tech.qiantong.qontology.ai.core.spi.AiProviderAdapter} 时抛出。
     */
    PROVIDER_NOT_FOUND,

    /**
     * 供应商不支持该 AI 能力。
     *
     * <p>当供应商适配器声明的能力集合不包含请求所需能力（如向仅支持对话的供应商请求嵌入）时抛出，
     * 见 {@link tech.qiantong.qontology.ai.core.spi.AiProviderAdapter} 的默认方法实现。
     */
    CAPABILITY_NOT_SUPPORTED,

    /**
     * 请求参数无效。
     *
     * <p>用于请求阶段的参数校验失败，例如模型名、消息列表、温度等关键参数为空或非法，
     * 见 {@link tech.qiantong.qontology.ai.provider.support.SpringAiProviderSupport} 中的校验逻辑。
     */
    INVALID_REQUEST,

    /**
     * AI 调用超时。
     *
     * <p>由 {@link tech.qiantong.qontology.ai.runtime.governance.GovernedInvocationExecutor} 在
     * 单次调用超过 {@code qontology.ai.timeout} 时抛出，属于可重试错误。
     */
    INVOCATION_TIMEOUT,

    /**
     * 供应商调用失败。
     *
     * <p>底层供应商 SDK 抛出异常或返回错误响应时使用，封装原始异常信息以便排查。
     * 通常发生在重试耗尽后的最终失败路径。
     */
    PROVIDER_ERROR,

    /**
     * 向量存储操作失败。
     *
     * <p>用于知识库索引、检索、删除等操作与底层向量数据库交互失败的场景，
     * 例如 Weaviate 连接异常或写入冲突。
     */
    VECTOR_STORE_ERROR,

    /** 模型输入超过供应商支持的上下文预算。 */
    CONTEXT_LIMIT_EXCEEDED,

    /** 供应商因请求、鉴权、余额或服务配置拒绝请求。 */
    PROVIDER_REQUEST_REJECTED,

    /** 模型服务限制了请求频率。 */
    PROVIDER_RATE_LIMITED,

    /** 模型服务或上游网关暂时不可用。 */
    PROVIDER_UNAVAILABLE,

    /** 访问模型服务时发生连接或传输错误。 */
    INVOCATION_CONNECTION_ERROR,

    /** 模型调用执行资源繁忙。 */
    INVOCATION_BUSY,

    /** 模型调用被中断。 */
    INVOCATION_INTERRUPTED,

    /** 模型未返回有效结果，或响应无法解码。 */
    INVALID_MODEL_RESPONSE,

    /** 应用在处理模型流式结果时失败。 */
    RESULT_PROCESSING_ERROR,

    /** 系统执行模型调用时发生未分类的异常。 */
    INVOCATION_FAILED
}
