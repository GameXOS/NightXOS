"""Seekable, bounded HTTP reader for the SamFW TUR BZL5 ZIP64 archive."""
import io
import os
import time
from urllib.request import Request, build_opener
from urllib.error import HTTPError
from samfw import Redirect, checked, AP, BUILD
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
        self.opener = build_opener(Redirect())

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
        req = Request(self.url, headers={"Range": f"bytes={start}-{end}", "Accept-Encoding": "identity"})
        for attempt in range(3):
            try:
                with self.opener.open(req, timeout=90) as resp:
                    if resp.status != 206 or resp.headers.get("Content-Range") != f"bytes {start}-{end}/{SIZE}":
                        raise ValueError("Unexpected response range")
                    block = resp.read(end - start + 2)
                    if len(block) != end - start + 1:
                        raise IOError("Short range")
                    return block
            except HTTPError as exc:
                if exc.code < 500 or attempt == 2:
                    raise
            except OSError:
                if attempt == 2:
                    raise
            time.sleep(2**attempt)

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
    except HTTPError as exc:
        raise SystemExit(f"SamFW HTTP {exc.code}") from None
    except Exception as exc:
        raise SystemExit("BZL5 check failed: " + type(exc).__name__) from None
