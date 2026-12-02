#!/bin/bash
# ==================================================================
# 文件名: reset.sh
# 功能: 重置 qOntology 开源版系统演示数据
# 作者: qOntology
# 日期: 2026-07-07
# 注意: 脚本会自动定位自身所在的 docker 目录，无需固定安装到 /opt。
# ==================================================================

set -e  # 任意步骤失败时立即退出，避免只重置了一部分数据

# 自动取得当前脚本所在目录，支持部署包安装到任意路径。
COMPOSE_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd -P)
PROJECT_NAME=${QONTOLOGY_PROJECT_NAME:-qontology}
COMPOSE_KIND=plugin
COMPOSE_LEGACY=0
NEO4J_CHOWN=1
case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*)
        QONTOLOGY_NEO4J_UID=7474
        QONTOLOGY_NEO4J_GID=7474
        NEO4J_CHOWN=0
        ;;
    *)
        QONTOLOGY_NEO4J_UID=$(id -u)
        QONTOLOGY_NEO4J_GID=$(id -g)
        if [ "$QONTOLOGY_NEO4J_UID" -eq 0 ]; then
            QONTOLOGY_NEO4J_UID=7474
            QONTOLOGY_NEO4J_GID=7474
        fi
        ;;
esac
export QONTOLOGY_NEO4J_UID QONTOLOGY_NEO4J_GID

cd "$COMPOSE_DIR"

# 统一封装 Compose 命令，后续不再依赖固定容器名称。
compose_binary() {
    if [ "$COMPOSE_KIND" = plugin ]; then docker compose "$@"; else docker-compose "$@"; fi
}
compose() {
    if [ "$COMPOSE_LEGACY" -eq 1 ]; then
        compose_binary --project-directory "$COMPOSE_DIR" --env-file "$COMPOSE_DIR/.env" \
            -p "$PROJECT_NAME" -f "$COMPOSE_DIR/docker-compose-base.yml" \
            -f "$COMPOSE_DIR/docker-compose-qontology.yml" --profile all "$@"
    else
        compose_binary --project-directory "$COMPOSE_DIR" --env-file "$COMPOSE_DIR/.env" \
            -p "$PROJECT_NAME" -f "$COMPOSE_DIR/docker-compose.yml" --profile all "$@"
    fi
}
version_ge() {
    awk -v a="$1" -v b="$2" 'BEGIN {split(a,x,".");split(b,y,".");for(i=1;i<=3;i++){if(x[i]+0>y[i]+0)exit 0;if(x[i]+0<y[i]+0)exit 1}exit 0}'
}
compose_up() {
    reset_wait_seconds=$1
    reset_service=$2
    if [ "$COMPOSE_LEGACY" -eq 0 ]; then
        compose up -d --pull never --wait --wait-timeout "$reset_wait_seconds" "$reset_service"
        return
    fi
    compose up -d "$reset_service" || return 1
    reset_deadline=$(($(date +%s) + reset_wait_seconds))
    while :; do
        reset_container=$(compose ps -a -q "$reset_service") || return 1
        if [ -n "$reset_container" ]; then
            reset_state=$(docker inspect --format '{{.State.Status}} {{if .State.Health}}{{.State.Health.Status}}{{end}}' "$reset_container") || return 1
            case "$reset_state" in
                'running healthy'|'running ') return 0;;
                'exited '*|'dead '*|'running unhealthy')
                    echo "❌ 服务 $reset_service 状态异常：$reset_state" >&2
                    return 1;;
            esac
        fi
        [ "$(date +%s)" -lt "$reset_deadline" ] || { echo "❌ 服务 $reset_service 在 $reset_wait_seconds 秒内未就绪" >&2; return 1; }
        sleep 5
    done
}

# 基础环境和重置文件检查。
command -v docker >/dev/null 2>&1 || { echo "❌ 未安装 Docker"; exit 1; }
docker info >/dev/null 2>&1 || { echo "❌ Docker 未启动或无法访问"; exit 1; }
if docker compose version >/dev/null 2>&1; then COMPOSE_KIND=plugin
elif command -v docker-compose >/dev/null 2>&1; then COMPOSE_KIND=standalone
else echo "❌ 需要 Docker Compose v2（最低 2.6.0）"; exit 1; fi
COMPOSE_VERSION=$(compose_binary version --short | sed 's/^v//;s/[^0-9.].*$//')
version_ge "$COMPOSE_VERSION" 2.6.0 || { echo "❌ Docker Compose $COMPOSE_VERSION 过旧，最低需要 2.6.0"; exit 1; }
if ! version_ge "$COMPOSE_VERSION" 2.20.2; then COMPOSE_LEGACY=1; fi
[ -f "./.env" ] || { echo "❌ 缺少 .env 文件"; exit 1; }
[ -f "./qOntology/mysql/init/init-show.sql" ] || { echo "❌ 缺少 init-show.sql"; exit 1; }
[ -f "./qOntology/neo4j/neo4j.dump" ] || { echo "❌ 缺少 neo4j.dump"; exit 1; }
[ -f "./qOntology/weaviate-init/raft/raft.db" ] && \
    [ -f "./qOntology/weaviate-init/schema.db" ] \
    || { echo "❌ Weaviate 初始备份不完整"; exit 1; }
compose config --quiet

echo "🔄 开始执行系统重置流程（共 5 个阶段）..."
echo "========================================"

# ==================================================================
# 阶段 A: 停止所有相关服务
# ==================================================================
echo "🛑 阶段 A: 停止所有服务"

# 先停止 Nginx，避免 API 重置期间用户继续发起请求。
echo "   → 停止 Nginx 服务..."
compose stop nginx >/dev/null 2>&1 || true

# 停止 API，释放 MySQL 和 Neo4j 的连接。
echo "   → 停止 qOntology API 服务..."
compose stop qontology-api >/dev/null 2>&1 || true

# Weaviate 必须停止后才能安全替换运行目录。
echo "   → 停止 Weaviate 服务..."
compose stop weaviate >/dev/null 2>&1 || true

# Neo4j 必须停止后才能安全替换 data 目录。
echo "   → 停止 Neo4j 服务..."
compose stop neo4j >/dev/null 2>&1 || true

echo "✅ 阶段 A 完成：相关服务已停止"
echo "----------------------------------------"

# ==================================================================
# 阶段 B: 重置 MySQL 数据
# ==================================================================
echo "🔄 阶段 B: 初始化 MySQL 数据"

# 密码从 Compose/.env 注入的 MYSQL_ROOT_PASSWORD 读取，不再写死在脚本中。
echo "   → 执行 MySQL 初始化脚本 init-show.sql..."
compose exec -T mysql57 sh -c 'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD"' \
    < ./qOntology/mysql/init/init-show.sql

echo "✅ 阶段 B 完成：MySQL 已初始化"
echo "----------------------------------------"

# ==================================================================
# 阶段 C: 重置 Neo4j 环境
# ==================================================================
echo "🔄 阶段 C: 从 neo4j.dump 重建 Neo4j 数据"

NEO4J_DATA="$COMPOSE_DIR/qOntology/neo4j/data"
NEO4J_DUMP="$COMPOSE_DIR/qOntology/neo4j/neo4j.dump"
NEO4J_DIR="$COMPOSE_DIR/qOntology/neo4j"
NEO4J_INIT_DIR="$COMPOSE_DIR/qOntology/neo4j-init"
NEO4J_IMAGE=$(compose config --images | awk '/neo4j:4[.]4[.]40$/ {print; exit}')
[ -n "$NEO4J_IMAGE" ] || { echo "❌ 无法解析 Neo4j 镜像"; exit 1; }

# 按部署包初始目录重建：不保留备份，直接清空 neo4j 后复制 neo4j-init。
echo "   → 清空现有 Neo4j 目录..."
if [ "$NEO4J_CHOWN" -eq 1 ] && [ -d "$NEO4J_DIR" ]; then
    MSYS_NO_PATHCONV=1 MSYS2_ARG_CONV_EXCL='*' docker run --rm --user 0:0 \
        -v "$NEO4J_DIR:/neo4j-host" --entrypoint chown "$NEO4J_IMAGE" \
        -R "$QONTOLOGY_NEO4J_UID:$QONTOLOGY_NEO4J_GID" /neo4j-host
fi
rm -rf "$NEO4J_DIR"
mkdir -p "$NEO4J_DIR"
echo "   → 从 neo4j-init 恢复配置和 dump..."
cp -R "$NEO4J_INIT_DIR/." "$NEO4J_DIR/"

# 数据以 neo4j.dump 为准：复制完成后清空 data，避免带入旧 system 库或事务日志。
rm -rf "$NEO4J_DATA"
mkdir -p "$NEO4J_DATA" "$NEO4J_DIR/logs"

if [ "$NEO4J_CHOWN" -eq 1 ]; then
    # 新目录可能由 root 创建，导入前统一为 Neo4j 运行用户的 UID/GID。
    MSYS_NO_PATHCONV=1 MSYS2_ARG_CONV_EXCL='*' docker run --rm --user 0:0 \
        -v "$NEO4J_DIR:/neo4j-host" --entrypoint chown "$NEO4J_IMAGE" \
        -R "$QONTOLOGY_NEO4J_UID:$QONTOLOGY_NEO4J_GID" /neo4j-host
fi

echo "   → 正在导入 neo4j.dump..."
# Git Bash 会自动转换 /data 等容器路径；关闭参数转换后原样传给 Docker。
# 直接运行 neo4j-admin，并使用 Neo4j 用户写入数据。
MSYS_NO_PATHCONV=1 MSYS2_ARG_CONV_EXCL='*' docker run --rm --user "$QONTOLOGY_NEO4J_UID:$QONTOLOGY_NEO4J_GID" \
    -v "$NEO4J_DATA:/data" \
    -v "$NEO4J_DUMP:/dump/neo4j.dump:ro" \
    --entrypoint neo4j-admin "$NEO4J_IMAGE" \
    load --database=neo4j --from=/dump/neo4j.dump --force

echo "   → 启动 Neo4j 服务并等待健康检查..."
compose_up 600 neo4j

# 导入后必须检查节点数量，防止空 dump 或残留空库被当成成功。
NODE_COUNT=$(compose exec -T neo4j cypher-shell -u neo4j -p InC3tmU4bijT4vkl \
    'MATCH (n) RETURN count(n)' 2>/dev/null | awk 'NR==2 {gsub(/[^0-9]/, "", $0); print; exit}')
[ -n "$NODE_COUNT" ] && [ "$NODE_COUNT" -gt 0 ] || { echo "❌ Neo4j 导入后没有节点"; exit 1; }

echo "✅ 阶段 C 完成：Neo4j 已重置，共 ${NODE_COUNT} 个节点"
echo "----------------------------------------"

# ==================================================================
# 阶段 D: 从固定初始快照重置 Weaviate
# ==================================================================
echo "🔄 阶段 D: 从 weaviate-init 恢复 Weaviate 数据"
WEAVIATE_DATA="$COMPOSE_DIR/qOntology/weaviate"
WEAVIATE_INIT="$COMPOSE_DIR/qOntology/weaviate-init"
[ -f "$WEAVIATE_INIT/raft/raft.db" ] && \
    [ -f "$WEAVIATE_INIT/schema.db" ] \
    || { echo "❌ Weaviate 初始备份不完整，保留现有运行数据"; exit 1; }
[ ! -L "$WEAVIATE_DATA" ] || { echo "❌ Weaviate 运行目录不能是符号链接"; exit 1; }
MSYS_NO_PATHCONV=1 MSYS2_ARG_CONV_EXCL='*' docker run --rm --user 0:0 \
    -v "$COMPOSE_DIR/qOntology:/package" --entrypoint sh "$NEO4J_IMAGE" \
    -c 'rm -rf -- /package/weaviate'
mkdir -p -- "$WEAVIATE_DATA"
sh "$COMPOSE_DIR/qontology.sh" restore-weaviate
echo "✅ 阶段 D 完成：Weaviate 已恢复初始向量数据"
echo "----------------------------------------"

# ==================================================================
# 阶段 E: 重置 upload 数据
# ==================================================================
echo "🔄 阶段 E: 重置 upload 数据"

# 只清理 upload 目录，不影响 server 下的配置文件和日志目录。
rm -rf ./qOntology/server/upload
mkdir -p ./qOntology/server/upload

# 部署包存在 upload-init 时复制初始文件；不存在时保留空目录。
if [ -d ./qOntology/server/upload-init ]; then
    cp -R ./qOntology/server/upload-init/. ./qOntology/server/upload/
fi

echo "✅ 阶段 E 完成：upload 数据已初始化"
echo "----------------------------------------"

# ==================================================================
# 启动 qOntology API + 智能等待 + 启动 Nginx
# ==================================================================

# Compose 中 Nginx 依赖 API healthy；这里显式分阶段启动，输出更直观。
echo "   → 启动 qOntology API 服务..."
compose_up 800 qontology-api

echo "   → API 已通过健康检查，启动 Nginx 网关..."
compose_up 300 nginx

# ==================================================================
# 完成提示
# ==================================================================
echo "🎉 系统重置成功！所有组件已恢复初始状态。"
echo "   Neo4j 节点数：${NODE_COUNT}"
