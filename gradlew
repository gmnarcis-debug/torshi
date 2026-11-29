#!/bin/sh
# Minimal Gradle wrapper launcher for Linux/macOS
APP_HOME=$(cd "$(dirname "$0")" && pwd -P)
exec java $GRADLE_OPTS -classpath "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"