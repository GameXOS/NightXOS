"""Extract verified ext images locally, without mounting or modifying them."""
import argparse
import gzip
import hashlib
import json
from pathlib import Path
import shutil
import subprocess
import sys

def digest(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()

def extract(folder):
    info = json.loads((folder / 'source.json').read_text())
    archive = folder / info['file']
    image = archive.with_suffix('')
    if not archive.exists():
        for url in info['urls']:
            part = folder / 'download.part'
            result = subprocess.run(['curl', '-fLsS', '--retry', '2', '-o', part, url])
            if not result.returncode and digest(part) == info['sha256']:
                part.rename(archive)
                break
        else:
            raise ValueError('No verified download')
    elif digest(archive) != info['sha256']:
        raise ValueError('Archive SHA-256 mismatch')
    if not image.exists():
        part = folder / 'image.part'
        with gzip.open(archive) as src, part.open('wb') as dest:
            shutil.copyfileobj(src, dest, 1024*1024)
        part.rename(image)
    checksum = digest(image)
    if checksum != info.get('raw_sha256', checksum):
        raise ValueError('Image SHA-256 mismatch')
    root = folder / 'root'
    if root.exists():
        print(root, 'already present')
        return
    staging = folder / 'root.partial'
    staging.mkdir()
    run = subprocess.run(['debugfs','-R','rdump / root.partial',image.name],
                         cwd=folder, capture_output=True, text=True)
    errors = [s for s in run.stderr.splitlines() if not s.startswith('debugfs ')]
    ownership = sum("Operation not permitted while changing ownership of " in s for s in errors)
    if run.returncode or len(errors) != ownership or not any(staging.iterdir()):
        (folder/'extract.log').write_text(run.stderr)
        raise ValueError('Inspect extract.log and root.partial')
    finish(folder, info, image, checksum, ownership)

def finish(folder, info, image, checksum, ownership):
    root = folder / 'root'
    (folder / 'root.partial').rename(root)
    with (folder/'files.sha256').open('w') as out:
        for path in sorted(root.rglob('*')):
            if not path.is_symlink() and path.is_file():
                print(digest(path), ' ' + str(path.relative_to(root)), file=out)
    report = dict(ownership_warnings=ownership, sha256=info['sha256'], raw_sha256=checksum,
                  raw_size=image.stat().st_size, entries=sum(1 for _ in root.rglob('*')),
                  top_level=sorted(x.name for x in root.iterdir()))
    (folder/'inspection.json').write_text(json.dumps(report,indent=2)+'\n')

if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('name',help='directory name or all')
    name = parser.parse_args().name
    folders = sorted(x.parent for x in Path(__file__).resolve().parent.glob('*/source.json')
                     if name in ('all', x.parent.name))
    if not folders:
        parser.error('unknown image')
    failures = 0
    for folder in folders:
        try:
            extract(folder)
        except (OSError,ValueError,EOFError) as error:
            print(folder.name,error,file=sys.stderr)
            failures += 1
    sys.exit(bool(failures))
