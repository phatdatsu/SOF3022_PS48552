#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
if [ ! -f .mvn/wrapper/maven-wrapper.properties ]; then
  mkdir -p .mvn/wrapper
  cp maven-wrapper.properties .mvn/wrapper/
fi
exec bash ./mvnw spring-boot:run
