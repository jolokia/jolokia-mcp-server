# Jolokia MCP Server :: Integration Tests

This module contains end-to-end (E2E) integration tests for the Jolokia MCP Server. The same test cases ([`JolokiaMcpServerIT`](src/test/java/org/jolokia/mcp/it/JolokiaMcpServerIT.java)) run against the following two deployments:

- [Standalone MCP Server](#standalone-mcp-server): the MCP server container connects to a sample Camel application via Jolokia
- [JVM Agent](#jvm-agent): the MCP server javaagent is attached to a sample Java application ([`App`](src/main/java/org/jolokia/mcp/it/App.java))

## Standalone MCP Server

This uses [Camel JBang](https://camel.apache.org/manual/camel-jbang.html) and Docker.

### Prerequisites

- Docker or Podman
- [JBang](https://www.jbang.dev/)
- [Apache Camel CLI](https://camel.apache.org/manual/camel-jbang.html) (`jbang app install camel@apache/camel`)

### Step-by-Step Instructions

1. **Build the container image**

   ```console
   mvn clean package -pl server -am -DskipTests \
     -Dquarkus.container-image.build=true \
     -Dquarkus.container-image.tag=test
   ```

2. **Start the sample Camel application**

   ```console
   camel run it/src/test/resources/test.yaml
   ```

3. **Attach the Jolokia agent to the Camel application**

   In another terminal:

   ```console
   camel jolokia test --port=8778
   ```

   Verify Jolokia is running:

   ```console
   curl http://localhost:8778/jolokia/version
   ```

4. **Start the Jolokia MCP Server container**

   ```console
   docker run -d --name jolokia-mcp-server --network host \
     -e JOLOKIA_MCP_URL=http://localhost:8778/jolokia \
     quay.io/jolokia-org/jolokia-mcp-server:test --http --port=8080
   ```

   Verify the MCP server endpoint is reachable:

   ```console
   curl -I http://localhost:8080/mcp
   ```

5. **Run the integration tests**

   ```console
   mvn verify -pl it -Pe2e
   ```

6. **Clean up**

   Stop the container and the Camel application:

   ```console
   docker stop jolokia-mcp-server && docker rm jolokia-mcp-server
   camel stop test
   ```

## JVM Agent

This only requires a JDK.

### Step-by-Step Instructions

1. **Build the javaagent jar and the sample application**

   ```console
   mvn clean package -pl agent-jvm,it -am -DskipTests
   ```

2. **Start the sample application with the javaagent**

   ```console
   java -javaagent:agent-jvm/target/jolokia-mcp-agent-jvm-<version>-javaagent.jar \
     -cp it/target/classes org.jolokia.mcp.it.App
   ```

   Verify the MCP server endpoint is reachable (the JVM agent listens on port 8779):

   ```console
   curl -I http://localhost:8779/mcp
   ```

3. **Run the integration tests**

   ```console
   mvn verify -pl it -Pe2e -Dmcp.url=http://localhost:8779
   ```

4. **Clean up**

   Stop the sample application (`Ctrl+C`, or `pkill -f org.jolokia.mcp.it.App`).
