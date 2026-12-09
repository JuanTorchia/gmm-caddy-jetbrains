# Caddyfile (GMM) for JetBrains IDEs

[![JetBrains Marketplace](https://img.shields.io/jetbrains/plugin/v/37054?label=JetBrains%20Marketplace&logo=jetbrains)](https://plugins.jetbrains.com/plugin/37054-caddyfile-gmm-)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/37054?label=Downloads)](https://plugins.jetbrains.com/plugin/37054-caddyfile-gmm-)
[![Build](https://github.com/JuanTorchia/gmm-caddy-jetbrains/actions/workflows/build.yml/badge.svg)](https://github.com/JuanTorchia/gmm-caddy-jetbrains/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

**Caddyfile support with a real language server, free.** Catch what Caddy would reject while you type, with
caddyserver.com documentation one hover away.

The plugin bundles the same 0.1.2 language server as the [Caddyfile (GMM) VS Code extension](https://github.com/JuanTorchia/gmm-caddy-vscode). It covers every
feature advertised by the two established JetBrains Caddyfile plugins for free; see
[the competitive analysis](docs/competitive.md).

Built and maintained by [Juan Torchia](https://github.com/JuanTorchia) as part of
[GMM Software Solutions](https://gmmhub.net/). Product page:
[gmmhub.net/products/caddyfile-jetbrains](https://gmmhub.net/products/caddyfile-jetbrains).

## Features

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

## Install

From the [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/37054-caddyfile-gmm-): **Settings → Plugins →
Marketplace**, search for **Caddyfile (GMM)**.

## Settings

Project settings are stored in .idea/gmm-caddy.xml so teams can share the Caddy catalog version, module names and
Mozilla TLS profile. Application settings control the executable paths, diagnostics, completion, TLS/security
rules, certificate reading and CertView CodeLens.

## Development

Requirements: JDK 21. Gradle toolchains can provision it.

    ./gradlew test
    ./gradlew buildPlugin
    ./gradlew verifyPlugin
    ./gradlew runIde

The plugin ZIP is written under build/distributions.

### Bundled language server

src/main/language-server/server.js is built from gmm-caddy-vscode 0.1.2 at the commit pinned in gradle.properties.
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
