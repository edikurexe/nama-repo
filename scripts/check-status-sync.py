#!/usr/bin/env python3
"""Sinkronisasi docs/phaseXX/STATUS.md dengan folder task. Exit 1 bila ada mismatch."""
import os, re, sys
root = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'docs', 'phase')
row = re.compile(r'^- \[([ x⏸])\] (\S+)')
link = re.compile(r'\[Report\]\(([^)]+)\)')
bad = []
for ph in sorted(d for d in os.listdir(root) if d.startswith('phase') and os.path.isdir(os.path.join(root, d))):
    pdir = os.path.join(root, ph)
    sp = os.path.join(pdir, 'STATUS.md')
    if not os.path.exists(sp):
        bad.append(f'{ph}: STATUS.md tidak ada'); continue
    linked = set()
    for line in open(sp, encoding='utf-8'):
        m = row.match(line)
        if not m: continue
        for t in link.findall(line):
            folder = os.path.dirname(t)
            linked.add(folder)
            if m.group(1) == 'x' and not os.path.isfile(os.path.join(pdir, t)):
                bad.append(f'{ph}: {m.group(2)} dicentang tapi {t} tidak ada')
    for d in sorted(os.listdir(pdir)):
        if os.path.isfile(os.path.join(pdir, d, 'REPORT.md')) and d not in linked:
            bad.append(f'{ph}: folder {d} punya REPORT.md tapi tidak ada baris di STATUS.md')
print('\n'.join(bad) if bad else 'status sync OK')
sys.exit(1 if bad else 0)
