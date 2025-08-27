# Maven Setup Guide

This document provides instructions for setting up and building the MCP Server Version One project using Maven.

## Prerequisites

1. **Java Development Kit (JDK)** - Version 17 or higher
   - You can download it from [Oracle's website](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html) or use an open-source alternative like [OpenJDK](https://openjdk.org/)

2. **Apache Maven** - Version 3.6 or higher
   - Download from the [Apache Maven website](https://maven.apache.org/download.cgi)
   - Follow the [installation instructions](https://maven.apache.org/install.html)

## Building the Project

### Option 1: Using Maven Wrapper (Recommended)

This project includes a Maven wrapper, which automatically downloads and uses the correct Maven version:

On Windows:
```cmd
mvnw.cmd clean install
```

On Linux/macOS:
```bash
./mvnw clean install
```

### Option 2: Using Installed Maven

If you have Maven installed locally:

```bash
mvn clean install
```

## Dependencies

The project requires the following main dependencies:

1. **Spring Boot** - For the application framework
2. **Spring AI MCP Server** - For implementing the Model Coordination Protocol
3. **Lombok** - For reducing boilerplate code
4. **Jakarta Annotations** - For standard annotations

All dependencies are specified in the [pom.xml](pom.xml) file and will be automatically downloaded during the build process.

## Common Maven Commands

- `mvn clean` - Cleans the target directory
- `mvn compile` - Compiles the source code
- `mvn test` - Runs unit tests
- `mvn package` - Creates a JAR file
- `mvn install` - Installs the JAR file to the local repository
- `mvn clean install` - Cleans and installs (most commonly used)

## Troubleshooting

### Dependency Issues

If you encounter dependency resolution issues:

1. Check your internet connection
2. Verify that the repositories in [pom.xml](pom.xml) are accessible
3. Try running `mvn clean compile` to see specific error messages

### Java Version Issues

If you get Java version errors:

1. Check your JAVA_HOME environment variable
2. Verify the Java version with `java -version`
3. Ensure you're using Java 17 or higher

### Memory Issues

If Maven runs out of memory during the build:

```bash
export MAVEN_OPTS="-Xmx2048m"  # Linux/macOS
set MAVEN_OPTS="-Xmx2048m"     # Windows
```

## IDE Integration

Most modern IDEs (IntelliJ IDEA, Eclipse, VS Code) have built-in Maven support:

1. Import the project as a Maven project
2. The IDE will automatically resolve dependencies
3. You can run Maven goals directly from the IDE