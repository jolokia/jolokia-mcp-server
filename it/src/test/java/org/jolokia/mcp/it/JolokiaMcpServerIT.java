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
package org.jolokia.mcp.it;

import java.net.URI;
import java.util.Map;

import io.quarkiverse.mcp.server.test.McpAssured;
import io.quarkiverse.mcp.server.test.McpAssured.McpStreamableTestClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JolokiaMcpServerIT {

    private static final String DEFAULT_BASE_URI = "http://localhost:8080";

    /** The Camel context MBean (with the "State" attribute) of the sample Camel application. */
    private static final String CAMEL_MBEAN = "org.apache.camel:context=test,type=context,name=\"test\"";

    /** The MBean (with the "State" attribute) of the sample {@link App}. */
    private static final String APP_MBEAN = App.MBEAN_NAME;

    private McpStreamableTestClient client;

    /**
     * The MBean under test, from which the tests read the "State" attribute.
     * It is {@link #APP_MBEAN} if the target is the sample {@link App} (JVM agent),
     * otherwise {@link #CAMEL_MBEAN} (standalone with the sample Camel application).
     */
    private String targetMBean;

    @BeforeEach
    void setUp() {
        String baseUri = System.getProperty("mcp.url", DEFAULT_BASE_URI);
        client = McpAssured.newStreamableClient()
                .setBaseUri(URI.create(baseUri))
                .build()
                .connect();
        client.when()
                .toolsCall("listMBeans", Map.of(), response -> {
                    var mbeans = response.content().stream()
                            .map(c -> c.asText().text())
                            .toList();
                    targetMBean = mbeans.contains(APP_MBEAN) ? APP_MBEAN : CAMEL_MBEAN;
                })
                .thenAssertResults();
    }

    @AfterEach
    void tearDown() {
        if (client != null) {
            client.disconnect();
        }
    }

    @Test
    void testToolsList() {
        client.when()
                .toolsList(page -> {
                    assertEquals(6, page.size());
                    assertNotNull(page.findByName("listMBeans"));
                    assertNotNull(page.findByName("listMBeanOperations"));
                    assertNotNull(page.findByName("listMBeanAttributes"));
                    assertNotNull(page.findByName("readMBeanAttribute"));
                    assertNotNull(page.findByName("writeMBeanAttribute"));
                    assertNotNull(page.findByName("executeMBeanOperation"));
                })
                .thenAssertResults();
    }

    @Test
    void testE2EScenario() {
        client.when()
                .toolsCall("listMBeans", Map.of(), response -> {
                    assertFalse(response.isError());
                    var mbeans = response.content().stream()
                            .map(c -> c.asText().text())
                            .toList();
                    assertTrue(mbeans.stream().anyMatch(name -> name.startsWith("java.lang:type=Runtime")));
                    assertTrue(mbeans.contains(targetMBean));
                })
                .toolsCall(
                        "readMBeanAttribute",
                        Map.of(
                                "mbean", "java.lang:type=Runtime",
                                "attribute", "VmName"),
                        response -> {
                            assertFalse(response.isError());
                            assertTrue(response.firstContent().asText().text().contains("VM"));
                        })
                .toolsCall("readMBeanAttribute", Map.of("mbean", targetMBean, "attribute", "State"), response -> {
                    assertFalse(response.isError());
                    assertEquals("Started", response.firstContent().asText().text());
                })
                .toolsCall("listMBeanAttributes", Map.of("mbean", "java.lang:type=Runtime"), response -> {
                    assertFalse(response.isError());
                    assertTrue(response.firstContent().asText().text().contains("VmName"));
                })
                .toolsCall("listMBeanOperations", Map.of("mbean", "java.lang:type=Memory"), response -> {
                    assertFalse(response.isError());
                    assertTrue(response.firstContent().asText().text().contains("gc"));
                })
                .toolsCall(
                        "executeMBeanOperation",
                        Map.of(
                                "mbean", "java.lang:type=Memory",
                                "operation", "gc",
                                "args", new Object[] {}),
                        response -> {
                            assertFalse(response.isError());
                        })
                .thenAssertResults();
    }
}
