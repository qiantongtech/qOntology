#!/bin/sh
# qOntology Docker 管理脚本，兼容 Linux/macOS 的 POSIX sh。
set -eu
SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd -P)
# Compose 项目名默认使用 qontology，可通过环境变量覆盖。
PROJECT_NAME=${QONTOLOGY_PROJECT_NAME:-qontology}
OFFLINE=0
FORCE=0
COMPOSE_KIND=plugin
COMPOSE_LEGACY=0
fail() { printf '错误：%s\n' "$*" >&2; exit 1; }
warn() { printf '警告：%s\n' "$*" >&2; }
set_neo4j_user() {
    neo4j_host_user=$(id -un)
    QONTOLOGY_NEO4J_UID=$(id -u)
    QONTOLOGY_NEO4J_GID=$(id -g)
    if [ "$QONTOLOGY_NEO4J_UID" -eq 0 ]; then
        # 镜像以 root 启动时会切换为内部 neo4j 用户。
        neo4j_host_user=neo4j
        QONTOLOGY_NEO4J_UID=7474
        QONTOLOGY_NEO4J_GID=7474
    fi
    export QONTOLOGY_NEO4J_UID QONTOLOGY_NEO4J_GID
}
# 打印脚本支持的管理命令和选项。
usage() {
    cat <<'HELP'
用法：sh qontology.sh <命令> [选项]
Windows 请双击 start-all.bat 启动，uninstall.bat 完整卸载。
  start [--offline] [--force]  检查环境、使用本地镜像并按需拉取后启动
  doctor [--force]            检查环境、配置、部署文件、资源及端口
  check-images               逐个检查远程镜像，汇总无法访问的镜像
  status | logs | stop | restart
  restore-weaviate             从初始备份恢复空的 Weaviate 运行目录（供 reset.sh 调用）
  uninstall                  确认后删除容器和网络，保留数据卷及挂载数据
--offline 仅使用本地镜像，启动时禁止拉取
--force 仅放行 CPU/内存不足；不会跳过配置、端口、缺失文件检查
可在任意目录执行；QONTOLOGY_PROJECT_NAME 可覆盖默认项目名 qontology。
Neo4j 使用当前非 root 用户的 UID/GID；root 启动时使用镜像内部 neo4j 用户。
HELP
}
version_ge() {
    awk -v a="$1" -v b="$2" 'BEGIN {split(a,x,".");split(b,y,".");for(i=1;i<=3;i++){if(x[i]+0>y[i]+0)exit 0;if(x[i]+0<y[i]+0)exit 1}exit 0}'
}
# 同时兼容 Docker Compose v2 插件和旧版 docker-compose 命令。
compose() {
    if [ "$COMPOSE_KIND" = plugin ]; then docker compose "$@"; else docker-compose "$@"; fi
}
# 所有 Compose 操作统一使用脚本目录、.env、项目名和 all profile。
stack() {
    if [ "$COMPOSE_LEGACY" -eq 1 ]; then
        # Compose 2.6 不支持 include，直接合并已有的两个服务文件。
        compose --project-directory "$SCRIPT_DIR" --env-file "$SCRIPT_DIR/.env" -p "$PROJECT_NAME" \
            -f "$SCRIPT_DIR/docker-compose-base.yml" -f "$SCRIPT_DIR/docker-compose-qontology.yml" \
            --profile all "$@"
    else
        compose --project-directory "$SCRIPT_DIR" --env-file "$SCRIPT_DIR/.env" -p "$PROJECT_NAME" \
            -f "$SCRIPT_DIR/docker-compose.yml" --profile all "$@"
    fi
}
# 旧版 Compose 不支持 up 的 --pull/--wait 参数；镜像已在启动前逐个准备。
stack_up() {
    wait_seconds=$1
    shift
    if [ "$COMPOSE_LEGACY" -eq 0 ]; then
        stack up -d --pull never --wait --wait-timeout "$wait_seconds" "$@"
        return
    fi
    stack up -d "$@" || return 1
    if [ "$#" -gt 0 ]; then
        services="$*"
    else
        services=$(stack config --services) || return 1
    fi
    deadline=$(($(date +%s) + wait_seconds))
    while :; do
        ready=1
        for service in $services; do
            container=$(stack ps -a -q "$service") || return 1
            if [ -z "$container" ]; then
                ready=0
                continue
            fi
            state=$(docker inspect --format '{{.State.Status}} {{if .State.Health}}{{.State.Health.Status}}{{end}}' "$container") || return 1
            case "$state" in
                'running healthy'|'running ') ;;
                'exited '*|'dead '*|'running unhealthy')
                    warn "服务 $service 状态异常：$state"
                    return 1;;
                *) ready=0;;
            esac
        done
        [ "$ready" -eq 0 ] || return 0
        [ "$(date +%s)" -lt "$deadline" ] || { warn "服务在 $wait_seconds 秒内未全部就绪。"; return 1; }
        sleep 5
    done
}
# 仅读取预检所需的配置；shell 环境变量优先，不执行 .env 中的内容。
config_value() {
    case "$1" in
        DB_TYPE) [ "${DB_TYPE+x}" != x ] || { printf '%s\n' "$DB_TYPE"; return; } ;;
        EXPOSE_NGINX_PORT) [ "${EXPOSE_NGINX_PORT+x}" != x ] || { printf '%s\n' "$EXPOSE_NGINX_PORT"; return; } ;;
        EXPOSE_REDIS_PORT) [ "${EXPOSE_REDIS_PORT+x}" != x ] || { printf '%s\n' "$EXPOSE_REDIS_PORT"; return; } ;;
        EXPOSE_WEAVIATE_PORT) [ "${EXPOSE_WEAVIATE_PORT+x}" != x ] || { printf '%s\n' "$EXPOSE_WEAVIATE_PORT"; return; } ;;
        QONTOLOGY_WEAVIATE_API_KEY) [ "${QONTOLOGY_WEAVIATE_API_KEY+x}" != x ] || { printf '%s\n' "$QONTOLOGY_WEAVIATE_API_KEY"; return; } ;;
        *) fail "不支持读取配置项：$1" ;;
    esac
    awk -v key="$1" '
        {
            sub(/\r$/, "")
            pos = index($0, "=")
            if (!pos) next
            name = substr($0, 1, pos - 1)
            gsub(/^[[:space:]]+|[[:space:]]+$/, "", name)
            if (name != key) next
            value = substr($0, pos + 1)
            sub(/[[:space:]]+#.*$/, "", value)
            gsub(/^[[:space:]]+|[[:space:]]+$/, "", value)
            quote = substr(value, 1, 1)
            if ((quote == "\"" || quote == sprintf("%c", 39)) && substr(value, length(value), 1) == quote)
                value = substr(value, 2, length(value) - 2)
            result = value
            found = 1
        }
        END { if (found) print result }
    ' "$SCRIPT_DIR/.env"
}
require_file() { [ -f "$SCRIPT_DIR/$1" ] || fail "部署包缺少文件：$1"; }
# 检查 Docker、Compose 版本、运行模式及部署配置。
init() {
    case "$PROJECT_NAME" in ''|[!a-z0-9]*|*[!a-z0-9_-]*) fail '项目名必须以小写字母或数字开头，仅可包含小写字母、数字、下划线、连字符。';; esac
    set_neo4j_user
    command -v docker >/dev/null 2>&1 || fail '未安装 Docker，请安装 Docker Engine 或 Docker Desktop。'
    if docker compose version >/dev/null 2>&1; then COMPOSE_KIND=plugin
    elif command -v docker-compose >/dev/null 2>&1; then COMPOSE_KIND=standalone
    else fail '未安装 Docker Compose v2（最低 2.6.0）。'; fi
    version=$(compose version --short | sed 's/^v//;s/[^0-9.].*$//')
    version_ge "$version" 2.6.0 || fail "Compose $version 过旧，最低需要 2.6.0。"
    if ! version_ge "$version" 2.20.2; then
        COMPOSE_LEGACY=1
    fi
    docker info >/dev/null 2>&1 || fail '无法连接 Docker，请启动 Docker 并检查当前用户权限。'
    engine=$(docker version --format '{{.Server.Version}}')
    version_ge "$engine" 20.10.0 || fail 'Docker Engine 最低需要 20.10.0。'
    [ "$(docker info --format '{{.OSType}}')" = linux ] || fail '请切换到 Linux 容器模式。'
    context=$(docker context show)
    endpoint=${DOCKER_HOST:-$(docker context inspect "$context" --format '{{.Endpoints.docker.Host}}')}
    case "$endpoint" in ssh://*|tcp://*|http://*|https://*) fail '当前 Docker 指向远程主机。请在部署主机上执行，绑定挂载依赖该主机的文件。';; esac
    require_file .env
    stack config --quiet || fail 'Compose 配置无效，请检查 .env 和 compose 文件。'
    db=$(config_value DB_TYPE)
    [ "${db:-mysql}" = mysql ] || fail '该部署仅支持 MySQL，不支持 DB_TYPE 切换。'
}
# 检查所有运行时必须挂载的配置、SQL、前端文件和 Neo4j dump。
check_package() {
    for file in qOntology/nginx/dist/index.html qOntology/nginx/nginx.conf qOntology/nginx/sites/qontology.conf qOntology/server/application.yml qOntology/server/application-prod.yml qOntology/server/application-ai-prod.yml qOntology/mysql/conf.d/my.cnf qOntology/mysql/init/init-system.sql qOntology/mysql/init/init-show.sql qOntology/neo4j/neo4j.dump; do
        require_file "$file"
    done
    require_file qOntology/weaviate-init/raft/raft.db
    require_file qOntology/weaviate-init/schema.db
    printf '部署文件检查通过。\n'
}

# 首次启动时复制固定原始快照；已有运行目录保留后续变更。
init_weaviate_backup() {
    live="$SCRIPT_DIR/qOntology/weaviate"
    seed="$SCRIPT_DIR/qOntology/weaviate-init"
    [ -f "$live/raft/raft.db" ] && [ -f "$live/schema.db" ] && return 0
    [ ! -L "$live" ] || fail 'Weaviate 运行目录不能是符号链接。'
    mkdir -p "$live"
    [ -z "$(find "$live" -mindepth 1 -print -quit)" ] || fail 'Weaviate 运行目录已有不完整数据，请备份并检查。'
    cp -R "$seed/." "$live/" || fail '复制 Weaviate 初始快照失败。'
    stack_up 180 weaviate || fail 'Weaviate 初始快照启动失败。'
    command -v curl >/dev/null 2>&1 || fail '验证 Weaviate 初始数据需要 curl。'
    key=$(config_value QONTOLOGY_WEAVIATE_API_KEY)
    [ -n "$key" ] || fail '缺少 QONTOLOGY_WEAVIATE_API_KEY。'
    port=$(config_value EXPOSE_WEAVIATE_PORT)
    base="http://127.0.0.1:${port:-18080}"
    query=$(curl -fsS -X POST -H "Authorization: Bearer $key" -H 'Content-Type: application/json' \
        --data '{"query":"{ Aggregate { SpringAiWeaviate { meta { count } } } }"}' "$base/v1/graphql") \
        || fail '无法查询 Weaviate 初始向量。'
    printf '%s' "$query" | grep -Eq '"count"[[:space:]]*:[[:space:]]*154' \
        || fail '初始向量数量不是预期的 154 条。'
    printf 'Weaviate 初始快照已加载并验证：154 条向量。\n'
}
# 检查 Docker CPU、内存、磁盘空间和 CPU 架构。
check_resources() {
    cpu=$(docker info --format '{{.NCPU}}')
    memory=$(docker info --format '{{.MemTotal}}')
    if [ "$cpu" -lt 4 ] || [ "$memory" -lt 6442450944 ]; then
        [ "$FORCE" -eq 1 ] || fail 'Docker 资源低于建议的 4 CPU / 6 GiB；可用 --force 放行资源检查。'
        warn '已放行资源不足，可能导致服务启动失败。'
    fi
    free_kb=$(df -Pk "$SCRIPT_DIR" | awk 'NR==2 {print $4}')
    [ "${free_kb:-0}" -ge 20971520 ] || warn '部署目录剩余空间不足 20 GiB，请同时检查 Docker 数据盘。'
    arch=$(docker info --format '{{.Architecture}}')
    case "$arch" in arm64|aarch64) warn '当前为 ARM：默认 MySQL 5.7 使用 linux/amd64，需要模拟支持；拉取成功并不代表可以运行。';; esac
}
# 检查宿主机端口是否已经被其他项目或进程占用。
host_listening() {
    if command -v lsof >/dev/null 2>&1; then lsof -nP -iTCP:"$1" -sTCP:LISTEN >/dev/null 2>&1
    elif command -v ss >/dev/null 2>&1; then ss -ltn | awk -v p=":$1" '$4 ~ p"$" {found=1} END {exit !found}'
    else return 1; fi
}
check_ports() {
    # 三个端口来自 .env，其余为当前 Compose 固定映射。
    nginx=$(config_value EXPOSE_NGINX_PORT)
    redis=$(config_value EXPOSE_REDIS_PORT)
    weaviate=$(config_value EXPOSE_WEAVIATE_PORT)
    for port in "${nginx:-80}" "${redis:-6379}" "${weaviate:-18080}" 33067 17474 17687 8017; do
        owners=$(docker ps --filter "publish=$port" --format '{{.Label "com.docker.compose.project"}}')
        if [ -n "$owners" ]; then
            for owner in $owners; do [ "$owner" = "$PROJECT_NAME" ] || fail "端口 $port 已被其他 Docker 项目占用。"; done
        elif host_listening "$port"; then fail "端口 $port 已被宿主机进程占用。"; fi
    done
    if ! command -v lsof >/dev/null 2>&1 && ! command -v ss >/dev/null 2>&1; then warn '缺少 lsof/ss，未检查宿主机进程端口占用；Docker 容器端口已检查。'; fi
    printf '端口检查通过。\n'
}
preflight() { check_package; check_resources; check_ports; }
# 离线模式检查本地镜像；在线检查远程仓库是否可以访问。
check_images() {
    missing=0
    images=$(stack config --images | sort -u)
    [ -n "$images" ] || fail '配置未包含任何镜像。'
    for image in $images; do
        if [ "$OFFLINE" -eq 1 ]; then
            if ! docker image inspect "$image" >/dev/null 2>&1; then
                warn "缺少本地镜像：$image"; missing=1
            fi
        elif ! docker manifest inspect "$image" >/dev/null 2>&1; then
            warn "镜像无法访问（缺失、权限或网络问题）：$image"; missing=1
        else printf '镜像可访问：%s\n' "$image"; fi
    done
    [ "$missing" -eq 0 ] || fail '以上镜像检查失败；请检查标签、仓库登录和网络，或导入离线镜像。'
}
# 按完整镜像名检查本地缓存，仅拉取缺失镜像，包括 latest 标签。
prepare_online_images() {
    images=$(stack config --images | sort -u)
    [ -n "$images" ] || fail '配置未包含任何镜像。'
    for image in $images; do
        if docker image inspect "$image" >/dev/null 2>&1; then
            printf '使用本地镜像：%s\n' "$image"
            continue
        fi
        attempt=1
        until docker pull "$image"; do
            [ "$attempt" -lt 3 ] || fail "镜像拉取失败：$image；请检查仓库权限、网络和 CPU 架构。"
            attempt=$((attempt + 1))
            printf '准备重试拉取 %s（%s/3）...\n' "$image" "$attempt"
            sleep 3
        done
    done
}
neo4j_directory_owner() {
    stat -c '%u:%g' "$1" 2>/dev/null || stat -f '%u:%g' "$1"
}
# 仅在挂载目录属主不匹配时停服务并迁移旧数据，不删除数据库文件。
ensure_neo4j_ownership() {
    needs_chown=0
    [ ! -L "$dump_dir" ] || fail "Neo4j 目录不能是符号链接：$dump_dir"
    owner=$(neo4j_directory_owner "$dump_dir") || fail "无法读取目录属主：$dump_dir"
    [ "$owner" = "$QONTOLOGY_NEO4J_UID:$QONTOLOGY_NEO4J_GID" ] || needs_chown=1
    if [ -f "$dump_file" ]; then
        owner=$(neo4j_directory_owner "$dump_file") || fail "无法读取文件属主：$dump_file"
        [ "$owner" = "$QONTOLOGY_NEO4J_UID:$QONTOLOGY_NEO4J_GID" ] || needs_chown=1
    fi
    for dir in "$dump_dir/data" "$dump_dir/logs" "$dump_dir/conf"; do
        [ ! -L "$dir" ] || fail "Neo4j 挂载目录不能是符号链接：$dir"
        if [ ! -d "$dir" ]; then
            needs_chown=1
        else
            owner=$(neo4j_directory_owner "$dir") || fail "无法读取目录属主：$dir"
            [ "$owner" = "$QONTOLOGY_NEO4J_UID:$QONTOLOGY_NEO4J_GID" ] || needs_chown=1
        fi
    done
    [ "$needs_chown" -eq 1 ] || return 0
    printf '正在将 Neo4j 挂载目录迁移至 %s（%s:%s）...\n' "$neo4j_host_user" "$QONTOLOGY_NEO4J_UID" "$QONTOLOGY_NEO4J_GID"
    stack stop nginx qontology-api neo4j
    MSYS_NO_PATHCONV=1 MSYS2_ARG_CONV_EXCL='*' docker run --rm --user 0:0 \
        -v "$dump_dir:/neo4j-host" --entrypoint /bin/sh "$neo4j_image" \
        -c 'mkdir -p /neo4j-host/data /neo4j-host/logs /neo4j-host/conf && chown -R "$1" /neo4j-host' \
        sh "$QONTOLOGY_NEO4J_UID:$QONTOLOGY_NEO4J_GID" \
        || fail '无法迁移 Neo4j 目录属主，服务未启动。'
}
# 仅在 Neo4j 数据库目录不存在时，从完整 dump 执行首次初始化。
init_neo4j_dump() {
    dump_dir="$SCRIPT_DIR/qOntology/neo4j"
    data_dir="$dump_dir/data"
    dump_file="$dump_dir/neo4j.dump"
    neo4j_image=$(stack config --images | awk '/neo4j:4[.]4[.]40$/ {print; exit}')
    [ -n "$neo4j_image" ] || fail '无法从 Compose 配置解析 Neo4j 镜像。'
    ensure_neo4j_ownership
    [ -d "$data_dir/databases/neo4j" ] && return
    [ -f "$dump_file" ] || fail '首次初始化缺少 qOntology/neo4j/neo4j.dump。'
    printf '\n检测到 neo4j.dump，正在初始化 Neo4j 数据...\n'
    # 禁止 Git Bash 转换容器内路径，Linux/macOS 下这些环境变量不会影响执行。
    MSYS_NO_PATHCONV=1 MSYS2_ARG_CONV_EXCL='*' docker run --rm --user "$QONTOLOGY_NEO4J_UID:$QONTOLOGY_NEO4J_GID" \
        -v "$data_dir:/data" \
        -v "$dump_file:/dump/neo4j.dump:ro" \
        --entrypoint neo4j-admin "$neo4j_image" \
        load --database=neo4j --from=/dump/neo4j.dump --force \
        || fail 'Neo4j dump 导入失败，未启动服务。'
    printf 'Neo4j dump 初始化完成。\n\n'
}
# 查询运行中 Neo4j 的节点数，用于识别残留空库。
neo4j_node_count() {
    stack exec -T neo4j cypher-shell -u neo4j -p InC3tmU4bijT4vkl \
        'MATCH (n) RETURN count(n)' 2>/dev/null | awk 'NR==2 {gsub(/[^0-9]/, "", $0); print; exit}'
}
# 若数据库目录存在但节点数为 0，则备份空库并重新导入 dump。
verify_neo4j_data() {
    node_count=$(neo4j_node_count)
    [ -n "$node_count" ] || fail '无法读取 Neo4j 节点数量。'
    if [ "$node_count" -gt 0 ]; then
        printf 'Neo4j 数据校验通过：%s 个节点。\n' "$node_count"
        return
    fi

    warn '检测到 Neo4j 数据目录存在但节点数为 0，正在自动重新导入 dump。'
    stack stop nginx qontology-api neo4j
    data_dir="$SCRIPT_DIR/qOntology/neo4j/data"
    backup_dir="$SCRIPT_DIR/qOntology/neo4j/data-empty-backup-$(date +%Y%m%d-%H%M%S)"
    [ ! -e "$data_dir" ] || mv "$data_dir" "$backup_dir"
    mkdir -p "$data_dir"
    init_neo4j_dump
    stack_up 800
    node_count=$(neo4j_node_count)
    [ -n "$node_count" ] && [ "$node_count" -gt 0 ] \
        || fail '重新导入后 Neo4j 仍然没有节点。'
    printf 'Neo4j dump 已重新导入：%s 个节点；原空库备份：%s\n' "$node_count" "$backup_dir"
}
# 完整启动流程：预检、准备镜像、初始化数据、等待健康检查。
start() {
    preflight
    if [ "$OFFLINE" -eq 1 ]; then check_images
    else prepare_online_images
    fi
    init_neo4j_dump
    init_weaviate_backup
    # 即使在线也禁止 up 隐式拉取，确保所有镜像在创建容器前已准备好。
    if ! stack_up 800; then
        stack ps -a
        fail '服务未在 800 秒内就绪，请运行 logs 检查；容器和数据已保留。'
    fi
    verify_neo4j_data
    port=$(config_value EXPOSE_NGINX_PORT)
    printf '容器启动检查通过，访问：http://localhost:%s\n使用 status 查看状态，logs 查看日志。\n' "${port:-80}"
}
# 解析命令行并分发 start/status/logs/restart/uninstall 等操作。
main() {
    action=${1:-help}; [ $# -eq 0 ] || shift
    case "$action" in help|-h|--help) [ $# -eq 0 ] || fail 'help 不接受参数。'; usage; return;;
        start|doctor) for option in "$@"; do
            case "$option" in --offline) [ "$action" = start ] || fail '仅 start 支持 --offline。'; OFFLINE=1;; --force) FORCE=1;; *) fail "未知参数：$option";; esac
        done;;
        check-images|status|logs|stop|restart|restore-weaviate|uninstall) [ $# -eq 0 ] || fail "$action 不接受额外参数。";;
        *) usage; fail "未知命令：$action";; esac
    init
    case "$action" in
        start) start;;
        doctor) preflight; printf '环境诊断通过（未访问镜像仓库），可运行 start。\n';;
        check-images) check_images;;
        status) stack ps -a;;
        logs) stack logs --tail 200;;
        stop) stack stop;;
        restore-weaviate) init_weaviate_backup;;
        restart)
            preflight
            init_neo4j_dump
            stack stop
            init_weaviate_backup
            stack_up 800
            verify_neo4j_data
            printf '已按健康检查依赖顺序重启，请使用 status 和 logs 检查应用状态。\n';;
        uninstall)
            warn '将删除该项目全部容器和网络；保留数据卷及绑定目录，请先备份数据库。'
            printf '请输入 DELETE QONTOLOGY 确认：'
            IFS= read -r confirmation || fail '未收到确认，已取消。'
            [ "$confirmation" = 'DELETE QONTOLOGY' ] || fail '输入不匹配，已取消。'
            stack down;;
    esac
}
main "$@"
