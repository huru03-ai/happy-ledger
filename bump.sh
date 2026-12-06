#!/bin/sh
# Stamp a new app version so open apps reload when they come back to the screen.
sed -i "s/const APPV='[^']*'/const APPV='$(date +%Y%m%d%H%M%S)'/" "$(dirname "$0")/web/index.html"
