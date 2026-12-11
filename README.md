# Caddyfile (GMM) for JetBrains IDEs

[![JetBrains Marketplace](https://img.shields.io/jetbrains/plugin/v/37054?label=JetBrains%20Marketplace&logo=jetbrains)](https://plugins.jetbrains.com/plugin/37054-caddyfile-gmm-)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/37054?label=Downloads)](https://plugins.jetbrains.com/plugin/37054-caddyfile-gmm-)
[![Build](https://github.com/JuanTorchia/gmm-caddy-jetbrains/actions/workflows/build.yml/badge.svg)](https://github.com/JuanTorchia/gmm-caddy-jetbrains/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

**Caddyfile support with a real language server, free.** Catch what Caddy would reject while you type, with
caddyserver.com documentation one hover away.

The plugin bundles the same 0.1.3 language server as the [Caddyfile (GMM) VS Code extension](https://github.com/JuanTorchia/gmm-caddy-vscode). It covers every
feature advertised by the two established JetBrains Caddyfile plugins for free; see
[the competitive analysis](docs/competitive.md).

Built and maintained by [Juan Torchia](https://github.com/JuanTorchia) as part of
[GMM Software Solutions](https://gmmhub.net/). Product page:
[gmmhub.net/products/caddyfile-jetbrains](https://gmmhub.net/products/caddyfile-jetbrains).

## Install and compatibility

- [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/37054-caddyfile-gmm-) — in the IDE, open **Settings → Plugins → Marketplace** and search for **Caddyfile (GMM)**.
- [GMM product page](https://gmmhub.net/products/caddyfile-jetbrains) — overview, support and links for both editor families.
- [VS Code Marketplace](https://marketplace.visualstudio.com/items?itemName=gmm.gmm-caddy-vscode) and [Open VSX](https://open-vsx.org/extension/gmm/gmm-caddy-vscode) — the sibling extension for VS Code, VSCodium, Cursor, Windsurf, Gitpod and Eclipse Theia.

Compatible with IntelliJ IDEA, PyCharm, WebStorm, GoLand and other JetBrains IDEs
using build **261.26222 or newer** (the 2026.1.4 platform line). The plugin has no
upper build limit; every release is verified against the earliest supported build
and current IntelliJ IDEA and PyCharm platform lines.

## Features

Open the small projects in [`examples/`](examples/README.md) to try each feature:

| Feature | Example |
| --- | --- |
| Completion, hover documentation, structure, folding and formatting | [`secure-reverse-proxy/Caddyfile`](examples/secure-reverse-proxy/Caddyfile) |
| Imports, snippets, navigation and matchers | [`imports/Caddyfile`](examples/imports/Caddyfile) |
| Structural diagnostics, TLS/security lint and quick fixes | [`diagnostics/Caddyfile`](examples/diagnostics/Caddyfile) |
| Certificate paths and missing-file diagnostics | [`certificates/Caddyfile`](examples/certificates/Caddyfile) |

- Validation for directives, global options, nested subdirectives, site addresses, matchers, snippets, named
  routes, imports, placeholders and block structure.
- Context-aware completion and hover documentation for standard Caddy 2.11.9.
- TLS lint against Mozilla intermediate or modern profiles and Caddy-specific security lint.
- Certificate hover and diagnostics for expiry, key mismatch, SAN mismatch and chain problems.
- Go to imports, snippets, named routes, matchers and certificate files; structure view, breadcrumbs and folding.
- **Reformat Code** through the bundled formatter and optional **Format with caddy fmt** through local Caddy.
- TextMate highlighting, line comments and 12 live templates.
- **caddy validate** with clickable source locations, **caddy adapt** to JSON and password hashing for basic_auth.
- CertView X.509 integration when plugin 30727 is installed.
- Per-project catalog version, module-name allowlist and TLS profile in .idea/gmm-caddy.xml.

![Caddyfile diagnostics and security lint](https://raw.githubusercontent.com/JuanTorchia/gmm-caddy-jetbrains/main/screenshots/01-diagnostics.png)

![Caddyfile settings](https://raw.githubusercontent.com/JuanTorchia/gmm-caddy-jetbrains/main/screenshots/02-settings.png)

These are repository-hosted HTTPS images, so Marketplace rendering never depends on a developer machine path.

## File detection

Caddyfile, Caddyfile.*, Caddyfile-*, *.caddyfile, *.Caddyfile and *.caddy are recognized automatically.

## Requirements

- IntelliJ IDEA, PyCharm, WebStorm, GoLand or another JetBrains IDE based on 2026.1.4 or newer.
- Node.js 22 or newer from PATH, or configured in **Settings → Languages & Frameworks → Caddyfile**.
- Optional: Caddy from PATH, or configured in settings, for the explicit validate, adapt, fmt and password commands.

Without Node.js, highlighting, comments and live templates still work. The Caddy binary is never used by the
language server and no command runs unless the user invokes it.

## Settings

Project settings are stored in .idea/gmm-caddy.xml so teams can share the Caddy catalog version, module names and
Mozilla TLS profile. Application settings control the executable paths, diagnostics, completion, TLS/security
rules, certificate reading and CertView CodeLens.

The table below mirrors `CaddySettings.SettingsState` and the UI in
[`CaddyConfigurable.kt`](src/main/kotlin/net/gmmhub/caddy/CaddyConfigurable.kt).

| Setting | Scope | Default | Purpose |
| --- | --- | --- | --- |
| Caddy version | Project | `2.11.9` | Catalog used for validation, completion and hover. |
| Ignored module names | Project / application | Empty | Custom names that are not reported as unknown. |
| Mozilla TLS profile | Project / application | `intermediate` | Select `intermediate` or `modern` lint rules. |
| Node.js executable | Application | `node` from `PATH` | Runtime for the bundled language server. |
| caddy executable | Application | `caddy` from `PATH` | Used only by explicit validate, adapt, fmt and password actions. |
| Validate Caddyfiles | Application | On | Structural and placement diagnostics. |
| Report unknown directives | Application | On | Warn about names outside standard Caddy and the allowlist. |
| Report missing imported and certificate files | Application | On | Information diagnostics for unresolved paths. |
| Report unknown request placeholders | Application | On | Catch likely placeholder typos. |
| TLS lint / disabled TLS rules | Application | On / empty | Mozilla TLS checks and global rule suppression. |
| Security lint / disabled security rules | Application | On / empty | Conservative Caddy-specific security checks and suppression. |
| Inspect certificates and keys | Application | On | Expiry, key, SAN and chain checks. |
| Warn days before expiry | Application | `30` | Certificate expiry warning window. |
| Read certificates outside the project | Application | Off | Opt in to local paths such as `/etc/letsencrypt`. |
| Complete directives and values | Application | On | Context-aware language-server completion. |
| Show Open in CertView | Application | On | CodeLens when CertView X.509 is installed. |

## FAQ and troubleshooting

**Why is there highlighting but no diagnostics or completion?** The language
server needs Node.js 22 or newer. Configure it in **Settings → Languages &
Frameworks → Caddyfile**, restart the language server and check IDE notifications.

**Why is a custom module reported as unknown?** Add its names to **Ignored module
names** for the project so the team shares them, or at application scope for your
machine.

**Why do validate, adapt or fmt fail while editing works?** Those explicit actions
use a local Caddy binary; the language server does not. Configure the Caddy
executable or use the bundled formatter and validation.

**Why are certificate paths not inspected?** Files outside the project are skipped
unless **Read certificates outside the project** is enabled. Only opt in for
projects you trust.

**Where should I ask for help?** Use
[GitHub Discussions](https://github.com/JuanTorchia/gmm-caddy-jetbrains/discussions/categories/q-a).
Use the bug form for reproducible failures and [SECURITY.md](SECURITY.md) for vulnerabilities.

## Development

Requirements: JDK 21. Gradle toolchains can provision it.

    ./gradlew test
    ./gradlew buildPlugin
    ./gradlew verifyPlugin
    ./gradlew runIde

The plugin ZIP is written under build/distributions.

Read [CONTRIBUTING.md](CONTRIBUTING.md), [CHANGELOG.md](CHANGELOG.md),
[CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md), [SECURITY.md](SECURITY.md) and
[SUPPORT.md](SUPPORT.md) before contributing or reporting sensitive problems.

### Bundled language server

src/main/language-server/server.js is built from gmm-caddy-vscode 0.1.3 at the commit pinned in gradle.properties.
Its SHA-256 is also pinned and checked by every build. The source repository is not needed by CI or plugin
users. The TextMate grammar and language configuration come from the same source.

To update it, build the server in the source repository, copy server.js and the TextMate files, update the source
commit, version and SHA-256 in gradle.properties, then run a clean build and Plugin Verifier.

### Publishing

The Marketplace plugin is [37054](https://plugins.jetbrains.com/plugin/37054-caddyfile-gmm-). Publishing a vX.Y.Z
GitHub release runs the release workflow, which signs the ZIP and uploads it with the secrets of the
jetbrains-marketplace environment (PUBLISH_TOKEN, CERTIFICATE_CHAIN, PRIVATE_KEY and PRIVATE_KEY_PASSWORD).

## License

[MIT](LICENSE)
