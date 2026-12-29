"""Package an existing Android build output; never synthesize a system image."""
import argparse
import gzip
import hashlib
import os
from pathlib import Path
import shutil
import tempfile
import unittest

def package(source, output, expected):
    source, output = Path(source), Path(output)
    if source.resolve() == output.resolve() or output.exists():
        raise ValueError("Output must be new and distinct")
    if not source.is_file() or source.stat().st_size < 1048576:
        raise ValueError("Missing or undersized build output")
    with source.open("rb") as f:
        header = f.read(4)
        f.seek(1080)
        if header != bytes.fromhex("3aff26ed") and f.read(2) != bytes.fromhex("53ef"):
            raise ValueError("Expected Android sparse or ext4 image")
    output.parent.mkdir(parents=True, exist_ok=True)
    fd, name = tempfile.mkstemp(dir=output.parent)
    digest = hashlib.sha256()
    try:
        with os.fdopen(fd,"wb") as raw, gzip.GzipFile(fileobj=raw, mode="wb", mtime=0, filename="") as gz, source.open("rb") as f:
            for chunk in iter(lambda: f.read(1048576), b""):
                digest.update(chunk)
                gz.write(chunk)
        if digest.hexdigest() != expected.lower():
            raise ValueError("Source checksum mismatch")
        with gzip.open(name,"rb") as f:
            check=hashlib.sha256()
            for chunk in iter(lambda: f.read(1048576), b""):
                check.update(chunk)
        if check.digest()!=digest.digest():
            raise ValueError("Round-trip checksum mismatch")
        os.link(name,output)
    finally:
        os.unlink(name)

class Tests(unittest.TestCase):
    def test_missing(self):
        with tempfile.TemporaryDirectory() as d:
            with self.assertRaises(ValueError):
                package(Path(d)/"missing",Path(d)/"out.gz","0"*64)
    def test_invalid(self):
        with tempfile.TemporaryDirectory() as d:
            p=Path(d)/"bad"; p.write_bytes(b"x"*1048576)
            with self.assertRaises(ValueError):
                package(p,Path(d)/"out.gz","0"*64)

if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("--self-test",action="store_true")
    parser.add_argument("--source")
    parser.add_argument("--output")
    parser.add_argument("--sha256")
    args=parser.parse_args()
    if args.self_test:
        unittest.main(argv=["package_night_system"])
    else:
        if not all((args.source,args.output,args.sha256)):
            parser.error("source, output and sha256 required")
        package(args.source,args.output,args.sha256)
