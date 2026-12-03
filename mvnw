#!/bin/sh
# Maven kurmadan projeyi calistirmak icin (Mac/Linux): ./mvnw javafx:run
# Ilk seferde Maven'i indirip .mvn/dist klasorune koyar, sonra hep onu kullanir.
set -e
MAVEN_VERSION=3.9.9
DIZIN="$(cd "$(dirname "$0")" && pwd)"
MAVEN_DIST="$DIZIN/.mvn/dist"
MAVEN_HOME="$MAVEN_DIST/apache-maven-$MAVEN_VERSION"
MAVEN_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MAVEN_VERSION/apache-maven-$MAVEN_VERSION-bin.zip"

if [ ! -x "$MAVEN_HOME/bin/mvn" ]; then
    echo "Maven $MAVEN_VERSION indiriliyor, bu sadece ilk seferde olur..."
    mkdir -p "$MAVEN_DIST"
    curl -fsSL "$MAVEN_URL" -o "$MAVEN_DIST/maven.zip"
    unzip -q -o "$MAVEN_DIST/maven.zip" -d "$MAVEN_DIST"
    rm "$MAVEN_DIST/maven.zip"
    chmod +x "$MAVEN_HOME/bin/mvn"
fi

exec "$MAVEN_HOME/bin/mvn" "$@"
