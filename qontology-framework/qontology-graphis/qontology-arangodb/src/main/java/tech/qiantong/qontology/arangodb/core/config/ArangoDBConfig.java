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

package tech.qiantong.qontology.arangodb.core.config;

import com.arangodb.ArangoDB;
import com.arangodb.springframework.annotation.EnableArangoRepositories;
import com.arangodb.springframework.config.ArangoConfiguration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

/**
 * @author wang
 */
@Configuration
@EnableArangoRepositories(basePackages = "tech.qiantong.**.arangodb.repository")
@ConditionalOnProperty(prefix = "graphis", name = "type", havingValue="arangodb")
public class ArangoDBConfig implements ArangoConfiguration {

    @Value("${arangodb.host}")
    private String host;
    @Value("${arangodb.port}")
    private int port;
    @Value("${arangodb.user}")
    private String username;
    @Value("${arangodb.password}")
    private String password;
    @Value("${arangodb.database}")
    private String database;

    @Override
    public ArangoDB.Builder arango() {
        return new ArangoDB.Builder().host(host, port).user(username).password(password);
    }

    @Override
    public String database() {
        return database;
    }
}
