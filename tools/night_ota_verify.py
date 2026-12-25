import hashlib
import json
from cryptography.exceptions import InvalidSignature
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PublicKey


def verify(manifest, signature, trusted_key, image, model, installed_version):
    """Read-only verification; trusted_key must come from local trusted configuration."""
    if (not isinstance(manifest, bytes) or len(manifest) > 65536
            or not isinstance(signature, bytes) or len(signature) != 64
            or not isinstance(trusted_key, bytes) or len(trusted_key) != 32
            or not isinstance(model, str) or not model or image is None):
        return False
    try:
        Ed25519PublicKey.from_public_bytes(trusted_key).verify(signature, manifest)
        data = json.loads(manifest)
        if not isinstance(data, dict) or data.get('model') != model:
            return False
        version = data.get('version')
        if type(version) is not int or type(installed_version) is not int or not 0 < installed_version < version <= 2**63 - 1:
            return False
        digest = hashlib.sha256()
        for chunk in iter(lambda: image.read(1024 * 1024), b''):
            digest.update(chunk)
        return digest.hexdigest() == data.get('sha256')
    except (InvalidSignature, ValueError, TypeError, OSError):
        return False


if __name__ == '__main__':
    import io
    import unittest
    from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey
    from cryptography.hazmat.primitives.serialization import Encoding, PublicFormat

    class VerificationTests(unittest.TestCase):
        def test_signed_image(self):
            key = Ed25519PrivateKey.generate()
            public = key.public_key().public_bytes(Encoding.Raw, PublicFormat.Raw)
            payload = b'fixture only'
            model = 'SM-A376B/DS'
            manifest = json.dumps(dict(model=model, version=2,
                sha256=hashlib.sha256(payload).hexdigest())).encode()
            sig = key.sign(manifest)
            for name, m, s, k, data, device, version, expected in [
                ('valid', manifest, sig, public, payload, model, 1, True),
                ('image', manifest, sig, public, b'changed', model, 1, False),
                ('manifest', manifest+b' ', sig, public, payload, model, 1, False),
                ('signature', manifest, bytes(64), public, payload, model, 1, False),
                ('device', manifest, sig, public, payload, 'SM-A155F', 1, False),
                ('version', manifest, sig, public, payload, model, 2, False),
                ('oversize manifest', manifest + b' ' * 65536, key.sign(manifest + b' ' * 65536), public, payload, model, 1, False),
                ('short key', manifest, sig, public[:-1], payload, model, 1, False),
                ('short signature', manifest, sig[:-1], public, payload, model, 1, False),
                ('invalid installed version', manifest, sig, public, payload, model, 0, False),
                ('null manifest', None, sig, public, payload, model, 1, False),
            ]:
                with self.subTest(name=name):
                    self.assertEqual(verify(m,s,k,io.BytesIO(data),device,version),expected)

    unittest.main()
