#!/bin/sh
set -eu
umask 077
export HOME=/work TMPDIR=/tmp
cd /work
mkdir -p program
stage="${1:-}"
if [ "$stage" = compile ]; then
  IFS= read -r payload
  printf '%s' "$payload" | base64 -d > /work/source
  unset payload
  case "$RTC_LANGUAGE" in
    java) cp source Main.java; javac -proc:none -J-Xmx256m -d program Main.java >&2 ;;
    cpp) cp source main.cpp; g++ -std=c++20 -O2 -pipe main.cpp -o program/main >&2 ;;
    python) cp source program/main.py; python3 -I -m py_compile program/main.py >&2; rm -rf program/__pycache__ ;;
    javascript) cp source program/main.js; node --check program/main.js >&2
      cat > program/rtc-input.cjs <<'RTC_JS'
const fs = require('node:fs');
let lines, index = 0;
globalThis.readline = () => {
  if (lines === undefined) {
    const input = fs.readFileSync(0, 'utf8');
    lines = input === '' ? [] : input.replace(/\r\n/g, '\n').split('\n');
    if (input.endsWith('\n')) lines.pop();
  }
  return index < lines.length ? lines[index++] : null;
};
globalThis.prompt = globalThis.readline;
RTC_JS
      ;;
    *) exit 2 ;;
  esac
  tar -C program -czf /work/artifact.tgz .
  base64 -w0 /work/artifact.tgz
  printf '\n'
elif [ "$stage" = run ]; then
  IFS= read -r artifact
  printf '%s' "$artifact" | base64 -d > /work/artifact.tgz
  unset artifact
  tar --no-same-owner --no-same-permissions -xzf /work/artifact.tgz -C program
  cd program
  case "$RTC_LANGUAGE" in
    java) exec java -Xmx128m -XX:ActiveProcessorCount=1 -cp . Main ;;
    cpp) exec ./main ;;
    python) exec python3 -I -B main.py ;;
    javascript) exec node --max-old-space-size=128 --require ./rtc-input.cjs main.js ;;
    *) exit 2 ;;
  esac
else exit 2; fi
