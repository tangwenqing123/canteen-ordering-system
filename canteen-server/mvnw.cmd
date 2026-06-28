@echo off
set "MAVEN_PROJECTBASEDIR=%~dp0"
set "MAVEN_OPTS=-Xmx1024m"
java -jar "%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar" %*
