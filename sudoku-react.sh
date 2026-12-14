#!/bin/bash
# Starts the browser version (React) on its dev server: http://localhost:5173/
cd "$(dirname "$0")" && npm --prefix web/app run dev
