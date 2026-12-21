# Dependency health

Dependency health evidence is scoped to the Build gate described below.

The [Build workflow](.github/workflows/build.yml) resolves exact Maven coordinates, packages a per-JAR inventory
from the built plugin ZIP, runs scanner contract tests, and queries OSV. The JSON inventory, findings and ZIP are
retained as workflow artifacts for 30 days, including on failed runs. Unresolved dependencies, empty inventory,
partial scanner responses and unclassified advisories fail the gate.

The detailed procedure, classification rules and known limits are documented in
[resolved dependency advisory coverage](docs/security/resolved-dependencies.md). In particular, no OSV match is
not a general assurance that no vulnerability exists. The Maven lookup does not cover native IDE or JBR
components, Gradle itself, shaded dependencies, or the bundled JavaScript server's npm dependency graph. The
bundled server is separately pinned by source commit and SHA-256, and its version drift is checked weekly.

Reproduce the dependency gate with JDK 21 from the repository root:

```bash
./gradlew buildPlugin --no-daemon
./gradlew --init-script scripts/security/inventory.init.gradle securityInventory --no-daemon
python3 scripts/security/inventory_package.py
python3 -m unittest discover -s scripts/security -p 'test_*.py'
python3 scripts/security/scan_osv.py
```

Review the latest [Build checks](https://github.com/JuanTorchia/gmm-caddy-jetbrains/actions/workflows/build.yml),
[CodeQL checks](https://github.com/JuanTorchia/gmm-caddy-jetbrains/actions/workflows/codeql.yml),
[bundled server drift checks](https://github.com/JuanTorchia/gmm-caddy-jetbrains/actions/workflows/server-pin-check.yml),
and [Dependabot configuration](.github/dependabot.yml). Report suspected vulnerabilities privately through
[SECURITY.md](SECURITY.md).
