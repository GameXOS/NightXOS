"""Seekable, bounded HTTP reader for the SamFW TUR BZL5 ZIP64 archive."""
import io
import os

import subprocess
from email.parser import BytesHeaderParser

from samfw import checked, AP, BUILD
from inventory import inventory
from pathlib import Path
import json

SIZE = 9698681050
BLOCK = 16 * 1024**2
PINS = json.loads(Path(__file__).with_name("bzl5-sha256.json").read_text())

class Archive(io.RawIOBase):
    def __init__(self, url):
        self.url = checked(url)
        self.pos = 0
        self.index = -1
        if any(ord(c) < 33 or c in ('"', chr(92)) for c in url):
            raise ValueError("Invalid URL")

    def seekable(self):
        return True

    def tell(self):
        return self.pos

    def seek(self, offset, whence=0):
        pos = (0, self.pos, SIZE)[whence] + offset
        if pos < 0:
            raise ValueError("Negative offset")
        self.pos = pos
        return pos

    def chunk(self, index):
        start = index * BLOCK
        end = min(start + BLOCK, SIZE) - 1
        result = subprocess.run(
            ["curl", "--disable", "--silent", "--fail", "--proto", "=https",
             "--retry", "2", "--max-time", "90", "--max-filesize", str(BLOCK),
             "--suppress-connect-headers", "--dump-header", "-", "--range", f"{start}-{end}",
             "--config", "-"],
            input=f'url = "{self.url}"\n'.encode(), stdout=subprocess.PIPE, check=True, timeout=290)
        headers, sep, block = result.stdout.partition(b"\r\n\r\n")
        status, _, fields = headers.partition(b"\r\n")
        expected = f"bytes {start}-{end}/{SIZE}"
        if (not sep or status.split()[1:2] != [b"206"] or
                BytesHeaderParser().parsebytes(fields)["Content-Range"] != expected or
                len(block) != end - start + 1):
            raise ValueError("Invalid range response")
        return block

    def read(self, n=-1):
        end = SIZE if n < 0 else min(self.pos + n, SIZE)
        if end - self.pos > 32 * 1024**2:
            raise ValueError("Oversized read")
        parts = []
        while self.pos < end:
            index, offset = divmod(self.pos, BLOCK)
            if self.index != index:
                self.data = self.chunk(index)
                self.index = index
            part = self.data[offset:offset+end-self.pos]
            self.pos += len(part)
            parts.append(part)
        return b"".join(parts)

def verify(report):
    if report["ap_missing_for_review"] or {k:v["sha256"] for k,v in report["components"].items()} != PINS:
        raise ValueError("Unexpected BZL5 components")

if __name__ == "__main__":
    try:
        with Archive(os.environ["SAMFW_BZL5_URL"]) as stream:
            stream.seek(-22, 2)
            stream.read(22)  # Surface HTTP errors before ZipFile wraps them.
            verify(inventory(stream, AP, BUILD["cp"], BUILD["csc"]))
        print("Five stock components match the recorded BZL5 hashes.")
    except Exception as exc:
        raise SystemExit("BZL5 check failed: " + type(exc).__name__) from None
