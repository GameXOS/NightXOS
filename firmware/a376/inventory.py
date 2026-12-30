"""Read a stock Samsung archive in one pass without extracting or flashing."""
import argparse
import hashlib
import json
from pathlib import Path
import tarfile
from zipfile import ZipFile

CATALOG = json.loads(Path(__file__).with_name("tur.json").read_text())
CHUNK = 1024 * 1024

class Reader:
    def __init__(self, stream):
        self.stream = stream
        self.digest = hashlib.sha256()

    def read(self, size):
        chunk = self.stream.read(size)
        self.digest.update(chunk)
        return chunk

def inventory(path, ap, cp, csc):
    target = CATALOG['builds'].get(ap)
    if not target or (cp, csc) != (target['cp'], target['csc']):
        raise ValueError('Unknown or mixed device build')
    expected = dict(AP=ap, BL=ap, CP=cp, CSC=csc, HOME_CSC=csc)
    files = {}
    with ZipFile(path) as z:
        if sum(f.file_size for f in z.infolist()) > 32 * 1024**3:
            raise ValueError('Archive exceeds inspection limit')
        for f in z.infolist():
            name = Path(f.filename).name
            role = next((r for r in expected if name.startswith(r+'_')), None)
            if not role:
                continue
            if role in files or not name.endswith('.tar.md5') or expected[role] not in name.split('_'):
                raise ValueError('Unexpected or duplicate component: '+name)
            files[role] = f
        if not {'AP','BL','CP','CSC'} <= files.keys():
            raise ValueError('Missing required Samsung components')
        report = dict(ap=ap, cp=cp, csc=csc, revision=target['revision'], components={},
                      authenticity_verified=False, hardware_tested=False, flash_ready=False)
        for role, f in files.items():
            members = {}
            with z.open(f) as stream:
                reader = Reader(stream)
                with tarfile.open(fileobj=reader, mode='r|', bufsize=CHUNK) as tar:
                    for item in tar:
                        if item.isdir():
                            continue
                        key = Path(item.name).name
                        if not item.isfile() or key in members or len(members) >= 4096:
                            raise ValueError('Unexpected TAR entry')
                        members[key] = item.size
                while reader.read(CHUNK):
                    pass
                if not members:
                    raise ValueError('Empty component')
                report['components'][role] = dict(bytes=f.file_size, sha256=reader.digest.hexdigest(), members=members)
        ap_names = {name.removesuffix('.lz4') for name in report['components']['AP']['members']}
        report['ap_missing_for_review'] = sorted({'boot.img','super.img','vbmeta.img'} - ap_names)
        return report

if __name__ == '__main__':
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument('archive', type=Path)
    for field in ('ap','cp','csc'):
        cli.add_argument('--'+field, required=True)
    args = cli.parse_args()
    print(json.dumps(inventory(args.archive, args.ap, args.cp, args.csc), indent=2))
