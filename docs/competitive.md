# Competitive analysis: Caddyfile plugins for JetBrains IDEs

Checked on 2026-12-05 against the JetBrains Marketplace API and each plugin's published description.

| Plugin | Downloads | Latest listed version | Published features |
| --- | ---: | --- | --- |
| [Caddyfile support](https://plugins.jetbrains.com/plugin/27362-caddyfile-support) by xepozz | 95,498 | 2026.2.0 | Syntax highlighting. Its listing says scaffolding, matcher patterns and inspections are “soon”. |
| [Caddyfile](https://plugins.jetbrains.com/plugin/24642-caddyfile) by allape | 16,347 | 0.7.0-beta.1 | Syntax highlighting, reformatting, code blocks/folding, line comments and password hashing. |
| **Caddyfile (GMM)** | — | 0.1.0 | All of the above, free, plus the language-server features below. |

Both existing plugins and Caddyfile (GMM) are free. This plugin intentionally covers every feature their current
Marketplace descriptions advertise:

| Existing feature | Caddyfile (GMM) coverage |
| --- | --- |
| Syntax highlighting | Bundled TextMate grammar for sites, directives, matchers, placeholders, strings, heredocs and comments. |
| Reformatting | **Reformat Code** uses the bundled formatter without Caddy; **Format with caddy fmt** integrates the local binary. |
| Code blocks and folding | Language-server folding ranges for sites, snippets, named routes, directive blocks, heredocs and comment runs. |
| Commenter | The bundled TextMate language configuration declares # line comments. |
| Password hashing | **Tools → Caddyfile → Hash Password for basic_auth** sends the password to caddy hash-password over stdin and copies only the hash. |
| Scaffolding | 12 live templates: site, global options, proxy, files, SPA, PHP, matcher, snippet, handle path, redirect, basic auth and headers. |
| Matcher patterns | Parser, diagnostics, completion, hover and navigation for inline and named request matchers. |
| Inspections | Live diagnostics for syntax, placement, names, references, imports, placeholders, TLS, security and certificates. |

## Features beyond both established plugins

- Context-aware completion and caddyserver.com hover documentation for directives, global options, nested
  subdirectives, matchers and placeholders.
- Go to imported files, snippets, named routes, matchers and certificate files; structure view and breadcrumbs.
- TLS lint against Mozilla intermediate or modern profiles.
- Security lint for an exposed admin API, plaintext basic_auth, public tls internal, unrestricted on-demand TLS
  and Host-controlled proxy upstreams.
- Certificate hover and diagnostics for expiry, key mismatch, SAN mismatch and chain problems; CertView integration.
- caddy validate with clickable source locations and caddy adapt to an opened JSON document.
- Per-project Caddy catalog, module-name allowlist and TLS profile stored in .idea/gmm-caddy.xml.
- Quick fixes to suppress lint on one line, disable a rule, or allow a third-party module name.

All features are available in the free MIT-licensed plugin; there is no paid tier.

## Sources

- [JetBrains Marketplace API: Caddyfile support](https://plugins.jetbrains.com/api/plugins/27362)
- [JetBrains Marketplace API: Caddyfile support updates](https://plugins.jetbrains.com/api/plugins/27362/updates)
- [JetBrains Marketplace API: Caddyfile](https://plugins.jetbrains.com/api/plugins/24642)
- [JetBrains Marketplace API: Caddyfile updates](https://plugins.jetbrains.com/api/plugins/24642/updates)
- [Caddyfile support source](https://github.com/xepozz/caddy-plugin)
- [Caddyfile source](https://github.com/allape/IDEA-Caddyfile-plugin)
