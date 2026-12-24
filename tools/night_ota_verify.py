import hashlib
import json
from cryptography.exceptions import InvalidSignature
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PublicKey


def verify(manifest, signature, trusted_key, image, model, installed_version):
    """Read-only verification; trusted_key must come from local trusted configuration."""
    try:
        Ed25519PublicKey.from_public_bytes(trusted_key).verify(signature, manifest)
        data = json.loads(manifest)
        if not isinstance(data, dict) or data.get('model') != model:
            return False
        version = data.get('version')
        if type(version) is not int or type(installed_version) is not int or not 0 < installed_version < version:
            return False
        digest = hashlib.sha256()
        for chunk in iter(lambda: image.read(1024 * 1024), b''):
            digest.update(chunk)
        return digest.hexdigest() == data.get('sha256')
    except (InvalidSignature, ValueError, TypeError, OSError):
        return False
