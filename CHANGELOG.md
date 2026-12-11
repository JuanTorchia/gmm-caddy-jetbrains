# Changelog

All notable changes to the plugin are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

## [0.1.3] - 2026-12-11

### Changed

- Bundle Caddyfile (GMM) language server 0.1.3.
- Fail a weekly CI check when Open VSX has a newer `gmm-caddy-vscode` than the bundled server.

## [0.1.2] - 2026-12-09

### Added

- Add realistic examples for secure reverse proxies, imports, expected diagnostics and certificate paths, checked against the bundled language server in CI.
- Add multichannel installation, compatibility, configuration, troubleshooting and community guidance.

### Changed

- Route support questions to GitHub Discussions and expand issue and pull request guidance.

## [0.1.1] - 2026-12-09

### Fixed

- Keep certificate diagnostics and hovers compatible with Node.js 22.
- Correct TLS cipher detection when `NULL` precedes another component.

### Changed

- Update the bundled Caddyfile language server to 0.1.2.

## [0.1.0] - 2026-12-05

### Added

- First public release with validation, completion, hover documentation, navigation, formatting, TLS/security lint, certificate checks, live templates and optional Caddy commands.

[Unreleased]: https://github.com/JuanTorchia/gmm-caddy-jetbrains/compare/v0.1.2...HEAD
[0.1.2]: https://github.com/JuanTorchia/gmm-caddy-jetbrains/compare/v0.1.1...v0.1.2
[0.1.1]: https://github.com/JuanTorchia/gmm-caddy-jetbrains/releases/tag/v0.1.1
