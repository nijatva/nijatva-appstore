#!/usr/bin/env python3
"""Sign catalog.json so the app can prove the catalogue it fetched is yours.

    python3 tools/sign_catalog.py                    # sign catalog/catalog.json
    python3 tools/sign_catalog.py path/to/catalog.json

Writes <file>.sig next to it: base64 of an ECDSA P-256 / SHA-256 signature over the
exact bytes of the file. The app pins the matching public key, so any edit that is not
re-signed is rejected and the app falls back to its last verified copy.

The private key stays out of this repository. Keep it somewhere safe: if it is lost you
must ship a new app build with a new pinned key.
"""
import base64
import os
import subprocess
import sys

KEY = os.environ.get("CATALOG_KEY", "keys/catalog-signing-key.pem")


def main() -> int:
    target = sys.argv[1] if len(sys.argv) > 1 else "catalog/catalog.json"
    if not os.path.exists(target):
        print(f"no such file: {target}")
        return 1
    if not os.path.exists(KEY):
        print(f"private key not found: {KEY}\nSet CATALOG_KEY to the .pem path.")
        return 1

    signature = subprocess.run(
        ["openssl", "dgst", "-sha256", "-sign", KEY, target],
        capture_output=True, check=True,
    ).stdout
    out = target + ".sig"
    with open(out, "w") as handle:
        handle.write(base64.b64encode(signature).decode() + "\n")
    print(f"signed {target} -> {out} ({len(signature)} bytes)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
