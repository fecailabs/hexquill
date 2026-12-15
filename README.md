# hexquill

A suite of original **Burp Suite** extensions (Montoya API) targeting modern attack surface that the BApp Store does not yet cover. Each extension lives in its own Gradle module and ships as a standalone loadable jar.

## Status

| Module | Focus | State |
| --- | --- | --- |
| **charwarp** | Charset best-fit / Unicode normalization injection (filter & WAF bypass) | shipped |
| quicverge | HTTP/3 downgrade and QUIC desync probing | planned |
| streampry | Server-Sent Events (SSE) attack workbench | planned |
| graphreach | GraphQL field-by-role authorization differential | planned |
| protopry | gRPC-Web / Connect-RPC editor and scanner | planned |
| massforge | Mass assignment radar | planned |

## charwarp

Many stacks transcode or normalize input (NFKC/NFKD, or a legacy "best-fit" charset mapping) *after* a filter or WAF has inspected it. A benign-looking Unicode character such as `＜` (U+FF1C) collapses to `<`, re-introducing a metacharacter the filter believed it had removed.

charwarp registers an active scan check that, for each insertion point, submits payloads whose dangerous characters (`< > " ' / \ ( ) ; = ...`) are replaced by Unicode code points that normalize or best-fit-map back to them. If the response reflects the *transformed* ASCII form while the raw payload is absent, the application normalized the input server-side and the check raises an issue.

The payload and detection logic (`core` package) is pure and fully unit-tested; the Burp integration is a thin layer over it.

## Build

```bash
./gradlew build
```

Per-module jars are written to `<module>/build/libs/<module>.jar` (e.g. `charwarp/build/libs/charwarp.jar`).

## Load in Burp

Burp Suite to **Extensions to Add to Extension type: Java**, select the module jar. Requires a Burp release with Montoya API 2026.4 or later.

## Develop

```bash
./gradlew :charwarp:test
```

Each module keeps its vulnerability logic in a `core` package with JUnit tests, and a thin `scan`/UI layer bound to the Montoya API.

## Legal

For use only against targets you are authorised to test. You are responsible for complying with all applicable law and program scope.
