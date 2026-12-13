#!/usr/bin/env bash
# Вариант 1: один ZIP на загрузчик, внутри — папки с JAR под каждую версию MC.
# Запуск: bash make_universal_release.sh
set -euo pipefail
cd "$(dirname "$0")"

rm -rf /tmp/opencode/universal && mkdir -p /tmp/opencode/universal release

pack_loader() {
    local loader="$1"; shift
    local root="/tmp/opencode/universal/$loader"
    mkdir -p "$root"
    local any=0
    for spec in "$@"; do
        local ver="${spec%%:*}" jar="${spec#*:}"
        if [[ -f "$jar" ]]; then
            mkdir -p "$root/$ver"
            cp "$jar" "$root/$ver/mcfriend-1.0.0.jar"
            any=1
        fi
    done
    if [[ "$any" == 0 ]]; then
        echo "[пропуск] $loader: нет собранных JAR"
        return
    fi
    cat > "$root/INSTALL.txt" <<EOF
Боря 1.0.0 — $loader
Открой папку со своей версией Minecraft (например 1.21.1 или 1.21.11),
положи mcfriend-1.0.0.jar в папку mods и перезапусти игру.
JAR из разных папок не смешивать.
EOF
    local zip="release/mcfriend-$loader-all.zip"
    rm -f "$zip"
    (cd "$root" && zip -q -r "$OLDPWD/$zip" .)
    echo "[OK] $zip"
}

pack_loader fabric \
  "1.21.1:build/libs/mcfriend-1.0.0.jar" \
  "1.21.11:build/1.21.11/libs/mcfriend-1.0.0.jar"

pack_loader neoforge \
  "1.21.1:neoforge/build/libs/mcfriend-neoforge-1.0.0.jar" \
  "1.21.11:neoforge/build/1.21.11/libs/mcfriend-neoforge-1.0.0.jar"

pack_loader forge \
  "1.21.1:forge/build/libs/mcfriend-forge-1.0.0.jar" \
  "1.21.11:forge/build/1.21.11/libs/mcfriend-forge-1.0.0.jar"

echo
echo "Готово: release/mcfriend-<loader>-all.zip"
