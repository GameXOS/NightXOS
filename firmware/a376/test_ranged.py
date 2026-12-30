from unittest import TestCase
from unittest.mock import patch
from io import BytesIO
import ranged

class Ranges(TestCase):
    @patch('ranged.SIZE', 7)
    @patch('ranged.BLOCK', 4)
    def test_seek(self):
        a = ranged.Archive("https://sf02.click/example")
        def response(req, timeout):
            r = req.get_header("Range")[6:]
            start,end = map(int,r.split("-"))
            x = BytesIO(b'1234567'[start:end+1])
            x.status = 206
            x.headers = {"Content-Range":f"bytes {r}/7"}
            return x
        a.opener.open = response
        a.seek(-4,2)
        self.assertEqual(a.read(), b'4567')
        a.seek(0)
        self.assertEqual(a.read(2), b'12')

    def test_page(self):
        a = ranged.Archive("https://sf02.click/example")
        x = BytesIO(b'<html>')
        x.status = 200
        a.opener.open = lambda *args, **kwargs: x
        with self.assertRaises(ValueError):
            a.read(1)

    def test_pins(self):
        r = dict(ap_missing_for_review=[],components={k:dict(sha256=v) for k,v in ranged.PINS.items()})
        ranged.verify(r)
        r['components']['AP']['sha256']='wrong'
        with self.assertRaises(ValueError):
            ranged.verify(r)
