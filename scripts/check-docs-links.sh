#!/usr/bin/env bash
# Cek link markdown relatif di docs/**/*.md. Exit 1 bila ada yang rusak.
cd "$(dirname "$0")/.." || exit 2
bad=0
while IFS= read -r f; do
  dir=$(dirname "$f")
  while IFS= read -r t; do
    t=${t%%#*}
    [ -z "$t" ] && continue
    case "$t" in http://*|https://*|mailto:*|/*) continue ;; esac
    if [ ! -e "$dir/$t" ]; then echo "BROKEN: $f -> $t"; bad=1; fi
  done < <(grep -oE '\]\([^)[:space:]]+\)' "$f" | sed -E 's/^\]\(//; s/\)$//')
done < <(find docs -name '*.md')
[ "$bad" -eq 0 ] && echo "docs links OK"
exit "$bad"
