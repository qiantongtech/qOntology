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

package tech.qiantong.qontology.module.om.service.qa.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import tech.qiantong.qontology.ai.api.chat.AiChatChunk;
import tech.qiantong.qontology.ai.api.chat.AiChatMessage;
import tech.qiantong.qontology.ai.api.chat.AiChatRequest;
import tech.qiantong.qontology.ai.api.chat.AiChatResponse;
import tech.qiantong.qontology.ai.api.chat.AiChatService;
import tech.qiantong.qontology.ai.api.model.AiModelRef;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.module.ai.api.modelMarket.IAiModelApiService;
import tech.qiantong.qontology.module.om.service.qa.OmQaVectorReindexService;
import tech.qiantong.qontology.module.basic.dal.dataobject.project.BasicProjectVersionDO;
import tech.qiantong.qontology.module.basic.service.project.IBasicProjectVersionService;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaAnswerRespVO;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaExecutionStepVO;
import tech.qiantong.qontology.module.om.service.qa.OmQaIntentRouter;
import tech.qiantong.qontology.module.om.service.qa.OmQaCatalog;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaAskReqVO;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaSourceRespVO;
import tech.qiantong.qontology.module.om.controller.admin.qa.vo.OmQaStreamEventVO;
import tech.qiantong.qontology.module.om.dal.dataobject.qa.OmQaMessageDO;
import tech.qiantong.qontology.module.om.service.qa.IOmOntologyQaService;
import tech.qiantong.qontology.module.om.service.qa.IOmQaSessionService;
import tech.qiantong.qontology.module.om.service.qa.OmQaContext;
import tech.qiantong.qontology.module.om.service.qa.OmQaCypherService;
import tech.qiantong.qontology.module.om.service.qa.OmQaGeneratedQuery;
import tech.qiantong.qontology.module.om.service.qa.OmQaGraphExecutor;
import tech.qiantong.qontology.module.om.service.qa.OmQaRetriever;
import tech.qiantong.qontology.module.om.service.qa.OmQaSemantic;
import tech.qiantong.qontology.module.om.util.OmPromptLoader;

/** 根据问题所需的证据来源分流，并通过 SSE 返回实际执行步骤。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OmOntologyQaServiceImpl implements IOmOntologyQaService {

    private static final String ANSWER_INSTANCE = "INSTANCE";
    private static final String ANSWER_ONTOLOGY_SCHEMA = "ONTOLOGY_SCHEMA";

    private final AiChatService chatService;
    private final IAiModelApiService modelApiService;
    private final OmQaVectorReindexService vectorReindexService;
    private final IBasicProjectVersionService projectVersionService;
    private final OmQaRetriever retriever;
    private final OmQaCypherService cypherService;
    private final OmQaGraphExecutor graphExecutor;
    private final IOmQaSessionService sessionService;
    private final OmQaIntentRouter intentRouter;
    private final OmPromptLoader promptLoader;
    private final OmQaCatalog definitionCatalog;

    /**
     * 创建问答事件流，阻塞式模型、向量和图查询均调度到弹性线程池。
     *
     * @param request 问题及项目版本范围
     * @return SSE 业务事件流
     */
    @Override
    public Flux<OmQaStreamEventVO> ask(OmQaAskReqVO request) {
        return Flux.<OmQaStreamEventVO>create(sink -> Schedulers.boundedElastic()
                .schedule(() -> run(request, sink))).subscribeOn(Schedulers.boundedElastic());
    }

    /** 校验项目版本后分流，统一处理 SSE 错误和会话持久化。 */
    private void run(OmQaAskReqVO request, FluxSink<OmQaStreamEventVO> sink) {
        long started = System.currentTimeMillis();
        QaRecorder recorder = new QaRecorder();
        sink.onDispose(recorder::markCancelled);
        try {
            BasicProjectVersionDO version = requireVersion(request);
            if (request.getUserId() != null) {
                recorder.sessionId = sessionService.resolveSessionAndSaveQuestion(request.getSessionId(),
                        request.getUserId(), request.getWorkspaceId(), request.getProjectId(),
                        request.getVersionId(), request.getQuestion());
            }
            emitStage(sink, recorder, stage("intent", "running", "正在识别问题意图", null));
            var catalog = OmQaIntentRouter.catalogRoute(request.getQuestion());
            AiModelRef chatModel = catalog == null ? modelApiService.getDefaultChatModelRef() : null;
            var decision = catalog == null ? executeModelTask(
                    () -> intentRouter.route(request.getQuestion(), version.getId(), chatModel), recorder)
                    : new OmQaIntentRouter.Decision(catalog, "");
            var route = decision.route();
            String intent = switch (route) {
                case GENERAL_CHAT -> "已识别为普通对话";
                case KNOWLEDGE_QA -> "依据当前版本的本体定义回答";
                case INSTANCE_QUERY -> "需要查询图谱实例";
                case HYBRID_QA -> "需要结合本体定义和图谱实例回答";
                default -> "查询当前版本的" + route.catalogName() + "清单";
            };
            emitStage(sink, recorder, stage("intent", "completed", intent, null));
            if (route == OmQaIntentRouter.Route.GENERAL_CHAT) {
                replyGeneral(decision.answer(), sink, recorder, started);
                return;
            }
            emitStage(sink, recorder, stage("1", "running", "正在接收问题", null));
            emitStage(sink, recorder, stage("1", "completed", "已确定项目版本 " + version.getVersion(), null));

            if (!route.catalogName().isEmpty()) {
                replyCatalog(version, route, request.getQuestion(), sink, recorder, started);
                return;
            }
            if (vectorReindexService.isRebuilding() || !modelApiService.isDefaultEmbeddingIndexReady()) {
                throw new ServiceException("向量索引尚未按当前模型完成重建，请稍后重试问答", 601);
            }
            AiModelRef embeddingModel = modelApiService.getDefaultEmbeddingModelRef();

            emitStage(sink, recorder, stage("2", "running", "正在抽取语义概念", null));
            OmQaSemantic semantic = extractSemantic(request.getQuestion(), recorder, chatModel);
            emitStage(sink, recorder, stage("2", "completed", "语义概念抽取完成", semantic));

            emitStage(sink, recorder, stage("3", "running", "正在进行本体双路召回", null));
            OmQaContext context = retriever.retrieve(version, semantic, request.getQuestion(), embeddingModel);
            emitStage(sink, recorder, stage("3", "completed", recallMessage(context), context));

            OmQaGeneratedQuery query = null;
            List<Map<String, Object>> rows = List.of();
            if (route.needsGraph()) {
                emitStage(sink, recorder, stage("4", "running", "正在生成并执行 Neo4j 查询", null));
                QueryExecution execution = generateAndExecute(request.getQuestion(), semantic, context,
                        version.getProjectId(), version.getId(), sink, recorder, chatModel);
                if (execution == null || sink.isCancelled()) return;
                query = execution.query();
                rows = execution.rows();
            }
            String answerLevel = rows.isEmpty() ? ANSWER_ONTOLOGY_SCHEMA : ANSWER_INSTANCE;
            Map<String, Object> schemaReasoning = rows.isEmpty() ? buildSchemaReasoning(context) : Map.of();
            if (route.needsGraph() && !schemaReasoning.isEmpty()) {
                emitStage(sink, recorder, stage("5", "warning", "图谱未命中实例数据，正在基于本体模式推理", schemaReasoning));
            }

            emitStage(sink, recorder, stage("6", "running",
                    rows.isEmpty() ? "正在汇总本体定义" : "正在汇总图谱结果", null));
            StringBuilder answer = new StringBuilder();
            summarize(request.getQuestion(), semantic, context, query, rows, schemaReasoning, answerLevel, route,
                    chunk -> appendDelta(sink, answer, chunk, recorder), recorder, chatModel);
            if (answer.toString().isBlank()) {
                throw new ServiceException("大模型未返回回答内容", 601);
            }
            OmQaAnswerRespVO finalAnswer = buildAnswer(answer.toString(), context, query, rows, answerLevel);
            emitStage(sink, recorder, stage("6", "completed", "已依据检索证据生成回答", null));
            finishAnswer(finalAnswer, sink, recorder, started);
            log.info("ontology_qa {}", JSON.toJSONString(Map.of(
                    "projectId", version.getProjectId(), "versionId", version.getId(),
                    "durationMs", System.currentTimeMillis() - started,
                    "rowCount", rows.size(), "question", request.getQuestion(),
                    "route", route.name())));
        } catch (Exception exception) {
            boolean cancelled = sink.isCancelled();
            if (cancelled || exception instanceof CancellationException) {
                log.debug("ontology_qa cancelled, projectId={}, versionId={}", request.getProjectId(),
                        request.getVersionId(), exception);
            } else {
                log.error("ontology_qa failed, projectId={}, versionId={}", request.getProjectId(),
                        request.getVersionId(), exception);
            }
            if (!cancelled) {
                String failure = exception instanceof ServiceException serviceException
                        ? serviceException.getMessage() : "问答服务暂时不可用，请稍后重试";
                recorder.finishRunning("failed", failure);
                emit(sink, OmQaStreamEventVO.of("trace", null, "failed", failure,
                        Map.of("executionSteps", recorder.snapshot(), "durationMs", recorder.elapsed())));
                String content = recorder.partial.isBlank() ? failure
                        : recorder.partial + "\n\n" + failure;
                try {
                    recorder.save("assistant", content, OmQaMessageDO.STATUS_INCOMPLETE, null, null,
                            System.currentTimeMillis() - started);
                } catch (Exception persistException) {
                    exception.addSuppressed(persistException);
                    log.error("qa_persist failed, sessionId={}, role=assistant", recorder.sessionId,
                            persistException);
                }
                sink.next(OmQaStreamEventVO.error(failure));
                sink.complete();
            }
            if (cancelled) {
                recorder.markCancelled();
            }
        } finally {
            recorder.finishIncomplete();
        }
    }

    /** 直接返回意图识别调用已经生成的简短回答。 */
    private void replyGeneral(String answer, FluxSink<OmQaStreamEventVO> sink, QaRecorder recorder, long started) {
        appendDelta(sink, new StringBuilder(), answer, recorder);
        OmQaAnswerRespVO response = new OmQaAnswerRespVO();
        response.setAnswer(answer);
        response.setAnswerLevel("GENERAL_CHAT");
        response.setEntities(List.of());
        response.setSources(List.of());
        response.setSteps(List.of("识别意图并生成回答"));
        response.setSessionId(recorder.sessionId);
        response.setExecutionSteps(recorder.snapshot());
        response.setDurationMs(System.currentTimeMillis() - started);
        recorder.save("assistant", response.getAnswer(), OmQaMessageDO.STATUS_OK, "chat",
                response, response.getDurationMs());
        emit(sink, OmQaStreamEventVO.of("done", "chat", "completed", "回答完成", response));
        sink.complete();
    }

    /** 清单类问题使用完整的版本定义，无需向量、图谱实例或模型补全。 */
    private void replyCatalog(BasicProjectVersionDO version, OmQaIntentRouter.Route route, String question,
                              FluxSink<OmQaStreamEventVO> sink, QaRecorder recorder, long started) {
        String label = route.catalogName();
        emitStage(sink, recorder, stage("3", "running", "正在读取" + label + "定义", null));
        List<OmQaCatalog.Section> sections = definitionCatalog.read(version.getId(), route);
        String summary = sections.stream().map(section -> section.label() + " " + section.names().size() + " 项")
                .collect(Collectors.joining("，"));
        emitStage(sink, recorder, stage("3", "completed", summary, null));
        emitStage(sink, recorder, stage("6", "running", "正在整理本体定义", null));
        boolean count = question.matches("(?s).*(多少|几个|几种|数量|总数).*")
                && !question.matches("(?s).*(哪些|列出|清单|列表).*");
        String answer = sections.stream().map(section -> section.sentence(count)).collect(Collectors.joining("\n\n"));
        if (route == OmQaIntentRouter.Route.OBJECT_TYPES && question.contains("实体类型")) {
            answer = answer.replaceFirst("对象类型", "实体类型");
        }
        appendDelta(sink, new StringBuilder(), answer, recorder);
        OmQaAnswerRespVO response = new OmQaAnswerRespVO();
        response.setAnswer(answer);
        response.setAnswerLevel(ANSWER_ONTOLOGY_SCHEMA);
        response.setEntities(List.of());
        response.setSources(sections.stream().map(section -> {
            OmQaSourceRespVO source = new OmQaSourceRespVO();
            source.setType("ONTOLOGY_SCHEMA");
            source.setTitle(section.label() + "定义");
            source.setDetail("版本 " + version.getVersion() + "，共 " + section.names().size() + " 项");
            return source;
        }).toList());
        emitStage(sink, recorder, stage("6", "completed", "已依据当前版本定义生成回答", null));
        finishAnswer(response, sink, recorder, started);
    }

    private void finishAnswer(OmQaAnswerRespVO response, FluxSink<OmQaStreamEventVO> sink,
                              QaRecorder recorder, long started) {
        response.setSessionId(recorder.sessionId);
        response.setExecutionSteps(recorder.snapshot());
        response.setSteps(response.getExecutionSteps().stream().map(OmQaExecutionStepVO::getTitle).toList());
        response.setDurationMs(System.currentTimeMillis() - started);
        recorder.save("assistant", response.getAnswer(), OmQaMessageDO.STATUS_OK, "6", response, response.getDurationMs());
        emit(sink, OmQaStreamEventVO.of("done", "6", "completed", "回答完成", response));
        sink.complete();
    }

    /** 校验项目版本归属，防止跨项目检索。 */
    private BasicProjectVersionDO requireVersion(OmQaAskReqVO request) {
        BasicProjectVersionDO version = projectVersionService.getBasicProjectVersionById(request.getVersionId());
        if (version == null || !request.getProjectId().equals(version.getProjectId())) {
            throw new ServiceException("项目版本不存在或不属于当前项目", 601);
        }
        return version;
    }

    /** 调用大模型抽取语义并解析 JSON。 */
    private OmQaSemantic extractSemantic(String question, QaRecorder recorder, AiModelRef model) {
        var config = modelApiService.getSystemModelConfig();
        AiChatRequest request = new AiChatRequest(model,
                List.of(AiChatMessage.system(promptLoader.load("qa/semantic-extraction.md")),
                        AiChatMessage.user(question)),
                config.getSemanticTemperature(), config.getSemanticMaxTokens(),
                Map.of("enable_thinking", config.getEnableThinking(),
                        "response_format", Map.of("type", "json_object")));
        AiChatResponse response = executeModelTask(() -> chatService.chat(request), recorder);
        JSONObject json = parseJson(response.content(), "语义抽取");
        JSONArray concepts = json.getJSONArray("concepts");
        JSONArray mentions = json.getJSONArray("mentions");
        return new OmQaSemantic(concepts == null ? List.of() : concepts.toJavaList(String.class),
                mentions == null ? List.of() : mentions.toJavaList(String.class), json.getString("intent"));
    }

    /** 生成查询，并在校验或执行失败时修复重试一次。 */
    private QueryExecution generateAndExecute(String question, OmQaSemantic semantic, OmQaContext context,
                                              Long projectId, Long versionId, FluxSink<OmQaStreamEventVO> sink,
                                              QaRecorder recorder, AiModelRef model) {
        String feedback = "";
        for (int attempt = 1; attempt <= 2; attempt++) {
            if (sink.isCancelled()) {
                return null;
            }
            OmQaGeneratedQuery candidate;
            String currentFeedback = feedback;
            try {
                candidate = executeModelTask(
                        () -> cypherService.generate(question, semantic, context, currentFeedback, model), recorder);
            } catch (Exception exception) {
                if (attempt == 2 || isModelTimeout(exception)) {
                    throw new ServiceException(exception.getMessage(), 601);
                }
                feedback = exception.getMessage();
                emitStage(sink, recorder, stage("4", "warning", "查询校验未通过，正在修复", feedback));
                continue;
            }
            emitStage(sink, recorder, stage("4", "completed", "Neo4j 查询已生成并通过安全校验", candidate));
            emitStage(sink, recorder, stage("5", "running", "正在执行图谱查询", null));
            try {
                List<Map<String, Object>> rows = graphExecutor.execute(candidate.cypher(), projectId, versionId);
                emitStage(sink, recorder, stage("5", "completed", "图谱查询完成，共 " + rows.size() + " 条结果",
                        Map.of("rowCount", rows.size(), "rows", rows)));
                return new QueryExecution(candidate, rows);
            } catch (Exception exception) {
                if (attempt == 2) {
                    throw new ServiceException("Neo4j 查询执行失败，请检查图谱映射后重试", 601);
                }
                feedback = exception.getClass().getSimpleName() + ": " + exception.getMessage();
                emitStage(sink, recorder, stage("5", "warning", "图谱查询执行失败，正在修复查询", feedback));
            }
        }
        throw new ServiceException("Neo4j 查询生成失败", 601);
    }

    /** 调用大模型流式汇总图结果或本体模式推理证据。 */
    private void summarize(String question, OmQaSemantic semantic, OmQaContext context,
                           OmQaGeneratedQuery query, List<Map<String, Object>> rows,
                           Map<String, Object> schemaReasoning, String answerLevel, OmQaIntentRouter.Route route,
                           java.util.function.Consumer<String> consumer, QaRecorder recorder, AiModelRef model) {
        Map<String, Object> evidenceMap = new LinkedHashMap<>();
        evidenceMap.put("question", question);
        evidenceMap.put("route", route.name());
        evidenceMap.put("semantic", semantic);
        evidenceMap.put("ontologyContext", context);
        evidenceMap.put("answerLevel", answerLevel);
        if (query != null) {
            evidenceMap.put("cypher", query.cypher());
            evidenceMap.put("queryExplanation", query.explanation());
        }
        evidenceMap.put("graphResults", rows);
        if (!schemaReasoning.isEmpty()) {
            evidenceMap.put("ontologySchemaReasoning", schemaReasoning);
        }
        String evidence = JSON.toJSONString(evidenceMap);
        var config = modelApiService.getSystemModelConfig();
        int evidenceLimit = config.getInputMaxChars();
        if (evidence.length() > evidenceLimit) {
            evidence = evidence.substring(0, evidenceLimit) + "\n[证据已截断]";
        }
        AiChatRequest request = new AiChatRequest(model,
                List.of(AiChatMessage.system(promptLoader.load("qa/answer-summary.md")),
                        AiChatMessage.user(evidence)),
                config.getSummaryTemperature(), config.getSummaryMaxTokens(),
                Map.of("enable_thinking", config.getEnableThinking()));
        executeModelTask(() -> {
            chatService.stream(request, chunk -> {
                if (chunk.content() != null && !chunk.content().isBlank()) {
                    consumer.accept(chunk.content());
                }
            });
            return null;
        }, recorder);
    }

    /** 增量输出回答文本，并同步记录已输出内容用于中断落库。 */
    private void appendDelta(FluxSink<OmQaStreamEventVO> sink, StringBuilder answer, String delta,
                             QaRecorder recorder) {
        if (sink.isCancelled()) {
            throw new CancellationException();
        }
        answer.append(delta);
        recorder.partial = answer.toString();
        emit(sink, OmQaStreamEventVO.of("delta", "6", "running", null, Map.of("content", delta)));
    }

    /** 组装最终回答、来源、证据级别和可审计 Cypher。 */
    private OmQaAnswerRespVO buildAnswer(String answer, OmQaContext context, OmQaGeneratedQuery query,
                                         List<Map<String, Object>> rows, String answerLevel) {
        OmQaAnswerRespVO response = new OmQaAnswerRespVO();
        response.setAnswer(answer);
        response.setAnswerLevel(answerLevel);
        response.setCypher(ANSWER_ONTOLOGY_SCHEMA.equals(answerLevel) ? null : query.cypher());
        response.setEntities(entities(rows));
        response.setConfidence(confidence(context, rows, answerLevel));
        response.setSources(sources(context));
        return response;
    }

    /** 从图结果提取可展示的实体名称。 */
    private List<String> entities(List<Map<String, Object>> rows) {
        Set<String> names = new LinkedHashSet<>();
        collectNames(rows, names, 0);
        return names.stream().limit(20).toList();
    }

    /** 递归提取常见名称字段。 */
    private void collectNames(Object value, Set<String> names, int depth) {
        if (value == null || depth > 4 || names.size() >= 20) {
            return;
        }
        if (value instanceof Map<?, ?> map) {
            map.forEach((key, item) -> {
                if (Set.of("name", "source", "target", "related", "entity").contains(String.valueOf(key))
                        && item instanceof String text && !text.isBlank()) {
                    names.add(text);
                } else {
                    collectNames(item, names, depth + 1);
                }
            });
        } else if (value instanceof Iterable<?> values) {
            values.forEach(item -> collectNames(item, names, depth + 1));
        }
    }

    /** 依据向量最高相似度、图结果和证据级别计算展示置信度。 */
    private int confidence(OmQaContext context, List<Map<String, Object>> rows, String answerLevel) {
        double score = context.directScore() > 0 ? context.directScore()
                : context.targetBridged() ? 0.6 : 0.3;
        if (!rows.isEmpty()) {
            return (int) Math.round(score * 100);
        }
        if (ANSWER_ONTOLOGY_SCHEMA.equals(answerLevel)) {
            return (int) Math.round(score * 40);
        }
        return 0;
    }

    /** 将召回元素转换为前端来源列表。 */
    private List<OmQaSourceRespVO> sources(OmQaContext context) {
        List<OmQaSourceRespVO> sources = new ArrayList<>();
        List<OmQaContext.Element> elements = new ArrayList<>(context.objectTypes());
        elements.addAll(context.relations());
        elements.stream().limit(6).forEach(element -> {
            OmQaSourceRespVO source = new OmQaSourceRespVO();
            source.setType(element.source());
            source.setTitle(element.name());
            source.setDetail(java.util.stream.Stream.of(element.domain(), element.range(), element.description())
                    .filter(value -> value != null && !value.isBlank()).distinct()
                    .collect(Collectors.joining("；")));
            sources.add(source);
        });
        return sources;
    }

    /** 图查询为空时，从已召回本体上下文构造受限的模式推理证据。 */
    private Map<String, Object> buildSchemaReasoning(OmQaContext context) {
        List<OmQaContext.Element> seeds = context.objectTypes().stream()
                .filter(element -> !"HIERARCHY".equals(element.source())).toList();
        if (seeds.isEmpty()) {
            seeds = context.objectTypes();
        }
        Set<String> seedNames = elementNames(seeds);
        List<OmQaContext.Element> relations = context.relations().stream()
                .filter(relation -> !"HIERARCHY".equals(relation.source())
                        || seedNames.contains(relation.domain()) || seedNames.contains(relation.range()))
                .toList();
        if (relations.isEmpty()) {
            relations = context.relations();
        }
        Set<String> relevantTypeNames = new LinkedHashSet<>(seedNames);
        relations.forEach(relation -> {
            relevantTypeNames.add(relation.domain());
            relevantTypeNames.add(relation.range());
        });
        relevantTypeNames.remove("");
        List<OmQaContext.Element> neighborTypes = context.objectTypes().stream()
                .filter(type -> relevantTypeNames.contains(type.name())).toList();
        List<OmQaContext.Element> attributes = context.attributes().stream()
                .filter(attribute -> relevantTypeNames.contains(attribute.domain())).toList();
        Map<String, Object> reasoning = new LinkedHashMap<>();
        reasoning.put("seedObjectTypes", schemaElements(seeds));
        reasoning.put("relatedRelations", schemaElements(relations));
        reasoning.put("neighborObjectTypes", schemaElements(neighborTypes));
        reasoning.put("attributes", schemaElements(attributes));
        reasoning.put("competencyQuestions", schemaElements(context.targets()));
        return reasoning;
    }

    /** 转换模式推理元素，限制单类证据数量。 */
    private List<Map<String, Object>> schemaElements(List<OmQaContext.Element> elements) {
        return elements.stream().limit(30).map(element -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", element.name());
            item.put("description", element.description());
            item.put("parentPath", element.parentPath());
            if (element.domain() != null && !element.domain().isBlank()) {
                item.put("domain", element.domain());
            }
            if (element.range() != null && !element.range().isBlank()) {
                item.put("range", element.range());
            }
            item.put("source", element.source());
            return item;
        }).toList();
    }

    /** 提取非空元素名称。 */
    private Set<String> elementNames(List<OmQaContext.Element> elements) {
        return elements.stream().map(OmQaContext.Element::name)
                .filter(name -> name != null && !name.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /** 在独立线程执行阻塞式模型调用，支持超时和 SSE 断开取消。 */
    private <T> T executeModelTask(Callable<T> task, QaRecorder recorder) {
        if (recorder.cancelled) {
            throw new CancellationException();
        }
        CompletableFuture<T> future = Mono.fromCallable(task)
                .subscribeOn(Schedulers.boundedElastic())
                .toFuture();
        recorder.activeCall = future;
        if (recorder.cancelled) {
            future.cancel(true);
            recorder.activeCall = null;
            throw new CancellationException();
        }
        try {
            return future.get(modelApiService.getSystemModelConfig().getModelTimeoutSeconds() * 1000, TimeUnit.MILLISECONDS);
        } catch (TimeoutException exception) {
            future.cancel(true);
            throw new ServiceException("模型调用超时，请稍后重试", 602);
        } catch (CancellationException exception) {
            throw exception;
        } catch (InterruptedException exception) {
            future.cancel(true);
            Thread.currentThread().interrupt();
            throw new ServiceException("问答已中断", 601);
        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new ServiceException("模型调用失败，请稍后重试", 601);
        } finally {
            recorder.activeCall = null;
        }
    }

    /** 模型超时不进入查询修复重试，避免重复等待。 */
    private boolean isModelTimeout(Throwable throwable) {
        return throwable instanceof ServiceException serviceException
                && Integer.valueOf(602).equals(serviceException.getCode());
    }

    /** 创建阶段事件。 */
    private OmQaStreamEventVO stage(String stage, String status, String message, Object data) {
        return OmQaStreamEventVO.of("stage", stage, status, message, data);
    }

    /** 将阶段更新转换为可展示的处理结果，供前端折叠展示和历史回放。 */
    private void emitStage(FluxSink<OmQaStreamEventVO> sink, QaRecorder recorder, OmQaStreamEventVO event) {
        OmQaExecutionStepVO step = recorder.recordStage(event);
        emit(sink, OmQaStreamEventVO.of("stage", event.getStage(), event.getStatus(), event.getMessage(), step));
    }

    private String stageTitle(String id) {
        return switch (id) {
            case "intent" -> "识别问题意图";
            case "1" -> "确定项目版本";
            case "2" -> "抽取语义概念";
            case "3" -> "检索本体知识";
            case "4" -> "生成并校验查询";
            case "5" -> "查询图谱数据";
            default -> "生成回答";
        };
    }

    private List<String> stageDetails(OmQaStreamEventVO event) {
        Object data = event.getData();
        if (data instanceof OmQaSemantic semantic) {
            return List.of("概念：" + String.join("、", semantic.concepts()),
                    "实体提及：" + String.join("、", semantic.mentions()), "查询意图：" + semantic.intent());
        }
        if (data instanceof OmQaContext context) {
            return List.of("对象类型：" + String.join("、", elementNames(context.objectTypes())),
                    "属性：" + String.join("、", elementNames(context.attributes())),
                    "关系：" + String.join("、", elementNames(context.relations())),
                    "建模目标：" + String.join("；", elementNames(context.targets())));
        }
        if (data instanceof OmQaGeneratedQuery query) {
            return List.of(query.explanation().isBlank() ? "已通过只读查询安全校验" : query.explanation(),
                    "查询语句：" + query.cypher());
        }
        if (data instanceof Map<?, ?> map && map.get("rowCount") != null) {
            List<String> details = new ArrayList<>();
            details.add("返回记录数：" + map.get("rowCount"));
            if (map.get("rows") instanceof List<?> rows) {
                rows.stream().limit(5).forEach(row -> details.add(JSON.toJSONString(row)));
            }
            return details;
        }
        if ("5".equals(event.getStage()) && "warning".equals(event.getStatus())) {
            return List.of("未命中实例记录，将依据已召回的对象类型、属性和关系定义生成回答。");
        }
        return List.of();
    }

    /** 召回结果提示。 */
    private String recallMessage(OmQaContext context) {
        int count = context.objectTypes().size() + context.attributes().size() + context.relations().size();
        return "召回 " + count + " 个本体元素"
                + (context.targetBridged() ? "，建模目标桥接已命中" : "，未命中建模目标桥接");
    }

    /** 安全发送事件。 */
    private void emit(FluxSink<OmQaStreamEventVO> sink, OmQaStreamEventVO event) {
        if (!sink.isCancelled()) {
            sink.next(event);
        }
    }

    /** 解析模型 JSON，兼容代码围栏。 */
    private JSONObject parseJson(String content, String step) {
        if (content == null || content.isBlank()) {
            throw new ServiceException(step + "未返回有效 JSON", 601);
        }
        String value = content.trim();
        if (value.startsWith("```")) {
            int firstLine = value.indexOf('\n');
            value = firstLine < 0 ? "" : value.substring(firstLine + 1);
            if (value.endsWith("```")) {
                value = value.substring(0, value.length() - 3);
            }
        }
        try {
            return JSON.parseObject(value.trim());
        } catch (RuntimeException exception) {
            throw new ServiceException(step + "返回的 JSON 格式无效", 601);
        }
    }

    /** 查询及其执行结果。 */
    private record QueryExecution(OmQaGeneratedQuery query, List<Map<String, Object>> rows) {
    }

    /** 单轮问答的会话落库记录器；无会话（未登录）时跳过，落库失败不伪装成问答成功。 */
    private final class QaRecorder {
        private final long startedAt = System.currentTimeMillis();
        private final Map<String, OmQaExecutionStepVO> executionSteps = new LinkedHashMap<>();
        private Long sessionId;
        private String partial = "";
        private volatile boolean cancelled;
        private volatile boolean assistantSaved;
        private volatile CompletableFuture<?> activeCall;

        private synchronized OmQaExecutionStepVO recordStage(OmQaStreamEventVO event) {
            OmQaExecutionStepVO step = executionSteps.computeIfAbsent(event.getStage(), id -> {
                OmQaExecutionStepVO created = new OmQaExecutionStepVO();
                created.setId(id);
                created.setTitle(stageTitle(id));
                created.setStartedAt(event.getTimestamp());
                return created;
            });
            step.setStatus(event.getStatus());
            step.setSummary(event.getMessage());
            if (event.getData() != null) {
                List<String> details = stageDetails(event);
                if (!details.isEmpty()) step.setDetails(details);
            }
            step.setDurationMs(Math.max(0, event.getTimestamp() - step.getStartedAt()));
            return JSON.parseObject(JSON.toJSONString(step), OmQaExecutionStepVO.class);
        }

        private synchronized List<OmQaExecutionStepVO> snapshot() {
            return JSON.parseArray(JSON.toJSONString(executionSteps.values()), OmQaExecutionStepVO.class);
        }

        private long elapsed() {
            return Math.max(0, System.currentTimeMillis() - startedAt);
        }

        private synchronized void finishRunning(String status, String summary) {
            executionSteps.values().stream().filter(step -> "running".equals(step.getStatus())
                    || "warning".equals(step.getStatus())).forEach(step -> {
                step.setStatus(status);
                step.setSummary(summary);
                step.setDurationMs(Math.max(0, System.currentTimeMillis() - step.getStartedAt()));
            });
        }

        /** 标记客户端已断开，并中断正在执行的阻塞式模型调用。 */
        private synchronized void markCancelled() {
            cancelled = true;
            finishRunning("cancelled", "处理已中断");
            CompletableFuture<?> call = activeCall;
            if (call != null) {
                call.cancel(true);
            }
        }

        /** 流结束仍未产出完整回答时，保存中断消息，即使还没有输出回答片段。 */
        private void finishIncomplete() {
            if (!cancelled || assistantSaved) {
                return;
            }
            try {
                save("assistant", partial.isBlank() ? "回答已中断" : partial,
                        OmQaMessageDO.STATUS_INCOMPLETE, null, null, elapsed());
            } catch (Exception exception) {
                log.error("qa_persist interrupted message failed, sessionId={}", sessionId, exception);
            }
        }

        /** 落库一条消息，answer 非空时附带证据级别、Cypher、实体、来源和推理步骤。 */
        private synchronized void save(String role, String content, int status, String stage,
                          OmQaAnswerRespVO answer, long durationMs) {
            if (sessionId == null) {
                return;
            }
            sessionService.appendMessage(OmQaMessageDO.builder()
                    .sessionId(sessionId)
                    .role(role)
                    .content(content)
                    // 客户端已断开时，done 分支产出的回答对前端是截断的，按中断落库
                    .status("assistant".equals(role) && cancelled
                            ? OmQaMessageDO.STATUS_INCOMPLETE : status)
                    .pipelineStage(stage)
                    .answerLevel(answer == null ? null : answer.getAnswerLevel())
                    .cypher(answer == null ? null : answer.getCypher())
                    .entities(answer == null ? null : toJsonOrNull(answer.getEntities()))
                    .sources(answer == null ? null : toJsonOrNull(answer.getSources()))
                    .reasoningSteps(JSON.toJSONString(Map.of(
                            "steps", answer == null || answer.getSteps() == null ? List.of() : answer.getSteps(),
                            "executionSteps", snapshot())))
                    .confidence(answer == null ? null : answer.getConfidence())
                    .durationMs(durationMs > 0 ? durationMs : elapsed())
                    .build());
            if ("assistant".equals(role)) {
                assistantSaved = true;
            }
        }

        /** 空列表不落库，避免存入空 JSON。 */
        private String toJsonOrNull(List<?> values) {
            return values == null || values.isEmpty() ? null : JSON.toJSONString(values);
        }
    }
}
