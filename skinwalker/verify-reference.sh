#!/usr/bin/env bash
set -euo pipefail

component_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
reference_src="${1:-$component_dir/../../ref/dev.horizon.android.debug/src}"
cd "$component_dir"

sha256sum -c SHA256SUMS

count=0
while IFS=$'\t' read -r source_rel copied_rel expected_hash; do
    if [[ "$source_rel" == "source_relative_path" ]]; then
        continue
    fi
    copied_file="$component_dir/$copied_rel"
    copied_hash="$(sha256sum "$copied_file" | cut -d' ' -f1)"
    if [[ "$source_rel" == apk:* ]]; then
        if [[ "$copied_hash" != "$expected_hash" ]]; then
            echo "APK reference mismatch: $copied_rel" >&2
            exit 1
        fi
        count=$((count + 1))
        continue
    fi
    source_file="$reference_src/$source_rel"
    if [[ ! -f "$source_file" ]]; then
        echo "Missing original source: $source_file" >&2
        exit 1
    fi
    source_hash="$(sha256sum "$source_file" | cut -d' ' -f1)"
    if [[ "$source_hash" != "$expected_hash" || "$copied_hash" != "$expected_hash" ]]; then
        echo "Reference mismatch: $copied_rel" >&2
        exit 1
    fi
    count=$((count + 1))
done < REFERENCE_SOURCES.tsv

if [[ "$count" -ne 41 ]]; then
    echo "Expected 41 verified files, got $count" >&2
    exit 1
fi

if ! cmp -s src/main/assets/models/player_models.json reference/assets/models/player_models.json; then
    echo "Runtime player_models.json differs from the APK-extracted reference copy" >&2
    exit 1
fi

echo "SkinWalker: $count files match the original reference byte-for-byte."
echo "SkinWalker: runtime player_models.json matches the APK-extracted reference asset."
