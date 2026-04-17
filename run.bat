@echo off
mvn -q package -DskipTests
java -jar target\javanotepad-1.0-jar-with-dependencies.jar %*
