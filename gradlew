#!/usr/bin/env bash

##############################################################################
##
##  Gradle wrapper
##
##############################################################################

# Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        # IBM's JDK on AIX uses strange locations for the executables
        JAVACMD="$JAVA_HOME/jre/sh/java"
    else
        JAVACMD="$JAVA_HOME/bin/java"
    fi
    if [ ! -x "$JAVACMD" ] ; then
        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME\n\n
If you are unable to install Java, you can use the SDKMAN tool (https://sdkman.io/) to install and manage Java versions.\nAlternatively, you can download a pre-built Java distribution from AdoptOpenJDK (https://adoptopenjdk.net/downloads.html)."
    fi
else
    JAVACMD="java"
    which java >/dev/null || die "ERROR: JAVA_HOME is not set and no 'java' command can be found in your PATH.\n\n
If you are unable to install Java, you can use the SDKMAN tool (https://sdkman.io/) to install and manage Java versions.\nAlternatively, you can download a pre-built Java distribution from AdoptOpenJDK (https://adoptopenjdk.net/downloads.html)."
fi

# Determine the script directory.
SCRIPT_DIR=$(dirname "$(readlink -f "$0")")

# Add default JVM options.
DEFAULT_JVM_OPTS=\"-Xmx64m -Xms64m\"

# Set Gradle properties.
GRADLE_OPTS="-Dorg.gradle.daemon=true -Dorg.gradle.jvmargs=\"-Xmx2048m -Dfile.encoding=UTF-8\""

# Execute Gradle.
exec "$JAVACMD" $DEFAULT_JVM_OPTS $GRADLE_OPTS -jar "$SCRIPT_DIR/gradle/wrapper/gradle-wrapper.jar" "$@"
