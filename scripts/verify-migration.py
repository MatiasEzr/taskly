"""Verify imported commits and source file hashes using only Git and Python 3."""
import json
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MANIFEST = json.loads((ROOT / 'docs/migration-manifest.json').read_text())

def git(*args):
    return subprocess.check_output(['git', '-C', str(ROOT), *args]).decode().strip()

def entries(ref):
    result = {}
    for record in git('ls-tree', '-r', ref).splitlines():
        spec, path = record.split('\t', 1)
        mode, kind, sha = spec.split()
        result[path] = (mode, kind, sha)
    return result

reachable = set(git('rev-list', 'HEAD').splitlines())
current = entries('HEAD')
allowed = set(MANIFEST['allowed_content_changes'])
for prefix, source in MANIFEST['sources'].items():
    missing = set(source['commits']) - reachable
    if missing:
        raise SystemExit(f'Missing original commits from {prefix}: {sorted(missing)}')
    count = changed = renamed = 0
    for path, original in entries(source['head']).items():
        target = MANIFEST['case_renames'].get(path, path) if prefix == 'frontend' else path
        target = prefix + '/' + target
        if target not in current:
            raise SystemExit(f'Missing source file: {target}')
        if current[target] == original:
            count += 1
            renamed += target != prefix + '/' + path
        elif target in allowed and current[target][:2] == original[:2]:
            changed += 1
        else:
            raise SystemExit(f'Unexpected file content or mode change: {target}')
    print(f'{prefix}: {len(source["commits"])} original commits; '
          f'{count} identical file blobs ({renamed} case renames); '
          f'{changed} documented metadata/documentation changes')

tag = MANIFEST['tag']
if git('rev-parse', tag['name']) != tag['sha']:
    raise SystemExit('Original annotated tag object changed')
subprocess.run(['git', '-C', str(ROOT), 'fsck', '--full'], check=True)
print('PASS: history, file content, file modes, annotated tag and Git integrity')
