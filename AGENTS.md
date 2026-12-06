# Instructions for Codex
Read all project Markdown before coding. User is learning native Android; explain each change in simple Indonesian, including why and how to test it. Implement one milestone at a time, no giant unreviewed rewrite.

- Inspect existing Gradle/SDK/JDK setup; use compatible stable versions, never invent build success.
- Start with standard overlay proof of concept, then isolated enhanced flavor. Do not add permissions until needed. No internet, ads, tracking, root, Shizuku, automated taps, screen reading, screenshots, or banking bypass.
- Never automatically enable accessibility or change secure settings. Honor protected windows. No bank notification content; never request credentials or OTP.
- Use event-driven state, lifecycle cleanup, bounded overlay touch region, no idle frame loop, no busy polling. Keep dependencies small.
- Add pure reducer tests, geometry tests and permission failure handling. Run available builds/tests; report exact commands and failures. Never claim physical device testing unless user performed it.
- Keep a CHANGELOG.md and update TESTING.md with actual results. Do not commit secrets, signing keys, device logs containing private data.
- Before each milestone: explain plan and acceptance criteria. After: summarize files, commands, learning points, remaining risks and manual test steps.
