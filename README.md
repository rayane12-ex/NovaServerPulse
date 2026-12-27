# NovaServerPulse

A tiny, opt-in health monitor for Paper Minecraft servers. It is designed for admins who need to distinguish **server tick lag** from client rendering or network issues, especially when friends play on lower-end phones.

**No client mod, resource pack, external analytics, permissions elevation, world changes, chunk generation or automatic optimization.** It reads existing server metrics.

## Install

Target: Paper 1.20.1, Java 17 or newer (within Paper's own supported Java versions). No additional plugins required. Other server versions and Bedrock clients via proxies are unverified.

1. Back up your server and stop it.
2. Place the release JAR in your server's `plugins/` directory.
3. Start the server. As an operator, run `/novapulse status`.

## Commands

| Command | Purpose |
| --- | --- |
| `/novapulse` or `/novapulse status` | TPS, average tick duration, JVM heap and online count |
| `/novapulse history` | Up to 12 latest samples |
| `/novapulse worlds` | Number of already-loaded chunks per world |
| `/novapulse hud` | Toggle a small in-game action bar, only for you, until disconnect |

All commands require `novapulse.view` (operators by default); world details additionally require `novapulse.worlds`. The HUD is off by default and may conflict with other action-bar plugins when enabled.

## Interpreting the numbers

20 TPS is the normal tick target. A tick budget is about 50 ms. NovaServerPulse labels a sampled average under 18 TPS or at least 50 MSPT as overloaded; 18–19.5 TPS or 40–50 MSPT is busy. These are simple heuristics, not diagnosis. The one-minute TPS and average tick time have different measurement windows. A single sample doesn't establish why a server is slow. Client FPS, connection speed, and total machine RAM are not measured.

Configuration: `plugins/NovaServerPulse/config.yml`. The default sample interval is 100 ticks; timing will slow if the server itself lags. Optional console warnings require three consecutive overloaded samples and three healthy samples to clear, avoiding repeated warnings.

## Build and test

Install Java 17 and Maven 3.9+. Run:

```sh
mvn clean verify
```

The output is `target/NovaServerPulse-1.0.0.jar`. Core detector tests run automatically; test server behavior separately on a disposable Paper server before production installation.

## Contributing

Genuine bug reports, documentation fixes and useful code changes are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md). This is a small early-stage project, not a claim of widespread adoption.

## License

MIT. See [LICENSE](LICENSE).

## Development note

The initial prototype and test suite were developed with ChatGPT assistance for this project's maintainer. This is an early-stage open-source project.
