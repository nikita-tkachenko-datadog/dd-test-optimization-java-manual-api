#!/usr/bin/env bash
set -euo pipefail

VERSION="1.57.0"
JAR="dd-java-agent-${VERSION}.jar"
URL="https://repo1.maven.org/maven2/com/datadoghq/dd-java-agent/${VERSION}/dd-java-agent-${VERSION}.jar"

# Download if not already present
if [[ ! -f "${JAR}" ]]; then
  echo "Downloading Datadog Java tracer ${VERSION}..."
  curl -fL "${URL}" -o "${JAR}"
fi

echo "Building the project"
./gradlew clean shadowJar

APP_JAR="build/libs/dd-test-optimization-java-manual-api-1.0-SNAPSHOT-all.jar"
APP_ARGS=()

# Run with the Datadog agent attached
DD_CIVISIBILITY_ENABLED=true DD_CIVISIBILITY_AGENTLESS_ENABLED=true java \
  -javaagent:"${JAR}" \
  -cp "${APP_JAR}" \
  datadog.example.ManualTest \
  "${APP_ARGS[@]}"
