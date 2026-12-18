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

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tech.qiantong.qontology.ai.api.chat.AiChatMessage;
import tech.qiantong.qontology.ai.api.chat.AiChatRequest;
import tech.qiantong.qontology.ai.api.chat.AiChatResponse;
import tech.qiantong.qontology.ai.api.chat.AiChatService;
import tech.qiantong.qontology.ai.api.model.AiModelRef;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.module.om.util.OmPromptLoader;
import tech.qiantong.qontology.module.ai.api.modelMarket.IAiModelApiService;

/** 基于本体上下文生成、修复并校验只读 Neo4j 查询。 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OmQaCypherService {

    private static final Pattern STRING_LITERAL = Pattern.compile("'(?:[^'\\\\]|\\\\.|'')*+'");
    private static final Pattern PARAMETER = Pattern.compile("\\$([A-Za-z_]\\w*)");
    private static final Pattern FUNCTION = Pattern.compile("\\b([A-Za-z_]\\w*)\\s*\\(");
    private static final Pattern PROPERTY = Pattern.compile("\\b[A-Za-z_]\\w*\\s*\\.\\s*([A-Za-z_]\\w*)");
    private static final Pattern ALLOWED_NODE_LABELS = Pattern.compile(
            "\\(\\s*([A-Za-z_]\\w*)\\s*:\\s*ExtStruck\\s+OR\\s+\\1\\s*:\\s*ExtUnStruck\\s*\\)",
            Pattern.CASE_INSENSITIVE);
    private static final Set<String> WRITE_OR_UNSAFE = Set.of(
            "CREATE", "MERGE", "DELETE", "DETACH", "SET", "REMOVE", "DROP", "ALTER", "CALL",
            "LOAD", "FOREACH", "USE", "GRANT", "REVOKE", "START", "ASSERT", "CONSTRAINT",
            "INDEX", "TERMINATE", "XOR", "UNION");
    private static final Pattern LOGIC = Pattern.compile("(?i)\\b(?:OR|NOT)\\b");
    private static final Pattern PUBLISHED = Pattern.compile("([a-zA-Z_]\\w*)\\s*\\.\\s*release_status\\s*=\\s*1");
    private static final String FIELD = "[a-zA-Z_]\\w*\\s*\\.\\s*(?:name|search_value|dynamic_properties_attribute_id_\\d+)";
    private static final Pattern FIELD_FUNCTION = Pattern.compile(
            "\\b(?i:trim|lower|upper)\\s*\\(\\s*(" + FIELD + ")\\s*\\)"
            + "|\\b(?i:coalesce)\\s*\\(\\s*(" + FIELD + ")\\s*,\\s*''\\s*\\)");
    // 同一节点类型的正向等值并集等价于 IN，不能混入其他属性、节点或 NOT。
    private static final Pattern TYPE_UNION = Pattern.compile(
            "([a-zA-Z_]\\w*)\\s*\\.\\s*dynamic_properties_schema_name\\s*=\\s*''"
            + "(?:\\s*(?i:OR)\\s+\\1\\s*\\.\\s*dynamic_properties_schema_name\\s*=\\s*'')++");
    private static final Pattern INFIX_NOT = Pattern.compile(STRING_LITERAL.pattern()
            + "|\\b(" + FIELD + ")\\s+(?i:NOT)\\s+((?i:CONTAINS|STARTS\\s+WITH|ENDS\\s+WITH)\\s+"
            + STRING_LITERAL.pattern() + ")");
    private static final Pattern BOUNDARY = Pattern.compile(
            "(?i)[()\\[\\]{}]|\\b(?:(?:STARTS|ENDS)\\s+WITH|(WHERE|AND|MATCH|OPTIONAL|WITH|UNWIND|RETURN))\\b");
    // 仅识别业务属性与常量的比较。字符串在结构检查前统一替换为两个单引号。
    private static final String VALUE = "(?:''|-?\\d+(?:\\.\\d+)?|true|false)";
    private static final Pattern BUSINESS_TOKEN = Pattern.compile(
            "(?i)\\s*(?:[()]|\\b(?:AND|NOT|OR)\\b|([a-z_]\\w*)\\s*\\.\\s*"
                    + "(?:name|search_value|dynamic_properties_attribute_id_\\d+)\\b\\s*"
                    + "(?:(?:<>|<=|>=|=|<|>|STARTS\\s+WITH|ENDS\\s+WITH|CONTAINS)\\s*" + VALUE
                    + "|IS\\s+(?:NOT\\s+)?NULL|IN\\s*\\[\\s*" + VALUE + "(?:\\s*,\\s*" + VALUE + ")*+\\s*]))");
    private static final Set<String> FUNCTIONS = Set.of(
            "count", "collect", "distinct", "coalesce", "toString", "toInteger", "toFloat",
            "toBoolean", "size", "head", "last", "keys", "labels", "type", "id", "min", "max",
            "sum", "avg", "round", "abs", "lower", "upper", "trim", "substring", "contains",
            "startsWith", "endsWith", "exists", "date", "datetime", "localdatetime", "duration");
    private static final Set<String> PROPERTIES = Set.of(
            "name", "release_status", "graph_id", "search_value", "create_time", "update_time",
            "dynamic_properties_project_id", "dynamic_properties_project_version_id",
            "dynamic_properties_schema_id", "dynamic_properties_schema_name",
            "dynamic_properties_workspace_id", "dynamic_properties_task_id",
            "dynamic_properties_database_id", "dynamic_properties_table_name");

    private final AiChatService chatService;
    private final OmPromptLoader promptLoader;
    private final IAiModelApiService modelApiService;

    /**
     * 调用大模型生成查询并执行服务端安全校验。
     *
     * @param question 原始问题
     * @param semantic 语义抽取结果
     * @param context  双路召回上下文
     * @param feedback 上一轮校验或执行错误；首次生成为空
     * @return 通过校验的只读查询
     */
    public OmQaGeneratedQuery generate(String question, OmQaSemantic semantic, OmQaContext context,
                                       String feedback, AiModelRef model) {
        var config = modelApiService.getSystemModelConfig();
        if (context.objectTypes().isEmpty()) {
            return new OmQaGeneratedQuery("""
                    MATCH (n:DynamicEntity)
                    WHERE (n:ExtStruck OR n:ExtUnStruck)
                      AND n.release_status = 1
                      AND false
                    RETURN n.name AS name
                    LIMIT $rowLimit
                    """, List.of(), "当前版本没有可用的对象类型上下文");
        }
        String prompt = JSON.toJSONString(Map.of(
                "question", question,
                "semantic", semantic,
                "ontologyContext", context,
                "feedback", feedback == null ? "" : feedback));
        AiChatRequest request = new AiChatRequest(model,
                List.of(AiChatMessage.system(promptLoader.load("qa/cypher-generation.md")), AiChatMessage.user(prompt)),
                config.getCypherTemperature(), config.getCypherMaxTokens(),
                Map.of("enable_thinking", config.getEnableThinking(),
                        "response_format", Map.of("type", "json_object")));
        AiChatResponse response = chatService.chat(request);
        JSONObject json = parseJson(response.content());
        String cypher = normalizeNegation(json.getString("cypher"));
        JSONArray ids = json.getJSONArray("usedElementIds");
        List<Long> usedIds = ids == null ? List.of() : ids.toJavaList(Long.class);
        OmQaGeneratedQuery generated = new OmQaGeneratedQuery(cypher, usedIds,
                json.getString("explanation"));
        try {
            validate(generated, context);
        } catch (ServiceException exception) {
            if (feedback != null && !feedback.isBlank()) {
                log.warn("Cypher 重试仍未通过校验，查询结构={}", diagnosticShape(cypher));
            } else if (log.isDebugEnabled()) {
                log.debug("Cypher 首次校验未通过，查询结构={}", diagnosticShape(cypher));
            }
            throw exception;
        }
        return generated;
    }

    /** 仅修正模型常用的 SQL 式中置 NOT。跳过字符串，修正后的完整语句仍须通过所有检查。 */
    static String normalizeNegation(String query) {
        if (query == null || query.length() > 12000 || query.contains("\"")) {
            return query;
        }
        return INFIX_NOT.matcher(query).replaceAll(m -> Matcher.quoteReplacement(m.group(1) == null
                ? m.group() : "NOT (" + m.group(1) + " " + m.group(2) + ")"));
    }

    /** 只保留排障需要的固定语法词和符号，不输出原始问题、常量、变量及自定义字段。 */
    static String diagnosticShape(String query) {
        if (query == null || query.length() > 12000) {
            return "invalid length";
        }
        Set<String> syntax = Set.of("MATCH", "WHERE", "AND", "NOT", "OR", "IN", "IS", "NULL", "RETURN",
                "CONTAINS", "STARTS", "ENDS", "WITH", "TRIM", "COALESCE", "NAME", "RELEASE_STATUS",
                "DYNAMIC_PROPERTIES_SCHEMA_NAME");
        String shape = Pattern.compile("[^\\s()\\[\\].,=<>:]+").matcher(STRING_LITERAL.matcher(query).replaceAll("?"))
                .replaceAll(m -> syntax.contains(m.group().toUpperCase(java.util.Locale.ROOT)) ? m.group() : "?")
                .replaceAll("\\s+", " ");
        return shape.substring(0, Math.min(shape.length(), 1000));
    }

    /**
     * 校验查询子集、发布状态、标签、属性、函数和结果上限。
     *
     * @param generated 大模型生成的查询
     * @param context   当前召回上下文
     * @throws ServiceException 查询不安全或不受上下文支持
     */
    void validate(OmQaGeneratedQuery generated, OmQaContext context) {
        String cypher = generated.cypher();
        if (cypher == null || cypher.isBlank() || cypher.length() > 12000) {
            throw new ServiceException("Neo4j 查询为空或超过长度限制", 601);
        }
        cypher = cypher.trim();
        if (cypher.contains("//") || cypher.contains("/*") || cypher.contains("`")) {
            throw new ServiceException("Neo4j 查询不允许注释或反引号标识符", 601);
        }
        if (cypherWithoutLiteral(cypher).contains(";")) {
            throw new ServiceException("Neo4j 查询只允许单条语句", 601);
        }
        String withoutLiterals = maskLiterals(cypher);
        Set<String> labelFilteredVariables = new HashSet<>();
        List<int[]> allowedLabelOrs = new ArrayList<>();
        Matcher labelFilter = ALLOWED_NODE_LABELS.matcher(withoutLiterals);
        while (labelFilter.find()) {
            labelFilteredVariables.add(labelFilter.group(1));
            allowedLabelOrs.add(new int[] { labelFilter.start(), labelFilter.end() });
        }
        Matcher unsafe = Pattern.compile("\\b(" + String.join("|", WRITE_OR_UNSAFE) + ")\\b",
                Pattern.CASE_INSENSITIVE).matcher(withoutLiterals);
        if (unsafe.find()) {
            throw new ServiceException("Neo4j 查询包含禁止的写操作或过程调用", 601);
        }
        Matcher parameters = PARAMETER.matcher(withoutLiterals);
        while (parameters.find()) {
            String parameter = parameters.group(1);
            if (!Set.of("projectId", "versionId", "rowLimit").contains(parameter)) {
                throw new ServiceException("Neo4j 查询包含未授权参数", 601);
            }
        }
        if (!Pattern.compile("\\bRETURN\\b", Pattern.CASE_INSENSITIVE).matcher(withoutLiterals).find()
                || !Pattern.compile("\\bLIMIT\\s+\\$rowLimit\\s*;?\\s*$", Pattern.CASE_INSENSITIVE)
                .matcher(withoutLiterals).find()) {
            throw new ServiceException("Neo4j 查询必须 RETURN 结果并以 LIMIT $rowLimit 结尾", 601);
        }
        Matcher functions = FUNCTION.matcher(withoutLiterals);
        while (functions.find()) {
            String function = functions.group(1);
            if (function.equalsIgnoreCase("MATCH") || function.equalsIgnoreCase("WHERE")
                    || function.equalsIgnoreCase("AND") || LOGIC.matcher(function).matches()) {
                continue;
            }
            if (!FUNCTIONS.contains(function.toLowerCase(java.util.Locale.ROOT))) {
                throw new ServiceException("Neo4j 查询包含未授权函数：" + function, 601);
            }
        }
        Matcher hops = Pattern.compile("\\*(\\d*)(?:\\.\\.(\\d+))?").matcher(withoutLiterals);
        while (hops.find()) {
            if (hops.group(1).isEmpty() && hops.group(2) == null) {
                continue;
            }
            int max = hops.group(2) == null ? Integer.parseInt(hops.group(1))
                    : Integer.parseInt(hops.group(2));
            if (max > 3) {
                throw new ServiceException("Neo4j 查询路径不能超过 3 跳", 601);
            }
        }

        Set<String> variables = new LinkedHashSet<>();
        StringBuilder nodesMasked = new StringBuilder(withoutLiterals);
        Matcher literals = STRING_LITERAL.matcher(cypher);
        while (literals.find()) {
            nodesMasked.replace(literals.start(), literals.start() + 2, "''");
        }
        for (int[] range : allowedLabelOrs) {
            for (int index = range[0]; index < range[1]; index++) {
                nodesMasked.setCharAt(index, ' ');
            }
        }
        // 函数替换为空格会让 (trim(n.name) CONTAINS '…') 被误当成节点声明。
        String nodeView = FIELD_FUNCTION.matcher(nodesMasked).replaceAll("$1$2");
        String nodesOnly = Pattern.compile("\\b(?:" + String.join("|", FUNCTIONS)
                        + ")\\s*\\([^()]*\\)", Pattern.CASE_INSENSITIVE)
                .matcher(nodeView).replaceAll(match -> " ".repeat(match.end() - match.start()));
        Matcher anyNodes = Pattern.compile("\\(([^()]*)\\)").matcher(nodesOnly);
        while (anyNodes.find()) {
            String node = anyNodes.group(1).replaceAll("\\s+", "");
            // 布尔条件分组不是节点模式，避免把 AND (...)、属性比较误判为节点。
            if (!node.contains(":") && (node.contains(".") || node.contains("="))) {
                continue;
            }
            Matcher declaredNode = Pattern.compile("([A-Za-z_]\\w*):DynamicEntity(?::(ExtStruck))?")
                    .matcher(node);
            if (declaredNode.matches()) {
                String variable = declaredNode.group(1);
                if (declaredNode.group(2) == null && !labelFilteredVariables.contains(variable)) {
                    throw new ServiceException(
                            "Neo4j 查询的每个 DynamicEntity 节点必须同时支持 ExtStruck 和 ExtUnStruck", 601);
                }
                variables.add(variable);
                continue;
            }
            if (!node.matches("[A-Za-z_]\\w*") || !variables.contains(node)) {
                throw new ServiceException(
                        "Neo4j 查询的节点必须使用 DynamicEntity，并同时支持 ExtStruck 和 ExtUnStruck", 601);
            }
        }
        if (variables.isEmpty()) {
            throw new ServiceException(
                    "Neo4j 查询的节点必须使用 DynamicEntity，并同时支持 ExtStruck 和 ExtUnStruck", 601);
        }
        validateBusinessLogic(cypher, variables);
        for (String variable : variables) {
            String condition = variable + ".release_status = 1";
            if (!Pattern.compile(condition.replace(".", "\\s*\\.\\s*")
                            .replace(" = ", "\\s*=\\s*").replace("$", "\\$"),
                    Pattern.CASE_INSENSITIVE).matcher(withoutLiterals).find()) {
                throw new ServiceException("Neo4j 查询的每个节点都必须限定发布状态", 601);
            }
        }
        Set<Long> allowedIds = new HashSet<>(context.allElementIds());
        if (!allowedIds.containsAll(generated.usedElementIds())) {
            throw new ServiceException("Neo4j 查询引用了未召回的本体元素", 601);
        }
        Matcher properties = PROPERTY.matcher(withoutLiterals);
        while (properties.find()) {
            String property = properties.group(1);
            if (property.matches("dynamic_properties_attribute_id_\\d+")) {
                Long attributeId = Long.valueOf(property.substring("dynamic_properties_attribute_id_".length()));
                if (!allowedIds.contains(attributeId)) {
                    throw new ServiceException("Neo4j 查询包含未召回的本体属性", 601);
                }
                continue;
            }
            if (!PROPERTIES.contains(property)) {
                throw new ServiceException("Neo4j 查询包含未授权属性", 601);
            }
        }
        validateRelationshipTypes(cypher, withoutLiterals, context);
    }

    /**
     * 校验关系名称和未命名关系的类型过滤。
     *
     * @param cypher          原始查询，用于读取关系名称字面量
     * @param withoutLiterals 已遮蔽字符串字面量的查询
     * @param context         当前召回上下文
     */
    private void validateRelationshipTypes(String cypher, String withoutLiterals, OmQaContext context) {
        Set<String> allowed = context.relations().stream().map(OmQaContext.Element::name)
                .filter(name -> name != null && !name.isBlank()).collect(Collectors.toSet());
        Set<String> used = new LinkedHashSet<>();
        Matcher relationships = Pattern.compile("-\\[([^]]*)]").matcher(withoutLiterals);
        while (relationships.find()) {
            Matcher relation = Pattern.compile(
                    "\\s*([A-Za-z_]\\w*)\\s*(?::\\s*([^\\s*]+))?\\s*(?:\\*\\d*\\.\\.\\d+)?\\s*")
                    .matcher(relationships.group(1));
            if (!relation.matches()) {
                throw new ServiceException("Neo4j 查询包含不支持的关系模式", 601);
            }
            if (relation.group(2) != null) {
                used.add(relation.group(2));
                continue;
            }
            String variable = relation.group(1);
            boolean hasTypeFilter = Pattern.compile("type\\s*\\(\\s*" + variable
                            + "\\s*\\)\\s*(?:=|IN\\b)", Pattern.CASE_INSENSITIVE)
                    .matcher(withoutLiterals).find();
            if (!hasTypeFilter) {
                throw new ServiceException("Neo4j 查询的未命名关系 [" + variable
                        + "] 必须在 WHERE 中直接使用 type(" + variable + ") = '上下文关系名' 或 type("
                        + variable + ") IN ['关系名1','关系名2'] 限定类型", 601);
            }
        }
        Matcher types = Pattern.compile("type\\s*\\(\\s*[A-Za-z_]\\w*\\s*\\)\\s*=\\s*'((?:[^']|'')*)'",
                Pattern.CASE_INSENSITIVE).matcher(cypher);
        while (types.find()) {
            used.add(types.group(1).replace("''", "'"));
        }
        Matcher inTypes = Pattern.compile("type\\s*\\(\\s*[A-Za-z_]\\w*\\s*\\)\\s+IN\\s*\\[([^]]*)]",
                Pattern.CASE_INSENSITIVE).matcher(cypher);
        while (inTypes.find()) {
            Matcher values = STRING_LITERAL.matcher(inTypes.group(1));
            while (values.find()) {
                used.add(values.group().substring(1, values.group().length() - 1).replace("''", "'"));
            }
        }
        if (!allowed.containsAll(used)) {
            throw new ServiceException("Neo4j 查询包含上下文中不存在的关系", 601);
        }
    }

    /** 将字符串字面量替换为等长占位，避免注释和关键字检查被字面量绕过。 */
    private String maskLiterals(String cypher) {
        StringBuilder result = new StringBuilder(cypher);
        Matcher matcher = STRING_LITERAL.matcher(cypher);
        while (matcher.find()) {
            result.replace(matcher.start(), matcher.end(), " ".repeat(matcher.end() - matcher.start()));
        }
        return result.toString();
    }

    /** 按顶层 AND 切分 WHERE。双标签作为不可取反的整体，字符串内容不参与结构判断。 */
    private void validateBusinessLogic(String cypher, Set<String> variables) {
        String query = ALLOWED_NODE_LABELS.matcher(STRING_LITERAL.matcher(cypher).replaceAll("''")).replaceAll("#");
        if (!LOGIC.matcher(query).find()) {
            return;
        }
        query = FIELD_FUNCTION.matcher(query).replaceAll("$1$2");
        Set<String> published = new HashSet<>();
        Matcher boundary = BOUNDARY.matcher(query);
        int depth = 0;
        int start = 0;
        boolean inWhere = false;
        while (boundary.find()) {
            String token = boundary.group();
            if ("([{".contains(token)) {
                depth++;
            } else if (")]}".contains(token)) {
                if (--depth < 0) {
                    throw new ServiceException("Neo4j 过滤条件括号不匹配", 601);
                }
            } else if (depth == 0 && boundary.group(1) != null) {
                validateConjunct(query.substring(start, boundary.start()), inWhere, published, variables);
                inWhere = token.equalsIgnoreCase("WHERE") || (inWhere && token.equalsIgnoreCase("AND"));
                start = boundary.end();
            }
        }
        if (depth != 0) {
            throw new ServiceException("Neo4j 过滤条件括号不匹配", 601);
        }
        validateConjunct(query.substring(start), inWhere, published, variables);
        if (!published.containsAll(variables)) {
            throw new ServiceException("含 OR、NOT 的查询必须在 WHERE 中独立限定每个节点的发布状态", 601);
        }
    }

    /** 含 OR/NOT 的条件只允许业务比较、括号和布尔运算，禁止顶层 OR 放宽必选条件。 */
    private void validateConjunct(String expression, boolean inWhere, Set<String> published, Set<String> variables) {
        String condition = expression.trim();
        if (inWhere && condition.startsWith("(") && condition.endsWith(")")) {
            validateGroup(condition, published, variables, 0);
            return;
        }
        validateTerm(condition, inWhere, published, variables);
    }

    /** 只拆分完全包裹的 AND 组。有同层 OR 时必须把整组作为一个业务条件检查。 */
    private void validateGroup(String group, Set<String> published, Set<String> variables, int nesting) {
        if (nesting > 32) {
            throw new ServiceException("Neo4j 过滤条件嵌套过深", 601);
        }
        String inner = group.substring(1, group.length() - 1).trim();
        Matcher parts = Pattern.compile("(?i)[()]|\\b(?:AND|OR)\\b").matcher(inner);
        List<String> terms = new ArrayList<>();
        int depth = 0;
        int start = 0;
        while (parts.find()) {
            String token = parts.group();
            if ("(".equals(token)) {
                depth++;
            } else if (")".equals(token)) {
                depth--;
            } else if (depth == 0 && token.equalsIgnoreCase("OR")) {
                Matcher types = TYPE_UNION.matcher(inner);
                if (!types.matches() || !variables.contains(types.group(1))) {
                    validateTerm(group, true, published, variables);
                }
                return;
            } else if (depth == 0) {
                terms.add(inner.substring(start, parts.start()).trim());
                start = parts.end();
            }
            if (depth < 0) {
                validateTerm(group, true, published, variables);
                return;
            }
        }
        if (depth != 0) {
            throw new ServiceException("Neo4j 过滤条件括号不匹配", 601);
        }
        terms.add(inner.substring(start).trim());
        for (String term : terms) {
            if (term.startsWith("(") && term.endsWith(")")) {
                validateGroup(term, published, variables, nesting + 1);
            } else {
                validateTerm(term, true, published, variables);
            }
        }
    }

    private void validateTerm(String condition, boolean inWhere, Set<String> published, Set<String> variables) {
        if (!LOGIC.matcher(condition).find()) {
            Matcher release = PUBLISHED.matcher(condition);
            if (inWhere && release.matches()) {
                published.add(release.group(1));
            }
            return;
        }
        Matcher tokens = BUSINESS_TOKEN.matcher(condition);
        int depth = 0;
        int offset = 0;
        boolean expectOperand = true;
        while (inWhere && offset < condition.length() && tokens.region(offset, condition.length()).lookingAt()) {
            String token = tokens.group().trim();
            String variable = tokens.group(1);
            if (variable != null) {
                if (!expectOperand || !variables.contains(variable)) {
                    break;
                }
                expectOperand = false;
            } else if (expectOperand && "(".equals(token)) {
                depth++;
            } else if (!expectOperand && ")".equals(token) && depth > 0) {
                depth--;
            } else if (!expectOperand && (token.equalsIgnoreCase("OR") || token.equalsIgnoreCase("AND"))) {
                if (depth == 0 && token.equalsIgnoreCase("OR")) {
                    throw new ServiceException("Neo4j 查询的 OR 条件必须独立加括号并用 AND 连接", 601);
                }
                expectOperand = true;
            } else if (!expectOperand || !token.equalsIgnoreCase("NOT")) {
                break;
            }
            offset = tokens.end();
        }
        if (offset != condition.length() || depth != 0 || expectOperand) {
            throw new ServiceException("请将对象类型单独写为 n.dynamic_properties_schema_name IN ['类型一','类型二']，"
                    + "名称排除写为 AND NOT (n.name CONTAINS '关键词')，不要对标签、发布状态或关系取反", 601);
        }
    }

    /** 校验单引号字面量闭合。 */
    private String cypherWithoutLiteral(String cypher) {
        int quoteCount = 0;
        boolean escaped = false;
        for (int index = 0; index < cypher.length(); index++) {
            char current = cypher.charAt(index);
            if (current == '\\' && !escaped) {
                escaped = true;
                continue;
            }
            if (current == '\'' && !escaped) {
                if (index + 1 < cypher.length() && cypher.charAt(index + 1) == '\'') {
                    index++;
                    continue;
                }
                quoteCount++;
            }
            escaped = false;
        }
        if (quoteCount % 2 != 0) {
            throw new ServiceException("Neo4j 查询字符串字面量未闭合", 601);
        }
        return maskLiterals(cypher);
    }

    /** 解析大模型返回的 JSON，并兼容 Markdown 代码围栏。 */
    private JSONObject parseJson(String content) {
        if (content == null || content.isBlank()) {
            throw new ServiceException("大模型未返回查询生成结果", 601);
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
            throw new ServiceException("大模型查询生成结果不是有效 JSON", 601);
        }
    }
}
