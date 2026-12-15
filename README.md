# hexquill

**A suite of original Burp Suite extensions for modern attack surface the BApp Store does not yet cover.**

Each extension is a self-contained Gradle module built on the [Montoya API](https://portswigger.github.io/burp-extensions-montoya-api/javadoc/burp/api/montoya/MontoyaApi.html) and ships as a standalone, loadable `.jar`. Vulnerability logic lives in a pure, fully unit-tested `core` package; the Burp integration is a thin layer on top.

| | |
| --- | --- |
| **Language** | Java 21 |
| **Build** | Gradle (multi-module) |
| **API** | Burp Montoya 2026.4+ |
| **Tests** | JUnit 5 — 54 across 6 modules |

## Extensions

| Module | Attack class | Type | Why it is novel |
| --- | --- | --- | --- |
| **charwarp** | Charset best-fit & Unicode normalization injection | Active | Detects filters bypassed when input is normalized (NFKC/NFKD) or best-fit mapped *after* validation. |
| **quicverge** | HTTP/3 advertisement & downgrade desync | Passive | Surfaces `Alt-Svc` HTTP/3 support and the HTTP/3→HTTP/1.1 downgrade smuggling boundary. |
| **streampry** | Server-Sent Events (SSE) analysis | Passive | Parses `text/event-stream` responses and flags cross-origin readability and reflected input. |
| **graphreach** | GraphQL exposure & authorization | Passive | Detects GraphQL endpoints, enabled introspection, and carries field-level authorization differential logic. |
| **protopry** | gRPC-Web & protobuf decoding | Passive | Decodes gRPC-Web framing and the protobuf wire format so otherwise opaque binary RPC is inspectable. |
| **massforge** | JSON mass assignment | Active | Injects privileged fields into JSON bodies and detects server-side acceptance (autobinding). |

## Requirements

- JDK 21 or newer
- A Burp Suite release bundling Montoya API 2026.4 or later

The Gradle wrapper is checked in, so no separate Gradle installation is required.

## Build

```bash
./gradlew build
```

Each module's loadable jar is written to `<module>/build/libs/<module>.jar`, for example `charwarp/build/libs/charwarp.jar`. To build a single module:

```bash
./gradlew :charwarp:build
```

## Install in Burp

1. Open **Burp Suite → Extensions → Add**.
2. Set **Extension type** to **Java**.
3. Select the module jar from `<module>/build/libs/`.

Active-scan modules (`charwarp`, `massforge`) run during an audit; passive modules report as responses pass through Burp.

## Test

```bash
./gradlew test            # all modules
./gradlew :charwarp:test  # one module
```

## Project layout

```
hexquill/
├── settings.gradle.kts        module registry
├── build.gradle.kts           shared Java/JUnit/Montoya configuration
├── gradlew, gradle/           checked-in Gradle wrapper
└── <module>/
    ├── build.gradle.kts       jar name and manifest
    └── src/
        ├── main/java/io/fecailabs/hexquill/<module>/
        │   ├── core/          pure, unit-tested logic
        │   ├── scan/          Montoya scan check
        │   └── <Module>Extension.java   BurpExtension entry point
        └── test/java/...      JUnit 5 suites
```

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). In short: keep platform-independent logic in `core` with tests, target the current Montoya API, and keep each extension in its own module.

## Security

To report a vulnerability in these tools, use GitHub private vulnerability reporting — see [SECURITY.md](SECURITY.md).

## License

Released under the [MIT License](LICENSE).

## Legal

These extensions are intended for authorized security testing and research only. You are responsible for complying with all applicable law and for staying within the scope of any engagement. The authors accept no liability for misuse.
