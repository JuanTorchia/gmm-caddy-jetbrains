# Changelog

All notable changes to the plugin are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Next release]

### Added

- Report configurations that Caddy 2.11.9 rejects and that had no diagnostics: upstreams with a path, mixed schemes or an invalid port; more than one matcher in `handle`, `route` or `handle_path`; blocks written on one line, such as `handle /x { respond ok }`; `http://` sites on the HTTPS port and the reverse; and missing or invalid arguments, such as `health_interval 10` without a unit or `email` without an address.
- Report `reverse_proxy localhost:8080/api`. Caddy accepts it, but answers 502 to every request. The message says where the path goes.
- Warn about encodings, load balancing policies, log outputs and log formats that are not part of Caddy, such as `lb_policy roundrobin`. Names added by plugins can be listed in the ignored module names setting.

### Fixed

- Accept the global options block after one or more snippets, as Caddy 2.11.9 does. After a site, a named route or another global options block it is still an error.

### Changed

- Bundle the Caddyfile language server 0.5.0 plus its unreleased changes above.

## [0.4.0] - 2026-12-28

### Added

- Suggest the correct name for a misspelled directive. `reverse_proxi` now reports `Did you mean "reverse_proxy"?`, with a quick fix that replaces only the directive name. There is no suggestion when the name is very short, when two directives are equally close, or when the match is not allowed in that block, so custom plugin directives are rarely mistaken for typos.

### Changed

- Bundle the Caddyfile language server 0.5.0.
- New plugin icon, matching the other GMM plugins.
- The first line of the Marketplace description now says that sites addressed by environment variables, such as `{$DOMAIN}`, are supported.

## [0.3.4] - 2026-12-21

### Fixed

- Keep highlighting the rest of a block after an unquoted regular expression with a quantifier, such as `@br path_regexp ^/a{2}$` or `header_regexp X-Id ^[a-f0-9]{8}$`. The `}` of `{2}` closed the site block, so the following lines lost their colors. A `}` now closes a block only as a token of its own, and `{n}`, `{n,}` and `{n,m}` are highlighted as quantifiers. The grammar comes from the Caddyfile language server 0.4.4, now the bundled version; the server itself is unchanged.

## [0.3.3] - 2026-12-20

### Fixed

- Bundle the Caddyfile language server 0.4.3. It no longer crashes when a Caddyfile references a path it cannot read, such as `tls /etc/ssl/private/site.key` or `import /root/...` as a normal user: such paths are reported as missing and diagnostics keep working. Sites whose address is only an environment placeholder, such as `{$SERVER_NAME:localhost} {` in the FrankenPHP, symfony-docker and API Platform Caddyfiles, are now checked. `not file { try_files ... }` is accepted, as Caddy does.

### Changed

- The directives and global options of common plugins (FrankenPHP, Mercure, Vulcain, crowdsec, `rate_limit`, Coraza, caddy-security, cache-handler and others) are no longer reported as unknown.

## [0.3.2] - 2026-12-18

### Fixed

- Bundle the Caddyfile language server 0.4.2. A site address list that continues on the next line after a trailing comma, such as `example.com,` followed by `www.example.com {`, is read as one site, as Caddy does: it no longer reports an unknown directive or leaves the rest of the file unchecked. The first line of such a list is highlighted as a site address too.

## [0.3.1] - 2026-12-17

### Changed

- Rename the plugin to Caddy Caddyfile (GMM) and open the description with what it does for the Caddy web server, so Marketplace searches for Caddy find it.

## [0.3.0] - 2026-12-17

### Added

- Bundle the Caddyfile language server 0.4.0. It reports sites with the same hosts and port and different `client_auth` (`client-auth-conflict`), and a host with its own site that does not inherit a wildcard site's `client_auth` (`sec-client-auth-not-inherited`, listed under disabled security rules).

## [0.2.0] - 2026-12-14

### Added

- Bundle the Caddyfile language server 0.3.0. It warns when a static import supplies too few arguments for a local snippet and offers a quick fix to migrate `{args.0}` to `{args[0]}`.

## [0.1.6] - 2026-12-13

### Fixed

- Keep the highlighting of a site block intact when a matcher definition uses a placeholder, such as `@host host {$DOMAIN}` or ``@cel expression `{path}.startsWith("/a")` ``: the placeholder's `}` no longer ends the site block, so the directives after it stay highlighted.
- Highlight site addresses written with environment variables, such as `{$DOMAIN:localhost} {`, as a site block.
- Highlight the directive name that opens a nested block (for example `handle` in `handle @api {`).

## [0.1.5] - 2026-12-13

### Added

- Add **Help → Caddyfile (GMM): Star on GitHub / Report Issue** to open the repository, the issue forms or Discussions.
- Ask for a Marketplace rating or a GitHub star at most twice, never in the first session and only after Caddyfiles were validated, formatted or saved on five days over two weeks, with **Later** and **Don't ask again**. No telemetry.
- Compare every Caddyfile plugin on JetBrains Marketplace in the README.

### Changed

- Point the Marketplace vendor link to the GitHub repository.

## [0.1.4] - 2026-12-13

### Fixed

- Bundle Caddyfile (GMM) language server 0.1.4: a file imported by another Caddyfile (for example `sites/*` imported by the main `Caddyfile`) no longer reports `undefined-snippet` or `undefined-named-route` for snippets and routes that its importers define.

### Changed

- Run the Plugin Verifier against the latest stable 2026.3.1 builds (IntelliJ IDEA 263.8311.190, PyCharm 263.8311.194) instead of 263.7307.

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

[Next release]: https://github.com/JuanTorchia/gmm-caddy-jetbrains/compare/v0.3.4...HEAD
[0.1.5]: https://github.com/JuanTorchia/gmm-caddy-jetbrains/compare/v0.1.4...v0.1.5
[0.1.4]: https://github.com/JuanTorchia/gmm-caddy-jetbrains/compare/v0.1.3...v0.1.4
[0.1.3]: https://github.com/JuanTorchia/gmm-caddy-jetbrains/compare/v0.1.2...v0.1.3
[0.1.2]: https://github.com/JuanTorchia/gmm-caddy-jetbrains/compare/v0.1.1...v0.1.2
[0.1.1]: https://github.com/JuanTorchia/gmm-caddy-jetbrains/releases/tag/v0.1.1
