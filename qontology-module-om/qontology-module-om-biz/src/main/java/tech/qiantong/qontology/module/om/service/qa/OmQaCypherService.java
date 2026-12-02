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
import org.springframework.stereotype.Service;
import tech.qiantong.qontology.ai.api.chat.AiChatMessage;
import tech.qiantong.qontology.ai.api.chat.AiChatRequest;
import tech.qiantong.qontology.ai.api.chat.AiChatResponse;
import tech.qiantong.qontology.ai.api.chat.AiChatService;
import tech.qiantong.qontology.ai.api.model.AiModelRef;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.module.ai.api.modelMarket.IAiModelApiService;
import tech.qiantong.qontology.module.om.service.ai.aiModeling.OmAiModelingProperties;

/** 基于本体上下文生成、修复并校验只读 Neo4j 查询。 */
@Service
@RequiredArgsConstructor
public class OmQaCypherService {

    private static final Pattern STRING_LITERAL = Pattern.compile("'(?:[^'\\\\]|\\\\.|'')*'");
    private static final Pattern PARAMETER = Pattern.compile("\\$([A-Za-z_]\\w*)");
    private static final Pattern FUNCTION = Pattern.compile("\\b([A-Za-z_]\\w*)\\s*\\(");
    private static final Pattern PROPERTY = Pattern.compile("\\b[A-Za-z_]\\w*\\s*\\.\\s*([A-Za-z_]\\w*)");
    private static final Pattern ALLOWED_NODE_LABELS = Pattern.compile(
            "\\(\\s*([A-Za-z_]\\w*)\\s*:\\s*ExtStruck\\s+OR\\s+\\1\\s*:\\s*ExtUnStruck\\s*\\)",
            Pattern.CASE_INSENSITIVE);
    private static final Set<String> WRITE_OR_UNSAFE = Set.of(
            "CREATE", "MERGE", "DELETE", "DETACH", "SET", "REMOVE", "DROP", "ALTER", "CALL",
            "LOAD", "FOREACH", "USE", "GRANT", "REVOKE", "START", "ASSERT", "CONSTRAINT",
            "INDEX", "TERMINATE", "OR", "XOR", "NOT", "UNION");
    private static final Set<String> FUNCTIONS = Set.of(
            "count", "collect", "distinct", "coalesce", "toString", "toInteger", "toFloat",
            "toBoolean", "size", "head", "last", "keys", "labels", "type", "id", "min", "max",
            "sum", "avg", "round", "abs", "lower", "upper", "trim", "substring", "contains",
            "startsWith", "endsWith", "exists");
    private static final Set<String> PROPERTIES = Set.of(
            "name", "release_status", "graph_id", "search_value", "create_time", "update_time",
            "dynamic_properties_project_id", "dynamic_properties_project_version_id",
            "dynamic_properties_schema_id", "dynamic_properties_schema_name",
            "dynamic_properties_workspace_id", "dynamic_properties_task_id",
            "dynamic_properties_database_id", "dynamic_properties_table_name");

    private static final String SYSTEM_PROMPT = """
            你是 qOntology 的只读 Cypher 查询生成器。只能依据提供的本体上下文回答问题，不得编造类、属性或关系。
            图中没有本体类节点：对象类型名对应实例节点的 dynamic_properties_schema_name；对象类型属性对应 dynamic_properties_attribute_id_<属性ID>。
            非结构化抽取产生的关系端点节点只有 name 属性可用；问题中出现具体实例名称（如单据编号、公司名、物料名）时，必须用 别名.name = '实例名' 精确匹配，不要用 dynamic_properties_schema_name 或 dynamic_properties_attribute_id_<id> 过滤，并返回对端节点的 name。
            图中同时存在结构化实例 DynamicEntity:ExtStruck 和非结构化实例 DynamicEntity:ExtUnStruck；查询应使用 (别名:DynamicEntity) 并以 (别名:ExtStruck OR 别名:ExtUnStruck) 限定。发布状态只使用固定属性 release_status=1，不要使用 dynamic_properties_release_status。
            关系类型通常取本体关系名称。当前问答暂时不按项目或项目版本过滤，不要使用 dynamic_properties_project_id 和 dynamic_properties_project_version_id。

            必须遵守：
            1. 只返回 JSON：{"cypher":"...","usedElementIds":[1,2],"explanation":"..."}，不要 Markdown。
            2. 只允许 MATCH/OPTIONAL MATCH、WHERE、WITH、UNWIND、RETURN、ORDER BY、DISTINCT、LIMIT。禁止 CREATE/MERGE/DELETE/SET/REMOVE/CALL/APOC/LOAD CSV、注释、多语句和写操作。
            3. 每个节点必须写成 (别名:DynamicEntity)，且每个别名都必须同时包含以下条件：
               (别名:ExtStruck OR 别名:ExtUnStruck)
               release_status = 1
            4. 只能使用 $projectId、$versionId、$rowLimit 三个参数，最后一行必须是 LIMIT $rowLimit。字符串字面量用单引号，双写单引号转义。
            5. 优先使用上下文中 objectTypes 的 schema_name、attributes 的 dynamic_properties_attribute_id_<id>、relations 的关系名称。属性键必须使用上下文给出的属性 ID；但问题中出现具体实例名称时，必须改用该节点的 name 精确匹配。
            6. 关系优先写成 [r:关系名]；未命名关系必须写成 [r]，并在 WHERE 中直接使用 type(r) = '关系名' 或 type(r) IN ['关系名1','关系名2'] 过滤，关系名只能取上下文 relations。禁止先 WITH type(r) AS 别名再过滤，也禁止正则或 STARTS WITH。
            7. 路径最多 3 跳；返回可读的标量字段或 Map，不要返回 Neo4j 内部节点对象。usedElementIds 只能取上下文元素 ID。
            8. 查询应尽量直接回答用户问题；证据不足时生成范围受限的空结果查询，不要扩大数据范围。

            标准范围条件示例：
            MATCH (n:DynamicEntity)
            WHERE (n:ExtStruck OR n:ExtUnStruck)
              AND n.release_status = 1
              AND n.dynamic_properties_schema_name = '设备'
            MATCH (n)-[r]->(m:DynamicEntity)
            WHERE (m:ExtStruck OR m:ExtUnStruck)
              AND m.release_status = 1
              AND type(r) = '包含部件'
            RETURN n.name AS source, type(r) AS relation, m.name AS target
            LIMIT $rowLimit

            具体实例关系示例：
            MATCH (n:DynamicEntity)
            WHERE (n:ExtStruck OR n:ExtUnStruck)
              AND n.release_status = 1
              AND n.name = '传动轴零部件'
            MATCH (n)-[r:组成]->(m:DynamicEntity)
            WHERE (m:ExtStruck OR m:ExtUnStruck)
              AND m.release_status = 1
            RETURN m.name AS target
            LIMIT $rowLimit
            """;

    private final AiChatService chatService;
    private final IAiModelApiService modelApiService;
    private final OmAiModelingProperties modelingProperties;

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
                                       String feedback) {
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
        AiModelRef model = modelApiService.getModelRef(modelingProperties.getModelKeyId(),
                modelingProperties.getModelName());
        String prompt = JSON.toJSONString(Map.of(
                "question", question,
                "semantic", semantic,
                "ontologyContext", context,
                "feedback", feedback == null ? "" : feedback));
        AiChatRequest request = new AiChatRequest(model,
                List.of(AiChatMessage.system(SYSTEM_PROMPT), AiChatMessage.user(prompt)),
                0.1, 3000, Map.of("enable_thinking", false,
                        "response_format", Map.of("type", "json_object")));
        AiChatResponse response = chatService.chat(request);
        JSONObject json = parseJson(response.content());
        String cypher = json.getString("cypher");
        JSONArray ids = json.getJSONArray("usedElementIds");
        List<Long> usedIds = ids == null ? List.of() : ids.toJavaList(Long.class);
        OmQaGeneratedQuery generated = new OmQaGeneratedQuery(cypher, usedIds,
                json.getString("explanation"));
        validate(generated, context);
        return generated;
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
        while (unsafe.find()) {
            if (!unsafe.group().equalsIgnoreCase("OR")
                    || !isInside(allowedLabelOrs, unsafe.start(), unsafe.end())) {
                throw new ServiceException("Neo4j 查询包含禁止的写操作或过程调用", 601);
            }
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
                    || function.equalsIgnoreCase("AND")) {
                continue;
            }
            if (!FUNCTIONS.contains(function.toLowerCase())) {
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
        for (int[] range : allowedLabelOrs) {
            for (int index = range[0]; index < range[1]; index++) {
                nodesMasked.setCharAt(index, ' ');
            }
        }
        String nodesOnly = Pattern.compile("\\b(?:" + String.join("|", FUNCTIONS)
                        + ")\\s*\\([^()]*\\)", Pattern.CASE_INSENSITIVE)
                .matcher(nodesMasked).replaceAll(match -> " ".repeat(match.end() - match.start()));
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

    /** 判断关键字是否属于服务端允许的双标签查询条件。 */
    private boolean isInside(List<int[]> ranges, int start, int end) {
        return ranges.stream().anyMatch(range -> range[0] <= start && range[1] >= end);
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
