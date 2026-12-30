from io import BytesIO
import hashlib
import tarfile
from unittest import TestCase
from zipfile import ZipFile
from inventory import inventory, CATALOG

class ArchiveTest(TestCase):
    def test_bzl5_components(self):
        for ap, build in CATALOG['builds'].items():
            out, part = BytesIO(), BytesIO()
            with tarfile.open(fileobj=part, mode='w') as t:
                for name in ['boot.img.lz4','super.img.lz4','vbmeta.img.lz4']:
                    t.addfile(tarfile.TarInfo(name))
            data = part.getvalue()+b'trailer'
            with ZipFile(out, 'w') as z:
                for role in ['AP','CP','BL','HOME_CSC','CSC']:
                    code = build['csc'] if 'CSC' in role else ap
                    z.writestr(f'{role}_test_{code}_test.tar.md5', data)
            report = inventory(out, ap, build['cp'], build['csc'])
            self.assertFalse(report['flash_ready'])
            self.assertEqual([], report['ap_missing_for_review'])
            self.assertEqual(hashlib.sha256(data).hexdigest(), report['components']['AP']['sha256'])
            self.assertEqual(5,len(report['components']))
            with self.assertRaises(ValueError):
                inventory(out,ap,'wrong',build['csc'])
            with ZipFile(out,'a') as z:
                z.writestr(f'AP_{ap}_duplicate.tar.md5',data)
            with self.assertRaises(ValueError):
                inventory(out,ap,build['cp'],build['csc'])

    def test_missing(self):
        out=BytesIO()
        with ZipFile(out,'w'):
            pass
        with self.assertRaises(ValueError):
            inventory(out,'A376BXXS8BZL5','A376BXXS8BZL5','A376BOXM8BZL5')

    def test_reject_previous_revision(self):
        with self.assertRaisesRegex(ValueError, 'Unknown or mixed'):
            inventory(BytesIO(),'A376BXXS7BZK1','A376BXXS7BZK1','A376BOXM7BZK1')
        out = BytesIO()
        with ZipFile(out,'w') as z:
            z.writestr('BL_A376BXXS7BZK1_test.tar.md5', b'')
        with self.assertRaisesRegex(ValueError, 'Unexpected or duplicate'):
            inventory(out,'A376BXXS8BZL5','A376BXXS8BZL5','A376BOXM8BZL5')
