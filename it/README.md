# Jolokia MCP Server :: Integration Tests

This module contains end-to-end (E2E) integration tests for the Jolokia MCP Server using [Camel JBang](https://camel.apache.org/manual/camel-jbang.html) and Docker.

## Running E2E Tests Locally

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
