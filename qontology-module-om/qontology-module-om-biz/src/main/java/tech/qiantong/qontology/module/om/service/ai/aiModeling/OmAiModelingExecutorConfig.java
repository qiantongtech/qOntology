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

package tech.qiantong.qontology.module.om.service.ai.aiModeling;

import java.util.concurrent.ThreadPoolExecutor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import lombok.RequiredArgsConstructor;
import tech.qiantong.qontology.module.ai.api.modelMarket.AiSystemModelConfigChangedEvent;
import tech.qiantong.qontology.module.ai.api.modelMarket.IAiModelApiService;

/** AI 建模专用执行器，隔离长耗时模型调用与系统公共线程池。 */
@Configuration
@RequiredArgsConstructor
public class OmAiModelingExecutorConfig {

    private final IAiModelApiService modelApiService;
    private final ApplicationContext applicationContext;

    @Bean(name = "aiModelingTaskExecutor")
    public ThreadPoolTaskExecutor aiModelingTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(1);
        // 保留一个消费线程提交位，覆盖上一线程刚退出时的新任务入队竞态。
        executor.setQueueCapacity(1);
        executor.setThreadNamePrefix("ai-modeling-task-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        return executor;
    }

    @Bean(name = "aiModelingStreamExecutor")
    public ThreadPoolTaskExecutor aiModelingStreamExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(modelApiService.getSystemModelConfig().getStreamMaxConcurrency());
        executor.setQueueCapacity(0);
        executor.setThreadNamePrefix("ai-modeling-stream-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(false);
        return executor;
    }

    @TransactionalEventListener
    public void updateStreamConcurrency(AiSystemModelConfigChangedEvent event) {
        applicationContext.getBean("aiModelingStreamExecutor", ThreadPoolTaskExecutor.class)
                .setMaxPoolSize(event.streamMaxConcurrency());
    }
}
