# MOPP Dev

The `dev` build type is a separate, non-debuggable installation:

| Property | Dev |
| --- | --- |
| Package | `com.weartak.plugin.mopp.dev` |
| Launcher name | `WearTAK Plugin MOPP Dev` |
| Screen and plugin name | `MOPP Dev` |
| Base version | `5.9.0-dev` (versionCode `590` locally) |
| Host | `com.weartak.wearos.dev` only |
| Service permission | `com.weartak.wearos.dev.permission.BIND_PLUGIN` |
| Signer SHA-256 | `a3ed63aa088d53fcd0b5e3f2dabeda4cf06775bbaa0b5d29e4d4a286a16d4830` |

The Dev host owns its signature permission. The plugin declares neither the
production bind permission nor the Dev bind permission. It retains package,
Binder UID, signing, initialization identity and revocation checks on IPC.
Production hosts cannot initialize Dev, even with a matching certificate.
Dev opens only the Dev host. Production/debug identities and signing are unchanged.
Different packages coexist without copying production data.

The typed PPE adapter, host-owned storage, revisions, mutation IDs, timestamps,
reconciliation and lifecycle rules are unchanged. Missing or incompatible host
capability remains an explicit error. Dev packaging is not hardware acceptance
or permission to enable duplicate PPE writers.

## Local build

This lane builds locally from public GitHub source and publishes only to the
[GitHub mirror](https://github.com/aegorsuch/weartak-plugin-mopp).
It does not depend on TAK.gov CI, merges, signing or release publication.
Production workflows remain separate and unchanged.

Use JDK 17 and Android SDK 35. Download the
[exact public SDK source](https://github.com/aegorsuch/weartak-plugin-sdk/archive/e2ee52402cf5738e86e43c3f6f1ce1594bd6e5ec.zip),
whose commit matches `sdk-source.properties`. Its Git tree is
`19874cd3b54bb080b037a7392aa1bd15f760daa6`.
In the extracted SDK directory, run `.\gradlew.bat --no-daemon assembleDebug assembleRelease`
with Android SDK 34 available. Copy the two resulting
`build\outputs\aar\weartak-plugin-sdk-*.aar` files into this project's ignored
`app\libs`. No SDK source overlay is required. Never substitute an untracked SDK
AAR without verifying its exact source, revision and rights.

The pinned SDK predates its license file. The SDK owner's later public
[GPL-3.0-or-later declaration](https://github.com/aegorsuch/weartak-plugin-sdk/commit/5d872045d331a3c807a117dc4301dba78456af6f)
covers original code only; third-party terms remain separate.

On the Windows account that owns the existing Dev signing identity:

```powershell
.\ci\build-dev.ps1
```

The loader uses the existing Windows-user DPAPI-protected
`%LOCALAPPDATA%\WearTAK\DevSigning\signing.clixml`. It never generates a key,
exports credentials, changes production signing, or bypasses PowerShell policy.
Gradle verifies the actual certificate before packaging. Missing credentials or
a different signer fail closed; there is no debug/production signer fallback.
Credentials exist only in the build process environment and are restored on exit.
Do not use Gradle diagnostic logging or publish process/build-environment dumps.

Direct Gradle invocation requires `WEARTAK_DEV_KEYSTORE_FILE`,
`WEARTAK_DEV_STORE_PASSWORD`, `WEARTAK_DEV_KEY_ALIAS`, and
`WEARTAK_DEV_KEY_PASSWORD` in the process environment. Never put passwords in
command arguments, committed properties, or CI logs.

For production-lane regression checks, run `:app:testDebugUnitTest :app:lintDebug`
alongside the Dev tasks. Production `assembleRelease` remains unchanged.
Dev unit tests and lint also run without signing credentials; APK packaging does not.

## Notices and source materials

Dev alone packages [`oss-notices`](../app/src/dev/assets/oss-notices):
full GPLv3 and Apache 2.0 texts, original copyright/license headers,
[`DEPENDENCIES.json`](../app/src/dev/assets/oss-notices/DEPENDENCIES.json)
with exact artifact/POM/source hashes and URLs for all 70 external runtime
components, and [`SDK.json`](../app/src/dev/assets/oss-notices/SDK.json)
with exact SDK/native provenance. Production packaging is unchanged.
Reaudit and regenerate these materials whenever dependencies or SDK inputs change.

The matching source-materials archive must accompany the release, alongside the
exact tagged plugin source. It contains original Maven source JARs/POMs, pinned
SDK source and its subsequent public licensing declaration, and the complete
release-linked graphics-path module (including C++, CMake, export map and Gradle
build definitions). The published graphics-path source JAR omits native code;
its four Kotlin files were matched byte-for-byte to AndroidX revision
`8a05a22af450d589ef911d772a001a49dcb05b71`, identified by the
[1.0.1 release notes](https://developer.android.com/jetpack/androidx/releases/graphics#graphics-path-1.0.1).

Maven source JARs are not complete standalone upstream build trees. An inventory
and source archive alone do not certify every combined-work corresponding-source
obligation or byte-for-byte external binary reproducibility. Retain the immutable
upstream build-infrastructure references and complete final distribution review
before publishing an APK. A signed APK must still be inspected to confirm these
assets are present; merged-assets checks are not a substitute.

## Publication gates

Dev catalog is managed separately. Do not list an unverified local APK.
Before any public prerelease:

1. Verify exact source and redistribution rights for the SDK and dependencies;
   preserve required licenses/notices and provide corresponding source.
2. Obtain commit/push authorization and verify outgoing history and target remote.
   Never publish unrelated local work or alter production release tags.
3. Tag exactly the public source used for the APK, including any SDK source pin
   or reproducible overlay. Build from a clean tree and verify APK signature,
   package, label, version, host-only queries and permission ownership.
4. Publish as a GitHub **prerelease**, not Latest, with source revision, SDK
   provenance, signer fingerprint and APK SHA-256. Use a distinct filename such
   as `WearTAK-Plugin-MOPP-Dev-5.9.0-dev-p0.apk` for a local non-CI build.
5. Coordinate catalog admission and exclusive hardware handoff separately.
   Never install or modify watch data as part of this build.

README changes require the owner's review; this document does not approve any
change to the production release gates.
