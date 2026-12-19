#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
docker start sqlserver >/dev/null
if [ -z "${DB_PASSWORD:-}" ]; then export DB_PASSWORD="$(docker exec sqlserver printenv MSSQL_SA_PASSWORD)"; fi
if [ -z "${DB_PASSWORD:-}" ]; then echo "Hãy đặt DB_PASSWORD."; exit 1; fi
if [ ! -f .mvn/wrapper/maven-wrapper.properties ]; then
  mkdir -p .mvn/wrapper
  cp maven-wrapper.properties .mvn/wrapper/
fi
exec bash ./mvnw spring-boot:run
