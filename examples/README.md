# Caddyfile examples

Open this directory as a project. The bundled language server opens every sample
in CI and checks the diagnostic codes named by `EXPECT` comments.

| Example | Features | Expected result |
| --- | --- | --- |
| [`secure-reverse-proxy/Caddyfile`](secure-reverse-proxy/Caddyfile) | Completion, hover, structure, folding and formatting | No diagnostics |
| [`imports/Caddyfile`](imports/Caddyfile) | Imports, snippet navigation and named matchers | No diagnostics |
| [`diagnostics/Caddyfile`](diagnostics/Caddyfile) | Migrate `{args.0}`, add the missing argument to `import greet` and try the TLS quick fix | Codes in `EXPECT` comments |
| [`certificates/Caddyfile`](certificates/Caddyfile) | Certificate path navigation and missing-file checks | Two `missing-certificate` diagnostics |

The hostnames use the reserved `.example` domain and the upstreams use the
documentation-only `192.0.2.0/24` range. Never commit a production private key.
