#!/bin/bash
# Starts the desktop game (Swing) from the newest jar that "mvn package" built.
cd "$(dirname "$0")" && java -jar "$(ls swing/target/sudoku-[0-9]*.jar | sort -V | tail -1)"
