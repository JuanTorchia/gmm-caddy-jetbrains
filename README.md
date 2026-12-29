# Caddy Caddyfile (GMM) for JetBrains IDEs

[![JetBrains Marketplace](https://img.shields.io/jetbrains/plugin/v/37054?label=JetBrains%20Marketplace&logo=jetbrains)](https://plugins.jetbrains.com/plugin/37054-caddyfile-gmm-)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/37054?label=Downloads)](https://plugins.jetbrains.com/plugin/37054-caddyfile-gmm-)
[![Build](https://github.com/JuanTorchia/gmm-caddy-jetbrains/actions/workflows/build.yml/badge.svg)](https://github.com/JuanTorchia/gmm-caddy-jetbrains/actions/workflows/build.yml)
[![CodeQL](https://github.com/JuanTorchia/gmm-caddy-jetbrains/actions/workflows/codeql.yml/badge.svg)](https://github.com/JuanTorchia/gmm-caddy-jetbrains/actions/workflows/codeql.yml)
[![Bundled server drift](https://github.com/JuanTorchia/gmm-caddy-jetbrains/actions/workflows/server-pin-check.yml/badge.svg)](https://github.com/JuanTorchia/gmm-caddy-jetbrains/actions/workflows/server-pin-check.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![GitHub stars](https://img.shields.io/github/stars/JuanTorchia/gmm-caddy-jetbrains?style=social)](https://github.com/JuanTorchia/gmm-caddy-jetbrains)

**Caddyfile support with a real language server, free.** Catch what Caddy would reject while you type, with
caddyserver.com documentation one hover away.

Open source on GitHub. If it helps you, [a star](https://github.com/JuanTorchia/gmm-caddy-jetbrains) helps others find it.

The plugin bundles the 0.5.0 language server, plus the unreleased changes listed in the [changelog](CHANGELOG.md), of the [Caddyfile (GMM) VS Code extension](https://github.com/JuanTorchia/gmm-caddy-vscode). It covers every
feature advertised by the two established JetBrains Caddyfile plugins for free; see
[how it compares](#how-it-compares).

Built and maintained by [Juan Torchia](https://github.com/JuanTorchia) as part of
[GMM Software Solutions](https://gmmhub.net/). Product page:
[gmmhub.net/products/caddyfile-jetbrains](https://gmmhub.net/products/caddyfile-jetbrains).

## Release quality and cadence

Changes accumulate on `main` under [Next release](CHANGELOG.md#next-release). A merge does not publish the plugin.
Stable releases are limited to at most one per week, scheduled for Monday. Before publication, the exact candidate
commit must have green build and tests, Plugin Verifier, resolved-dependency security, CodeQL and bundled-server
drift evidence. Only a CVE remediation or a critical crash fix may bypass the Monday schedule.

There is no JetBrains Marketplace EAP channel configured. If one is added, its availability and opt-in instructions
will be announced publicly. See the [release policy](RELEASE_POLICY.md) for the full gate and supported commands,
[dependency health](DEPENDENCY_HEALTH.md) for coverage limits, and
[GitHub Releases](https://github.com/JuanTorchia/gmm-caddy-jetbrains/releases) for published history.

## Install and compatibility

- [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/37054-caddyfile-gmm-) — in the IDE, open **Settings → Plugins → Marketplace** and search for **Caddy Caddyfile (GMM)**.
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
- Each static import of a snippet defined earlier in the same file is checked separately. For example,
  `import greet hello` supplies `{args[0]}` but leaves `{args[1]}` missing. Use the quick fix on `{args.0}`
  to migrate it to `{args[0]}`. The check skips variadic slices, dynamic targets or arguments and duplicate definitions.
- Sites with the same hosts and port and different `client_auth`, such as `example.com` and `example.com:443`, are
  errors (Caddy 2.11.9 rejects them). A host with its own site and no `client_auth` next to a `*.example.com` that sets
  it gets a security lint note, since Caddy 2.11.6 no longer applies the wildcard's mTLS to it.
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

## How it compares

Every Caddyfile plugin on JetBrains Marketplace as of December 2026, from each listing, the Marketplace API and the
public repositories (checked 2026-12-13). Features are those each plugin advertises; all are good choices for
different needs.

| Plugin | Price | Latest Marketplace release | Advertised features | Source |
| --- | --- | --- | --- | --- |
| **Caddy Caddyfile (GMM)** | Free, MIT | 0.1.4 (2026-12) | Language-server validation, completion, hover docs, navigation, formatting, TLS/security lint, certificate diagnostics, quick fixes, live templates, `caddy validate`/`adapt`/`fmt` | [GitHub](https://github.com/JuanTorchia/gmm-caddy-jetbrains), maintained |
| [Caddyfile support](https://plugins.jetbrains.com/plugin/27362-caddyfile-support) (xepozz) | Free | 2026.2.0 (2026-07-06) | Syntax highlighting; scaffolding, pattern matching and inspections listed as "soon" | [GitHub](https://github.com/j-plugins/caddy-plugin), last commit 2026-08-12 |
| [Caddyfile](https://plugins.jetbrains.com/plugin/24642-caddyfile) (allape) | Free | 0.7.0-beta.1 (2025-08-07) | Highlighting, reformatting, code blocks, commenter, password hashing; the README adds completion, documentation and find usages for matchers and snippets | [GitHub](https://github.com/allape/IDEA-Caddyfile-plugin), actively maintained (last commit 2026-12-09) |
| [Caddyfile Pro](https://plugins.jetbrains.com/plugin/32813-caddyfile-pro) (for2na) | Paid, 30-day trial | 2026.1.1 (2026-07-09) | Completion, inline docs, placeholders, unknown/duplicate checks, `caddy fmt`-style formatting, folding, structure view, live templates | Not listed |
| [Caddyfile Studio](https://plugins.jetbrains.com/plugin/36370-caddyfile-studio) (OpsToolkit) | Freemium | 1.0.1 (2026-11-22) | Free: highlighting, formatting, folding, structure view, navigation, rename. Licensed: completion, quick docs, inspections with quick fixes | Not listed |
| [Caddyfile Atlas](https://plugins.jetbrains.com/plugin/36623-caddyfile-atlas) (Jules Imbert) | Freemium | 2026.1.0 (2026-11-30) | Highlighting, error-tolerant parsing, completion, navigation, formatting, inspections with quick fixes, hover docs | Not listed |
| [Caddyfile Studio by Digiverse](https://plugins.jetbrains.com/plugin/36638-caddyfile-studio-by-digiverse) | Freemium | 1.0.1 (2026-12-01) | Free: highlighting, formatting, folding, structure view, parser errors. Pro: completion, docs, inspections, navigation, `caddy validate` | Not listed |

Why this plugin: every feature is free and open source, it shares its language server with the
[VS Code extension](https://github.com/JuanTorchia/gmm-caddy-vscode), and none of the other listings advertise
TLS/security lint or certificate diagnostics. If you need something else, pick what fits; the
[feature mapping](docs/competitive.md) covers the two oldest plugins in detail.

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
| Check request placeholders and snippet arguments | Application | On | Report unknown request placeholders, missing arguments and deprecated `{args.N}` syntax. |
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

**Will the plugin ask me for a rating?** At most twice, never in the first session, and only after you have
validated, formatted or saved Caddyfiles on at least five days over two weeks. The notification offers **Rate**,
**Star on GitHub**, **Later** and **Don't ask again**; nothing is sent anywhere. The same links are always in
**Help → Caddyfile (GMM): Star on GitHub / Report Issue**.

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
[CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md), [SECURITY.md](SECURITY.md), [DEPENDENCY_HEALTH.md](DEPENDENCY_HEALTH.md) and
[SUPPORT.md](SUPPORT.md) before contributing or reporting sensitive problems.

### Bundled language server

src/main/language-server/server.js is built from gmm-caddy-vscode 0.5.0 plus unreleased changes, at the commit pinned in gradle.properties.
Its SHA-256 is also pinned and checked by every build. The source repository is not needed by CI or plugin
users. The TextMate grammar and language configuration come from the same source.

To update it, build the server in the source repository, copy server.js and the TextMate files, update the source
commit, version and SHA-256 in gradle.properties, then run a clean build and Plugin Verifier.

### Publishing

Follow [RELEASE_POLICY.md](RELEASE_POLICY.md). The Marketplace plugin is
[37054](https://plugins.jetbrains.com/plugin/37054-caddyfile-gmm-). Publishing a `vX.Y.Z` GitHub Release triggers
the release workflow, which builds and verifies the tagged commit, publishes it to JetBrains Marketplace and
attaches the resulting ZIP to the GitHub Release.

## License

[MIT](LICENSE)
