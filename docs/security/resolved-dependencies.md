# Resolved dependency advisory coverage

The Build workflow exports `build/security/inventory.json`
using `scripts/security/inventory.init.gradle`. It records exact Maven
coordinates separately for runtime candidates, compile/IDE classpath, tests,
integration tests (when present), and build plugins. Unresolved dependencies
or an empty inventory fail the gate instead of becoming a clean result.

`scripts/security/scan_osv.py` queries the maintained OSV Maven database with
those exact coordinates. Only public coordinates and versions are sent, not
source files, paths, certificates or credentials. Partial responses, HTTP errors
and malformed results fail. Any unclassified advisory fails. Narrow package/version/advisory/scope reviews
retain raw findings and expire; new, changed, stale or expired findings fail. JSON inventory and findings are retained for
30 days, including failed runs. Seven local contract tests cover missing results
and invalid inventories. The same commands run locally and in CI.

This is not complete platform coverage. Runtime candidates can include
IDE-provided dependencies; membership alone does not prove inclusion in the
plugin ZIP. Native IDE/JBR components, Gradle itself, local/project artifacts
and JavaScript bundles are outside this Maven advisory lookup. The bundled language server is separately pinned
to its private source commit and SHA-256. No match in OSV means no
match in that source, not a general assurance of no vulnerabilities.

Reproduce in CI/JDK21:

```sh
./gradlew --init-script scripts/security/inventory.init.gradle securityInventory --no-daemon
python3 -m unittest discover -s scripts/security -p 'test_*.py'
python3 scripts/security/scan_osv.py
```

This change adds verification only. It does not modify product dependencies,
IDE compatibility or publish a Marketplace version. Reverting removes the scan.

The pinned JavaScript server, source commit and SHA live in gradle.properties. This Maven scan does not cover its
bundled npm dependencies; the 0.1.0 source and server production lockfiles were also checked with `npm audit` on
2026-12-05 and reported zero advisories.


Actual plugin ZIPs and a per-JAR SHA-256/Maven-metadata inventory are retained
alongside the Gradle coordinates. This distinguishes the built payload from
IDE/test/build classpaths. JARs without Maven metadata are explicitly unmapped
and require review (including identifying this project's own output); they
are never interpreted as third-party libraries with a clean advisory result.
Shaded dependencies and non-JAR payloads remain explicit coverage limits.

## Build-tool security updates

The build pins Kotlin 2.4.20, Jackson 2.23.0 and jsoup 1.24.1 to corrected build-only versions. The independent
resolved scan and Plugin Verifier validate the result before integration. These dependencies are not shipped as
plugin runtime libraries.

Undertow 2.4.4.Final has a raw feed match for a CNA-rejected CVE with conflicting affected-range metadata.
Upstream's localhost repository shim uses path-template parameters, not the described servlet multipart parameter
path. [Issue #1](https://github.com/JuanTorchia/gmm-caddy-jetbrains/issues/1) tracks the exact build-only review
through 2026-12-30. No other advisory is accepted by it.
