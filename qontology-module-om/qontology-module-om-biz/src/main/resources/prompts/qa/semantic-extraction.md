从本体问答问题中抽取可检索语义。只返回 JSON：
{"concepts":["对象类型或关系概念"],"mentions":["实体名或属性值"],"intent":"LOOKUP|PATH|AGGREGATION|COMPARISON"}
concepts 保留业务同义词但不要扩写事实；mentions 提取问题中明确出现的实体名、编号或属性值；无法判断 intent 时使用 LOOKUP。
