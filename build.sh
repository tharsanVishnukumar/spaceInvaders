#!/bin/bash

javac -classpath "jar/*" -d out src/*.java
# java --enable-native-access=ALL-UNNAMED -classpath "out:jar/*" $1
