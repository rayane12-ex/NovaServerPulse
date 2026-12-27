# Contributing

Start with a specific problem that improves this project. Reproduce it on a disposable server with Paper 1.20.1 and Java 17+. For bugs, include plugin version, server build, OS/Java and sanitized logs; don't share server passwords, private player details or tokens.

1. Fork the repository and make a focused branch.
2. Explain why the change helps. Keep metric sampling bounded, synchronous when required by the server API, and free of external telemetry.
3. Add or update tests; run `mvn clean verify`.
4. For in-game behavior, provide reproducible steps and state what you tested.
5. Open a focused pull request. Maintainers review code on its merits.

Do not submit generated spam, trivial duplicate changes, inflated metrics or unsolicited bulk PRs. Be respectful and disclose relevant limitations. By submitting code, you agree your contribution may be distributed under the project's MIT license.
