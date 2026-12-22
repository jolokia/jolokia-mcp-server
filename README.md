# Jolokia MCP Server

[![Test](https://github.com/jolokia/jolokia-mcp-server/actions/workflows/test.yaml/badge.svg)](https://github.com/jolokia/jolokia-mcp-server/actions/workflows/test.yaml)
[![E2E Test](https://github.com/jolokia/jolokia-mcp-server/actions/workflows/e2e.yaml/badge.svg)](https://github.com/jolokia/jolokia-mcp-server/actions/workflows/e2e.yaml)
[![Maven Central: jolokia-mcp-server](https://img.shields.io/maven-central/v/org.jolokia.mcp/jolokia-mcp-server?label=jolokia-mcp-server)](https://central.sonatype.com/artifact/org.jolokia.mcp/jolokia-mcp-server)
[![Maven Central: jolokia-mcp-agent-jvm](https://img.shields.io/maven-central/v/org.jolokia.mcp/jolokia-mcp-agent-jvm?label=jolokia-mcp-agent-jvm)](https://central.sonatype.com/artifact/org.jolokia.mcp/jolokia-mcp-agent-jvm)

MCP server for [Jolokia](https://jolokia.org/), a JMX-HTTP bridge for Java applications. This MCP server enables an LLM to manage a Java application using JMX API via Jolokia.

<https://github.com/user-attachments/assets/624ec93b-da69-49b5-be8f-02f2ff14bd2e>

## Distributions

Since version 0.4, the Jolokia MCP Server offers two distinct distributions to suit different deployment needs:

- [Standalone MCP Server](#standalone-mcp-server)
- [JVM Agent MCP Server](#jvm-agent-mcp-server)

### Standalone MCP Server

The Standalone MCP Server acts as a conventional MCP server; it is registered to the MCP host with either stdio or HTTP, and the MCP server itself communicates with your Java application, which must have a Jolokia agent attached, via JMX over HTTP.

To use the Standalone MCP Server, you'll first need to attach a Jolokia agent to your Java application. For detailed instructions on how to do this, please refer to the Jolokia manual:
<https://jolokia.org/reference/html/manual/agents.html>

### JVM Agent MCP Server

In contrast, the JVM Agent MCP Server provides a streamlined, "drop-in" replacement for the [standard Jolokia JVM Agent](https://jolokia.org/reference/html/manual/agents.html#agents-jvm).

With this distribution, you simply attach the MCP Server's JVM Agent to your application instead of the standard Jolokia JVM Agent. The JVM Agent MCP Server then directly opens an HTTP port for the MCP protocol, effectively transforming your Java application itself into an MCP Server.

## Features

This MCP server connects to a single JVM at startup and provides the following features on the connected JVM:

- List MBeans from the connected JVM
- List operations for a MBean
- List attributes for a MBean
- Read/write attributes of a MBean
- Execute operations on a MBean

### Tools

This MCP server provides 6 tools.

| Tool | Description | Input / Output |
| ---- | ----------- | --------------- |
| listMBeans | List available MBeans from the JVM | **Output**<br>`List<String>`: List of all MBean object names in the JVM |
| listMBeanOperations | List available operations for a given MBean | **Inputs**<br>`mbean` (`String`): MBean name<br>**Output**<br>`String`: JSON-formatted definitions of all available operations for the given MBean |
| listMBeanAttributes | List available attributes for a given MBean | **Inputs**<br>`mbean` (`String`): MBean name<br>**Output**<br>`String`: JSON-formatted definitions of all available attributes for the given MBean |
| readMBeanAttribute | Read an attribute from a given MBean | **Inputs**<br>`mbean` (`String`): MBean name<br>`attribute` (`String`): Attribute name<br>**Output**<br>`String`: String representation of the given attribute's value or "null" |
| writeMBeanAttribute | Set the value to an attribute of a given MBean | **Inputs**<br>`mbean` (`String`): MBean name<br>`attribute` (`String`): Attribute name<br>`value` (`Object`): Attribute value<br>**Output**<br>`String`: String representation of the given attribute's previous value or "null" |
| executeMBeanOperation | Execute an operation on a given MBean | **Inputs**<br>`mbean` (`String`): MBean name<br>`operation` (`String`): Operation name<br>`args` (`Object[]`): Arguments<br>**Output**<br>`String`: String representation of the return value of the operation or "null" |

## Jolokia Version Compatibility

The following table shows the Jolokia versions compatible with each release of jolokia-mcp-server.

| jolokia-mcp-server | Jolokia |
|--------------------|---------|
| 0.7.x              | 2.7.0   |
| 0.6.x              | 2.6.1 – 2.6.5 |
| 0.5.x              | 2.4.3 – 2.6.0 |
| 0.4.x              | 2.2.9 – 2.4.3 |
| 0.3.x              | 2.2.8 – 2.2.9 |
| 0.2.x              | 2.2.8   |
| 0.1.x              | 2.2.8   |

## Install

### Standalone

Download the MCP server runner jar:

- [jolokia-mcp-server-0.7.0-runner.jar](https://github.com/jolokia/jolokia-mcp-server/releases/download/v0.7.0/jolokia-mcp-server-0.7.0-runner.jar)

To install the Jolokia MCP server to a MCP host, add the following entry to the MCP settings:

```json
{
  "mcpServers": {
    "jolokia": {
      "command": "java",
      "args": [
        "-jar",
        "<path-to-the-runner-jar>/jolokia-mcp-0.7.0-runner.jar"
      ]
    }
  }
}
```

Or if you prefer using [JBang](https://www.jbang.dev/) (no need for downloading the jar with this method):

```json
{
  "mcpServers": {
    "jolokia": {
      "command": "jbang",
      "args": [
        "org.jolokia.mcp:jolokia-mcp-server:0.7.0:runner"
      ]
    }
  }
}
```

Or using a container image (Docker / Podman):

```json
{
  "mcpServers": {
    "jolokia": {
      "command": "docker",
      "args": [
        "run",
        "-i",
        "--rm",
        "-e",
        "JOLOKIA_MCP_URL=http://host.docker.internal:8778/jolokia",
        "quay.io/jolokia-org/jolokia-mcp-server:0.7.0"
      ]
    }
  }
}
```

### JVM Agent

Download the MCP server javaagent jar:

- [jolokia-mcp-agent-jvm-0.7.0-javaagent.jar](https://github.com/jolokia/jolokia-mcp-server/releases/download/v0.7.0/jolokia-mcp-agent-jvm-0.7.0-javaagent.jar)

Then run your Java application with `-javaagent` option:

```console
java -javaagent:jolokia-mcp-agent-jvm-0.7.0-javaagent.jar -jar your-app.jar
```

This would open the MCP HTTP transport at <http://localhost:8779/mcp>.

To register the Jolokia MCP server to a MCP host, add the following entry to the MCP settings:

```json
{
  "mcpServers": {
    "jolokia": {
      "httpUrl": "http://localhost:8779/mcp"
    }
  }
}
```

## Run

Run it with `java -jar`:

```console
java -jar jolokia-mcp-server-0.7.0-runner.jar [Jolokia URL]
```

Using JBang, you can directly run it with the Maven GAV (`org.jolokia.mcp:jolokia-mcp-server:0.7.0:runner`):

```console
jbang org.jolokia.mcp:jolokia-mcp-server:0.7.0:runner
```

### HTTP Transport

By default, this MCP server runs with stdio transport. To switch it to HTTP transport, use the `--http` option:

```console
java -jar jolokia-mcp-server-0.7.0-runner.jar --http
```

The HTTP transport endpoint by default launches at <http://localhost:8080/mcp>.

### Container (Docker / Podman)

Run with stdio transport:

```console
docker run -i --rm \
  -e JOLOKIA_MCP_URL=http://host.docker.internal:8778/jolokia \
  quay.io/jolokia-org/jolokia-mcp-server:0.7.0
```

Run with HTTP transport:

```console
docker run -d --rm -p 8080:8080 \
  -e JOLOKIA_MCP_URL=http://<target-host>:8778/jolokia \
  quay.io/jolokia-org/jolokia-mcp-server:0.7.0 --http
```

## Config Options

| Parameter/Option | Default | Description |
| ---------------- | ------- | ----------- |
| Positional parameter | `http://localhost:8778/jolokia` | The Jolokia endpoint URL the MCP server connects to |
| `--http` | `false` (stdio) | Enable HTTP transport |
| `--sse` | `false` (stdio) | Deprecated. Use `--http` |
| `--port=<number>` | `8080` | The port for the HTTP endpoint. Equivalent to `-Dquarkus.http.port=<number>`. When the option is set, HTTP is always enabled |
| `--method=<GET\|POST>` | | Preferred HTTP method for Jolokia requests (`GET` or `POST`). Equivalent to `-Djolokia.mcp.preferred-http-method=<method>` |
| `-D*=*` | | System properties |

The system properties that are relevant to the MCP server:

| System property | Default | Description |
| --------------- | ------- | ----------- |
| `quarkus.http.port` | `8080` | (HTTP) The port for the HTTP endpoint |
| `jolokia.mcp.url` | `http://localhost:8778/jolokia` | Equivalent to the positional parameter |
| `jolokia.mcp.preferred-http-method` | Not set | Preferred HTTP method for Jolokia requests (`GET` or `POST`) |

## Development

### Build

Build and install all modules:

```console
mvn clean install
```

### Container image

Build the container image locally:

```console
mvn clean package -pl server -am -DskipTests -Dquarkus.container-image.build=true
```

Build and push a multi-platform image (as done in [`image.yaml`](.github/workflows/image.yaml)):

```console
mvn clean package -pl server -am -DskipTests \
  -Dquarkus.container-image.build=true \
  -Dquarkus.container-image.push=true \
  -Dquarkus.container-image.group=<group> \
  -Dquarkus.container-image.tag=<tag> \
  -Dquarkus.container-image.username=<username> \
  -Dquarkus.container-image.password=<password> \
  -Dquarkus.jib.platforms=linux/amd64,linux/arm64
```

### Development helpers

The [`Makefile`](Makefile) provides helper targets for development:

```console
# Launch MCP Inspector (requires npm)
make mcp-inspector

# Run MCP CLI against the locally built runner jar (requires npm)
make mcp-cli ARGS="http://localhost:8778/jolokia"
```

### End-to-End Tests

For instructions on running E2E integration tests locally, see [`it/README.md`](it/README.md).
