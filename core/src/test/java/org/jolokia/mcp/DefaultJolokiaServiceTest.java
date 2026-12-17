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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultJolokiaServiceTest {

    private static final String MEMORY = "java.lang:type=Memory";

    private final DefaultJolokiaService service = new DefaultJolokiaService();

    @Test
    void testListMBeans() {
        assertTrue(service.listMBeans().isEmpty());
    }

    @Test
    void testListOperations() {
        assertTrue(service.listOperations(MEMORY).isEmpty());
    }

    @Test
    void testListAttributes() {
        assertTrue(service.listAttributes(MEMORY).isEmpty());
    }

    @Test
    void testRead() {
        assertTrue(service.read(MEMORY, "HeapMemoryUsage").isEmpty());
    }

    @Test
    void testWrite() {
        assertTrue(service.write(MEMORY, "Verbose", true).isEmpty());
    }

    @Test
    void testExec() {
        assertTrue(service.exec(MEMORY, "gc").isEmpty());
    }
}
