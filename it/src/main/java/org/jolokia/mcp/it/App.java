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

import java.lang.management.ManagementFactory;
import javax.management.ObjectName;

/**
 * Simple Java application for the E2E tests of the JVM agent.
 * <p>
 * It registers {@value #MBEAN_NAME} and keeps running so that the JVM agent can be attached with
 * the {@code -javaagent} option.
 */
public class App implements AppMBean {

    public static final String MBEAN_NAME = "org.jolokia.mcp.it:type=App";

    @Override
    public String getState() {
        return "Started";
    }

    public static void main(String[] args) throws Exception {
        ManagementFactory.getPlatformMBeanServer().registerMBean(new App(), new ObjectName(MBEAN_NAME));
        System.out.println("Started App");
        Thread.currentThread().join();
    }
}
