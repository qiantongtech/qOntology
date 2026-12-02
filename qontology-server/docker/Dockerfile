# This file is part of qOntology.
#
# Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.
#
# Use, reproduction, modification, and distribution of this file are
# subject to the terms of the LICENSE file in the project root directory.
#
# For both commercial and non-commercial use, you must comply with the
# requirements in LICENSE to retain the qOntology logo, copyright notices,
# license notices, and attribution information. Any removal, concealment,
# obscuring, replacement, or modification of such marks or notices requires
# a separate commercial license obtained in advance from
# Jiangsu Qiantong Technology Co., Ltd.
#
# When reproducing, modifying, or distributing this file or derivative
# source code, you must retain this file header notice in its entirety.
#
# This notice is a summary of the license terms. The LICENSE file governs
# the specific rights and obligations.
#
# Commercial licensing inquiries: https://docs.qontology.cn/business/policy.html

FROM crpi-kf13onfj0v8f6jax.cn-shanghai.personal.cr.aliyuncs.com/qiantongkeji/eclipse-temurin:17-jre

# 设置 UTF-8 环境（关键！）
ENV LANG=C.UTF-8 \
    LC_ALL=C.UTF-8

# ====== 代理（仅构建阶段用）======
#ARG http_proxy
#ARG https_proxy
#ENV http_proxy=$http_proxy
#ENV https_proxy=$https_proxy

# 设置时区和应用目录
ENV TZ=Asia/Shanghai \
    APP_HOME=/usr/app/jar

RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime \
 && echo $TZ > /etc/timezone \
 && mkdir -p $APP_HOME

WORKDIR $APP_HOME

# 拷贝产物
COPY ./target/*.jar ./qontology.jar

EXPOSE 8097

ENTRYPOINT ["java", "-Xms512m", "-Xmx2g", "-Dspring.profiles.active=prod", "-jar", "qontology.jar"]
CMD ["--server.port=8097"]
