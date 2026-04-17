#!/bin/bash
mvn -q package -DskipTests 2>/dev/null || true
java -jar target/javanotepad-1.0-jar-with-dependencies.jar "$@"
