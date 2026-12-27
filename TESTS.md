# Verification record (2026-12-27)

Release 1.0.0, compiled against the official Paper 1.20.1 API snapshot (build 178). Java 17 class target (61), compiled with Eclipse ECJ 3.40.0 under Java 21. All six JUnit 5.11.4 tests passed: classification boundaries, sustained alarm/recovery, interrupted streak, bounded immutable history, heap/period calculations, invalid input handling.

A disposable local-only Paper 1.20.1 build 196 server on Java 21 successfully loaded and enabled the actual packaged JAR. Console commands were executed:
- novapulse status: HEALTHY, TPS 19.9, MSPT 6.3, heap and player counts printed.
- novapulse history: two samples printed in order.
- novapulse worlds: loaded chunk counts for three dimensions printed.
- novapulse hud: rejected console use appropriately.
- stop: plugin disabled and disposable test server shut down.

The sandbox prevented Maven's direct DNS resolution, so compilation and JUnit execution used verified-format official dependency JARs downloaded with the supported network path. The Maven workflow is included but its full execution on GitHub Actions has not yet been observed. The test host also reported an unrelated Mojang authentication API/network warning and a default flat-world generation settings warning; no players were joined for this smoke test.

Not tested: actual phone gameplay, players toggling the HUD, in-game permission checks, load/performance benchmarking, other Minecraft versions, or compatibility with other plugins.
