#!/usr/bin/env bash
set -euo pipefail

readonly ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
readonly VERSION='0.1.0'
readonly VELOCITY_VERSION='4.4.1-1'
readonly VELOCITY_SHA256='b42e65870c967e066c4ec464fcebfa115658facb676e0cce6077116b094e0b78'
readonly VELOCITY_URL="https://fill-data.papermc.io/v1/objects/${VELOCITY_SHA256}/velocity-${VELOCITY_VERSION}.jar"
readonly VELOCITY_JAR="${VELOCITY_JAR:-${ROOT}/.cache/velocity-${VELOCITY_VERSION}.jar}"
readonly BUILD="${ROOT}/build"

if ! command -v javac >/dev/null 2>&1; then
  echo 'JDK 25 is required' >&2
  exit 1
fi
javac -version | grep -Eq 'javac 25([.]|$)' || {
  echo 'javac 25 is required to compile against Velocity 4.4.1' >&2
  exit 1
}

if [[ ! -f "${VELOCITY_JAR}" ]]; then
  mkdir -p "$(dirname "${VELOCITY_JAR}")"
  curl --fail --location --retry 5 --output "${VELOCITY_JAR}" "${VELOCITY_URL}"
  echo "${VELOCITY_SHA256}  ${VELOCITY_JAR}" | sha256sum --check -
fi

rm -rf "${BUILD}"
mkdir -p "${BUILD}/classes" "${BUILD}/test-classes"

find "${ROOT}/src/main/java" -name '*.java' -print0 |
  xargs -0 javac --release 25 -encoding UTF-8 -cp "${VELOCITY_JAR}" -d "${BUILD}/classes"
cp "${ROOT}/velocity-plugin.json" "${BUILD}/classes/velocity-plugin.json"
jar --create --file "${BUILD}/GTNH-Legacy-Compat-${VERSION}.jar" -C "${BUILD}/classes" .

find "${ROOT}/src/test/java" -name '*.java' -print0 |
  xargs -0 javac --release 25 -encoding UTF-8 \
    -cp "${VELOCITY_JAR}:${BUILD}/classes" -d "${BUILD}/test-classes"
java -cp "${VELOCITY_JAR}:${BUILD}/classes:${BUILD}/test-classes" \
  dev.uastech.velocity.gtnhlegacycompat.CompatibilityTest

jar --list --file "${BUILD}/GTNH-Legacy-Compat-${VERSION}.jar"
echo "Built ${BUILD}/GTNH-Legacy-Compat-${VERSION}.jar"

