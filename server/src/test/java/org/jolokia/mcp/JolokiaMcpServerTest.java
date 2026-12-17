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

import jakarta.inject.Inject;

import io.quarkiverse.mcp.server.TextContent;
import io.quarkiverse.mcp.server.ToolResponse;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@TestProfile(JettyTestResource.class)
@QuarkusTestResource(JettyTestResource.class)
class JolokiaMcpServerTest {

    private static final String MEMORY = "java.lang:type=Memory";
    private static final String OPERATING_SYSTEM = "java.lang:type=OperatingSystem";

    @Inject
    JolokiaMcpServer mcpServer;

    private static String text(ToolResponse response) {
        assertNotNull(response.content());
        assertFalse(response.content().isEmpty());
        return response.content().get(0).asText().text();
    }

    @Test
    void testListMBeans() {
        var response = mcpServer.listMBeans();
        assertFalse(response.isError());
        assertFalse(response.content().isEmpty());
        assertTrue(response.content().stream()
            .map(c -> ((TextContent) c).text())
            .anyMatch(MEMORY::equals));
    }

    @Test
    void testListMBeanOperations() {
        var response = mcpServer.listMBeanOperations(MEMORY);
        assertFalse(response.isError());
        assertTrue(text(response).contains("gc"));
    }

    @Test
    void testListMBeanAttributes() {
        var response = mcpServer.listMBeanAttributes(MEMORY);
        assertFalse(response.isError());
        assertTrue(text(response).contains("HeapMemoryUsage"));
    }

    @Test
    void testReadMBeanAttribute() {
        var response = mcpServer.readMBeanAttribute(OPERATING_SYSTEM, "Name");
        assertFalse(response.isError());
        assertEquals(System.getProperty("os.name"), text(response));
    }

    @Test
    void testReadMBeanAttributeError() {
        var response = mcpServer.readMBeanAttribute(MEMORY, "NoSuchAttribute");
        assertTrue(response.isError());
    }

    @Test
    void testReadMBeanAttributeMalformedMBeanName() {
        var response = mcpServer.readMBeanAttribute("not a valid mbean name", "Name");
        assertTrue(response.isError());
    }

    @Test
    void testWriteMBeanAttribute() {
        // Make sure the initial state is false regardless of other tests
        assertFalse(mcpServer.writeMBeanAttribute(MEMORY, "Verbose", false).isError());
        assertEquals("false", text(mcpServer.readMBeanAttribute(MEMORY, "Verbose")));

        var response = mcpServer.writeMBeanAttribute(MEMORY, "Verbose", true);
        assertFalse(response.isError());
        // Jolokia write returns the previous value
        assertEquals("false", text(response));

        assertEquals("true", text(mcpServer.readMBeanAttribute(MEMORY, "Verbose")));
    }

    @Test
    void testWriteMBeanAttributeError() {
        var response = mcpServer.writeMBeanAttribute(MEMORY, "NoSuchAttribute", true);
        assertTrue(response.isError());
    }

    @Test
    void testExecuteMBeanOperation() {
        var response = mcpServer.executeMBeanOperation(MEMORY, "gc");
        assertFalse(response.isError());
        assertEquals("null", text(response));
    }

    @Test
    void testExecuteMBeanOperationError() {
        var response = mcpServer.executeMBeanOperation(MEMORY, "noSuchOperation");
        assertTrue(response.isError());
    }
}
