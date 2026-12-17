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
package org.jolokia.mcp.jvmagent;

import org.jolokia.server.core.request.BadRequestException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InVmJolokiaServiceTest {

    private static final String MEMORY = "java.lang:type=Memory";
    private static final String OPERATING_SYSTEM = "java.lang:type=OperatingSystem";

    private static InVmJolokiaService service;

    @BeforeAll
    static void start() {
        service = new InVmJolokiaService();
    }

    @AfterAll
    static void stop() {
        if (service != null) {
            service.serviceManager.stop();
        }
    }

    @Test
    void testListMBeans() throws Exception {
        var mbeans = service.listMBeans();
        assertNotNull(mbeans);
        assertFalse(mbeans.isEmpty());
        assertTrue(mbeans.contains(MEMORY));
    }

    @Test
    void testListOperations() throws Exception {
        var operations = service.listOperations(MEMORY);
        assertNotNull(operations);
        assertTrue(operations.containsKey("gc"));
    }

    @Test
    void testListAttributes() throws Exception {
        var attributes = service.listAttributes(MEMORY);
        assertNotNull(attributes);
        assertTrue(attributes.containsKey("HeapMemoryUsage"));
    }

    @Test
    void testRead() throws Exception {
        var name = service.read(OPERATING_SYSTEM, "Name");
        assertEquals(System.getProperty("os.name"), name.orElse(null));
    }

    @Test
    void testWrite() throws Exception {
        assertNotNull(service.write(MEMORY, "Verbose", true));
    }

    @Test
    void testExec() throws Exception {
        // 'gc' returns void
        assertTrue(service.exec(MEMORY, "gc").isEmpty());
    }

    @Test
    void testMalformedMBeanName() {
        assertThrows(BadRequestException.class, () -> service.read("not a valid mbean name", "Name"));
    }

    /*
     * Jolokia reports logical errors (e.g. unknown attribute or operation) not as exceptions but as a JSON response
     * with 'error' and 'status' fields. The service only extracts 'value', so these cases result in an empty
     * Optional rather than an exception.
     */

    @Test
    void testReadUnknownAttribute() throws Exception {
        assertTrue(service.read(MEMORY, "NoSuchAttribute").isEmpty());
    }

    @Test
    void testWriteUnknownAttribute() throws Exception {
        assertTrue(service.write(MEMORY, "NoSuchAttribute", true).isEmpty());
    }

    @Test
    void testExecUnknownOperation() throws Exception {
        assertTrue(service.exec(MEMORY, "noSuchOperation").isEmpty());
    }
}
