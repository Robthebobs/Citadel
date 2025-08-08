#!/bin/bash

# Create lib directory if it doesn't exist
mkdir -p lib

# Download Jackson dependencies
curl -L https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.15.2/jackson-databind-2.15.2.jar -o lib/jackson-databind-2.15.2.jar
curl -L https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-core/2.15.2/jackson-core-2.15.2.jar -o lib/jackson-core-2.15.2.jar
curl -L https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-annotations/2.15.2/jackson-annotations-2.15.2.jar -o lib/jackson-annotations-2.15.2.jar 