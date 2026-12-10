#!/bin/sh
#
# Gradle wrapper launcher (no wrapper jar is bundled in this repo — see
# README "Building". On a machine with Gradle installed, run
# `gradle wrapper` once to generate gradle-wrapper.jar, or let the
# GitHub Action use `gradle/actions/setup-gradle` + `gradle assembleDebug`.)
#
# This script is the standard Gradle wrapper entry point; if a
# gradle-wrapper.jar is present next to it, it delegates to it.
#
# Copyright 2015 the original author or authors.
# Licensed under the Apache License, Version 2.0.
#
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'
APP_NAME="Gradle"
APP_BASE_NAME=$(basename "$0")

# Resolve the Java command to use.
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        JAVACMD="$JAVA_HOME/jre/sh/java"
    else
        JAVACMD="$JAVA_HOME/bin/java"
    fi
    if [ ! -x "$JAVACMD" ] ; then
        echo "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME" >&2
        exit 1
    fi
else
    JAVACMD="java"
    if ! command -v java >/dev/null 2>&1 ; then
        echo "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH." >&2
        echo "Install JDK 17, or use the GitHub Action (it installs JDK 17)." >&2
        exit 1
    fi
fi

WRAPPER_JAR="$(dirname "$0")/gradle/wrapper/gradle-wrapper.jar"
if [ ! -f "$WRAPPER_JAR" ] ; then
    echo "gradle-wrapper.jar is not in this repo. Run 'gradle wrapper' once" >&2
    echo "with Gradle 8.5 installed, or build with 'gradle assembleDebug'." >&2
    exit 1
fi

exec "$JAVACMD" $DEFAULT_JVM_OPTS -classpath "$WRAPPER_JAR" org.gradle.wrapper.GradleWrapperMain "$@"
