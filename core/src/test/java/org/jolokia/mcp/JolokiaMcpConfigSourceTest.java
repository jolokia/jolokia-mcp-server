/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.jolokia.mcp;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JolokiaMcpConfigSourceTest {

    private static final String HTTP_HOST_ENABLED = "quarkus.http.host-enabled";
    private static final String HTTP_PORT = "quarkus.http.port";
    private static final String STDIO_ENABLED = "quarkus.mcp.server.stdio.enabled";
    private static final String MCP_URL = "jolokia.mcp.url";
    private static final String MCP_METHOD = "jolokia.mcp.preferred-http-method";

    private final JolokiaMcpConfigSource source = new JolokiaMcpConfigSource();

    /**
     * The configuration is held in a static map, so it must be cleared to isolate the tests.
     */
    @BeforeEach
    void clearConfiguration() {
        JolokiaMcpConfigSource.configuration.clear();
    }

    @Test
    void testDefaultsToStdio() {
        JolokiaMcpConfigSource.setup();

        assertEquals("false", source.getValue(HTTP_HOST_ENABLED));
        assertEquals("true", source.getValue(STDIO_ENABLED));
        assertNull(source.getValue(MCP_URL));
        assertNull(source.getValue(HTTP_PORT));
    }

    @Test
    void testPositionalArgumentIsUrl() {
        JolokiaMcpConfigSource.setup("http://localhost:8778/jolokia");

        assertEquals("http://localhost:8778/jolokia", source.getValue(MCP_URL));
    }

    @Test
    void testFirstPositionalArgumentWins() {
        JolokiaMcpConfigSource.setup("http://first/jolokia", "http://second/jolokia");

        assertEquals("http://first/jolokia", source.getValue(MCP_URL));
    }

    @Test
    void testOptionsAreNotTreatedAsUrl() {
        JolokiaMcpConfigSource.setup("--http", "-x", "http://localhost:8778/jolokia");

        assertEquals("http://localhost:8778/jolokia", source.getValue(MCP_URL));
    }

    @Test
    void testHttpEnablesHttpTransportAndDisablesStdio() {
        JolokiaMcpConfigSource.setup("--http");

        assertEquals("true", source.getValue(HTTP_HOST_ENABLED));
        assertEquals("false", source.getValue(STDIO_ENABLED));
    }

    @Test
    void testHttpFalseKeepsStdio() {
        JolokiaMcpConfigSource.setup("--http=false");

        assertEquals("false", source.getValue(HTTP_HOST_ENABLED));
        assertEquals("true", source.getValue(STDIO_ENABLED));
    }

    @Test
    void testSseIsBackwardCompatibleAliasOfHttp() {
        JolokiaMcpConfigSource.setup("--sse");

        assertEquals("true", source.getValue(HTTP_HOST_ENABLED));
        assertEquals("false", source.getValue(STDIO_ENABLED));
    }

    @Test
    void testPortSetsQuarkusPortAndEnablesHttp() {
        JolokiaMcpConfigSource.setup("--port=9000");

        assertEquals("9000", source.getValue(HTTP_PORT));
        assertEquals("true", source.getValue(HTTP_HOST_ENABLED));
        assertEquals("false", source.getValue(STDIO_ENABLED));
    }

    @Test
    void testDashDPortPrecedesPortOption() {
        JolokiaMcpConfigSource.setup("-Dquarkus.http.port=1234", "--port=9000");

        assertEquals("1234", source.getValue(HTTP_PORT));
    }

    @Test
    void testInvalidPortIsRejected() {
        assertThrows(NumberFormatException.class, () -> JolokiaMcpConfigSource.setup("--port=abc"));
    }

    @Test
    void testMethodSetsPreferredHttpMethod() {
        JolokiaMcpConfigSource.setup("--method=GET");

        assertEquals("GET", source.getValue(MCP_METHOD));
    }

    @Test
    void testDashDMethodPrecedesMethodOption() {
        JolokiaMcpConfigSource.setup("-Djolokia.mcp.preferred-http-method=POST", "--method=GET");

        assertEquals("POST", source.getValue(MCP_METHOD));
    }

    @Test
    void testSetupWithMapAndHttpSetup() {
        JolokiaMcpConfigSource.setup(Map.of(HTTP_PORT, "8779", "http", "true"), true);

        assertEquals("8779", source.getValue(HTTP_PORT));
        assertEquals("true", source.getValue(HTTP_HOST_ENABLED));
        assertEquals("false", source.getValue(STDIO_ENABLED));
    }

    @Test
    void testSetupWithMapWithoutHttpSetup() {
        JolokiaMcpConfigSource.setup(Map.of(HTTP_PORT, "8779"), false);

        assertEquals("8779", source.getValue(HTTP_PORT));
        assertNull(source.getValue(HTTP_HOST_ENABLED));
        assertNull(source.getValue(STDIO_ENABLED));
    }

    @Test
    void testPropertyNames() {
        JolokiaMcpConfigSource.setup("--port=9000", "http://localhost:8778/jolokia");

        var names = source.getPropertyNames();
        assertTrue(names.contains(HTTP_PORT));
        assertTrue(names.contains(MCP_URL));
    }

    @Test
    void testOrdinalAndName() {
        assertEquals(275, source.getOrdinal());
        assertEquals("JolokiaMcpConfigSource", source.getName());
    }
}
