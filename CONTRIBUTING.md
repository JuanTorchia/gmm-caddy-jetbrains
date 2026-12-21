# Contributing

Bug reports, documentation fixes, regression fixtures and focused pull requests
are welcome.

## Before you start

- Search [issues](https://github.com/JuanTorchia/gmm-caddy-jetbrains/issues) and
  [Discussions](https://github.com/JuanTorchia/gmm-caddy-jetbrains/discussions).
- Use Discussions for setup questions and proposals that still need shaping.
- Never attach production Caddyfiles, private keys, certificates or credentials.
- Open an issue before a large change so the scope can be agreed first.

## Development

Use JDK 21; Gradle toolchains can provision it. Node.js 22 or newer is required
to run the example language-server check.

```bash
./gradlew test buildPlugin verifyPlugin
node scripts/check-examples.mjs
```

See the development section in [README.md](README.md). Add a regression test for
behavior changes and update [CHANGELOG.md](CHANGELOG.md) under `Next release` when
users or contributors will notice the change.

Keep each pull request focused, explain the user problem and follow the
[Code of Conduct](CODE_OF_CONDUCT.md).

Merging does not publish the plugin. Maintainers select and validate candidates according to
[RELEASE_POLICY.md](RELEASE_POLICY.md).
