from unittest import TestCase
from unittest.mock import patch
from types import SimpleNamespace
import ranged

class Ranges(TestCase):
    @patch('ranged.SIZE', 7)
    @patch('ranged.BLOCK', 4)
    def test_seek(self):
        a = ranged.Archive("https://sf02.click/example")
        def response(cmd, **kwargs):
            start,end = map(int,cmd[cmd.index('--range')+1].split("-"))
            header = f"HTTP/2 206\r\ncontent-range: bytes {start}-{end}/7\r\n\r\n".encode()
            return SimpleNamespace(stdout=header+b'1234567'[start:end+1])
        with patch('ranged.subprocess.run', side_effect=response):
            a.seek(-4,2)
            self.assertEqual(a.read(), b'4567')
            a.seek(0)
            self.assertEqual(a.read(2), b'12')

    def test_page(self):
        a = ranged.Archive("https://sf02.click/example")
        with patch('ranged.subprocess.run', return_value=SimpleNamespace(stdout=b"HTTP/2 200\r\n\r\n<html>")):
            with self.assertRaises(ValueError):
                a.read(1)

    def test_pins(self):
        r = dict(ap_missing_for_review=[],components={k:dict(sha256=v) for k,v in ranged.PINS.items()})
        ranged.verify(r)
        r['components']['AP']['sha256']='wrong'
        with self.assertRaises(ValueError):
            ranged.verify(r)
