import unittest
from unittest.mock import patch
from io import BytesIO
from tempfile import TemporaryDirectory
from pathlib import Path
from samfw import checked, fetch, PAGE

class SourceTest(unittest.TestCase):
    def test_hosts(self):
        for url in (PAGE, 'https://sf02.click/v2/example'):
            self.assertEqual(checked(url), url)
        for url in ('http://sf02.click/', 'https://sf02.click.example/', 'https://example.org@sf02.click/', 'https://localhost/'):
            with self.assertRaises(ValueError):
                checked(url)

    @patch('samfw.build_opener')
    def test_interstitial(self, opener):
        with TemporaryDirectory() as d:
            path = Path(d)/'stock.zip'
            opener.return_value.open.return_value = BytesIO(b'<html>Just a moment</html>')
            with self.assertRaises(SystemExit):
                fetch(PAGE, path)
            self.assertFalse(path.exists())
