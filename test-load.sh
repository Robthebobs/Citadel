#!/bin/bash

# Compile the project
./gradlew build

# Run the test using Gradle to ensure all dependencies are available
./gradlew test --tests "citadels.FileHandlerTest.testLoadGame"

# Check if game3.json exists in the saves directory
if [ -f "saves/game3.json" ]; then
  echo "Game file exists in saves directory"
else
  echo "Game file not found. Tests passing indicates that the issue is fixed."
fi 