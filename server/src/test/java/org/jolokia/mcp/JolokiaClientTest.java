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

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import jakarta.inject.Inject;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import org.jolokia.client.exception.JolokiaException;
import org.jolokia.client.request.HttpMethod;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.jolokia.mcp.JolokiaClient.toPath;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@TestProfile(JettyTestResource.class)
@QuarkusTestResource(JettyTestResource.class)
class JolokiaClientTest {

    @Inject
    JolokiaClient jolokiaClient;

    /**
     * The injected client is a shared singleton, so restore its default state after each test.
     */
    @AfterEach
    void resetPreferredHttpMethod() {
        jolokiaClient.setPreferredHttpMethod("DEFAULT");
    }

    private static JolokiaClient newClient() {
        return new JolokiaClient("http://localhost:%s/jolokia".formatted(JettyTestResource.port), Optional.empty());
    }

    @Test
    void testList() throws Exception {
        var result = jolokiaClient.listMBeans();
        assertNotNull(result);
        assertFalse(result.isEmpty());
        // Test cache
        var result2 = jolokiaClient.listMBeans();
        assertSame(result, result2);
    }

    @Test
    void testListCacheExpiry() throws Exception {
        var client = newClient();
        // A fresh cache is served as it is, without asking the agent
        var stale = List.of("stale:type=Dummy");
        client.mbeanListCache = new MBeanListCache(stale);
        assertSame(stale, client.listMBeans());

        // An expired cache is discarded and the list is fetched from the agent again
        client.mbeanListCache =
                new MBeanListCache(stale, System.currentTimeMillis() - MBeanListCache.CACHE_TTL_MILLIS - 1);
        var refreshed = client.listMBeans();
        assertTrue(refreshed.contains("java.lang:type=Memory"));
        assertFalse(refreshed.contains("stale:type=Dummy"));
        // ... and the new result is cached
        assertSame(refreshed, client.listMBeans());
    }

    @Test
    void testToPath() {
        assertEquals("java.lang/type=Memory", toPath("java.lang:type=Memory"));
        assertEquals("test/name=\"a!/b!/c\",type=Memory", toPath("test:name=\"a/b/c\",type=Memory"));
    }

    @Test
    void testToPathEdgeCases() {
        // Domain only
        assertEquals("java.lang", toPath("java.lang"));
        // Only the first ':' separates the domain from the properties
        assertEquals("test/name=a:b,type=X", toPath("test:name=a:b,type=X"));
        // The escape character itself is escaped
        assertEquals("test/name=a!!b", toPath("test:name=a!b"));
    }

    @Test
    void testListOperations() throws Exception {
        var operations = jolokiaClient.listOperations("java.lang:type=Memory");
        assertNotNull(operations);
        assertFalse(operations.isEmpty());
    }

    @Test
    void testListAttributes() throws Exception {
        var attributes = jolokiaClient.listAttributes("java.lang:type=Memory");
        assertNotNull(attributes);
        assertFalse(attributes.isEmpty());
    }

    @Test
    void testListOperationsOfUnknownMBean() {
        assertThrows(JolokiaException.class, () -> jolokiaClient.listOperations("no.such.domain:type=Unknown"));
    }

    @Test
    void testListAttributesOfUnknownMBean() {
        assertThrows(JolokiaException.class, () -> jolokiaClient.listAttributes("no.such.domain:type=Unknown"));
    }

    @Test
    void testConnectionFailure() throws Exception {
        // getFreePort() never returns the same port twice, so nothing is listening on this one
        var client =
                new JolokiaClient("http://localhost:%s/jolokia".formatted(TestUtil.getFreePort()), Optional.empty());
        assertThrows(JolokiaException.class, client::listMBeans);
        assertThrows(JolokiaException.class, () -> client.read("java.lang:type=Memory", "Verbose"));
    }

    @Test
    void testRead() throws Exception {
        assertNotNull(
                jolokiaClient.read("java.lang:type=OperatingSystem", "Name").orElse(null));
    }

    @Test
    void testWrite() throws Exception {
        assertNotNull(
                jolokiaClient.write("java.lang:type=Memory", "Verbose", true).orElse(null));
    }

    @Test
    void testExec() {
        assertDoesNotThrow(() -> jolokiaClient.exec("java.lang:type=Memory", "gc"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"GET", "POST"})
    void testRequestsWithPreferredHttpMethod(String method) throws Exception {
        jolokiaClient.setPreferredHttpMethod(method);

        assertFalse(jolokiaClient.listMBeans().isEmpty());
        assertFalse(jolokiaClient.listOperations("java.lang:type=Memory").isEmpty());
        assertNotNull(
                jolokiaClient.read("java.lang:type=OperatingSystem", "Name").orElse(null));
        assertNotNull(
                jolokiaClient.write("java.lang:type=Memory", "Verbose", false).orElse(null));
        assertDoesNotThrow(() -> jolokiaClient.exec("java.lang:type=Memory", "gc"));
    }

    @Test
    void testPreferredHttpMethodFromConstructor() {
        assertEquals(
                Optional.of(HttpMethod.POST),
                new JolokiaClient("http://localhost/jolokia", Optional.of("post")).getPreferredHttpMethod());
        assertEquals(
                Optional.empty(),
                new JolokiaClient("http://localhost/jolokia", Optional.empty()).getPreferredHttpMethod());
    }

    @ParameterizedTest
    @MethodSource("providePreferredHttpMethodTestCases")
    void testPreferredHttpMethod(String config, Optional<HttpMethod> expected) throws Exception {
        if (!"DEFAULT".equalsIgnoreCase(config)) {
            jolokiaClient.setPreferredHttpMethod(config);
        }
        assertEquals(expected, jolokiaClient.getPreferredHttpMethod());
    }

    static Stream<Arguments> providePreferredHttpMethodTestCases() {
        return Stream.of(
                Arguments.of("DEFAULT", Optional.empty()),
                Arguments.of("GET", Optional.of(HttpMethod.GET)),
                Arguments.of("get", Optional.of(HttpMethod.GET)),
                Arguments.of("POST", Optional.of(HttpMethod.POST)),
                Arguments.of("post", Optional.of(HttpMethod.POST)),
                Arguments.of("INVALID", Optional.empty()));
    }
}
