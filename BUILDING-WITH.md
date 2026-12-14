# Shipping through nijatva-appstore

The appstore installs apps from a **signed index**, not from a server. It fetches `index-v1.json`,
verifies the signature, and only then offers an install.

## The flow

```
fetch    index-v1.json from nijatva-suite
verify   the signature against the suite key
list     the apps the index names
install  download the APK, verify its certificate, hand it to the system installer
```

The certificate check is the important one. An index that has been tampered with, or an APK served
from somewhere else, is refused because the certificate does not match the one the app pins.

## What the index must contain

```json
{
  "version": 1,
  "apps": [
    { "package": "in.nijatva.clock", "version": "0.1.0",
      "apk": "https://github.com/nijatva/nijatva-clock/releases/download/v0.1.0/app-release.apk",
      "sha256": "...", "cert": "a57ae4b8..." }
  ]
}
```

`sha256` is the APK's hash, `cert` is the signing certificate's fingerprint. Both are checked before
an install. Either one wrong and the install does not happen.

## Adding an app

Nothing in this repository. The app is added to the index in `nijatva-suite` by
`tools/generate_index.py`, which reads the GitHub Releases.

## What this app will not do

**No silent updates.** An update is an install the person pressed.
**No install from outside the index.** There is no "add a repository" URL.
**No analytics on installs.** The appstore does not phone home, because there is nothing to phone.

## The rule

**The index is the only source.** If an APK is not in a signed index, it is not a Nijatva release,
even if it is sitting in a GitHub Release. That is what makes the signature mean something.
