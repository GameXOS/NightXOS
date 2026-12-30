"""Inspect a SamFW download in temporary storage. Never publish firmware."""
from html.parser import HTMLParser
import os
from pathlib import Path
import shutil
import tempfile
from urllib.parse import urljoin, urlsplit
from urllib.request import HTTPRedirectHandler, build_opener
from urllib.error import HTTPError
from inventory import inventory, CATALOG

AP = "A376BXXS8BZL5"
BUILD = CATALOG["builds"][AP]
PAGE = "https://samfw.com/firmware/SM-A376B/TUR/" + AP
LIMIT = 13 * 1024**3

def checked(url):
    u = urlsplit(url)
    if (u.scheme != "https" or u.username is not None or u.port not in (443, None)
            or not (u.hostname in ("samfw.com", "sf02.click") or (u.hostname or "").endswith(".samfw.com"))):
        raise ValueError("Untrusted download location")
    return url

class Redirect(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return super().redirect_request(req, fp, code, msg, headers, checked(newurl))

class Links(HTMLParser):
    def __init__(self):
        super().__init__()
        self.urls = set()

    def handle_starttag(self, tag, attrs):
        link = dict(attrs).get("href") or ""
        name = urlsplit(link).path.split("/")[-1]
        if tag == "a" and (name == BUILD["zip"] or
                (AP in name and "TUR" in name and name.lower().endswith(".zip"))):
            self.urls.add(checked(urljoin(PAGE, link)))

def fetch(url, dest, allow_page=True):
    with build_opener(Redirect()).open(checked(url), timeout=75) as response:
        block = response.read(4096)
        if not block.startswith(b"PK\x03\x04"):
            if allow_page:
                links = Links()
                links.feed((block + response.read(2**20)).decode(errors="replace"))
                if len(links.urls) == 1:
                    return fetch(links.urls.pop(), dest, False)
            raise SystemExit("SamFW returned a page without a unique direct BZL5 TUR ZIP. No archive saved.")
        size = 0
        with dest.open("xb") as out:
            while block:
                size += len(block)
                if size > LIMIT or shutil.disk_usage(dest.parent).free < 512 * 1024**2:
                    raise SystemExit("Archive or disk limit reached")
                out.write(block)
                block = response.read(1024**2)

def main():
    with tempfile.TemporaryDirectory() as temp:
        dest = Path(temp) / "stock.zip"
        fetch(os.getenv("SAMFW_BZL5_URL") or PAGE, dest)
        report = inventory(dest, AP, BUILD["cp"], BUILD["csc"])
        if report["ap_missing_for_review"]:
            raise SystemExit("Incomplete AP inventory")
        print("BZL5 component names checked. Authenticity and device compatibility unverified.")
        for role, info in report["components"].items():
            print(role, info["bytes"], info["sha256"])

if __name__ == "__main__":
    try:
        main()
    except HTTPError as e:
        raise SystemExit(f"SamFW HTTP {e.code}. No package verified.") from None
    except Exception as e:
        raise SystemExit("Download or archive validation failed: " + type(e).__name__) from None
