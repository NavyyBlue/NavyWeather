# AI usage report

The challenge requires AI to be part of the whole project and its use to be documented. This report says which tools were used, what they did in each phase, what the author decided or corrected, and how the output was checked. Most of it can be traced to the [pull requests](https://github.com/NavyyBlue/NavyWeather/pulls?q=is%3Apr), the [specs](../openspec/specs), the [ADRs](adr/README.md) and the [phase documents](phases); the author's choices that are not recorded there, such as MVI over MVVM, come from the working sessions with the agent.

## In short

- The AI agent wrote most of the code, tests and documents. The author set the direction, chose between alternatives, approved every proposal and every merge.
- The agent worked from an approved spec, not from loose prompts.
- Nothing was accepted only because the agent said it worked: tests, both builds, runs on a phone and on the iOS simulator, and code review decided.

## Tools

| Tool | Used for | Why this tool |
|---|---|---|
| **Claude Code** (Anthropic) | Comparing alternatives, writing specs, ADRs, code, tests and documents, running Gradle and Xcode, and fixing what failed | Quality and efficiency on this kind of work, supported by published data: see [Why Claude Code](#why-claude-code). |
| **Claude Code's `code-review` skill** | Reviewing each phase's diff before merge (Phases 2 and 3) | A separate pass that looks for defects instead of defending what was written. |
| **Android and iOS device tools in Claude Code** | Installing the apps, walking through the flows and taking screenshots | Some problems are visible only in the running app: insets, the keyboard, theme, R8. |
| **OpenSpec** (not an AI tool) | Giving the agent an approved scope and checking the result against it | An agent drifts from the intended scope when it starts from a vague request ([ADR-0001](adr/0001-spec-driven-development-with-openspec.md)). |

A single agent was used instead of several assistants, so one tool had the context of the specs, the decisions and the code.

### Why Claude Code

Claude Code was chosen for quality and efficiency. A multiplatform project has many errors that only appear when each target is built, so the tool had to work on the repository itself: read the code, edit it, run Gradle and Xcode, and fix what fails. That rules out chat assistants and line completion, and leaves the coding agents: Claude Code, Codex, Cursor, Copilot's agent and Gemini's.

Published data supports choosing Claude Code among them (sources consulted on 2026-12-16).

**Quality.** [Android Bench](https://developer.android.com/bench/archive) is the closest match to this project. Google, which makes a competing model, runs it on 30 long Android tasks, including migrations to Kotlin Multiplatform and to Ktor. In the edition of November 25, 2026, the day this repository started, the three best results were Claude models running in Claude Code. The best result of each agent family, plus the model used here:

| Model and agent | Tasks solved | Confidence range | Time per run | Cost per run |
|---|---|---|---|---|
| Claude Fable 5.2, Claude Code | 40.0% | 24.0–54.7 | 84.3 h | $2,989.6 |
| **Claude Opus 5.5, Claude Code** (used in this project) | **37.3%** | 22.0–52.0 | 56.6 h | $1,150.3 |
| GPT 6.1 Sol, Codex | 29.3% | 15.3–42.7 | 26.6 h | $99.5 |
| Gemini 4 Neon, Antigravity | 26.0% | 12.0–40.7 | 25.3 h | $624.0 |

**Efficiency.** Here it means less of the author's time spent correcting failed attempts, so solving more tasks was worth more than speed or price per run. By those two measures Claude Code is **not** the best option: in the same table, Codex is about twice as fast and more than ten times cheaper.

**What the data does not prove:**

- The confidence ranges overlap, so the advantage is likely but not conclusive.
- No agent wins everywhere. A [study of 7,156 pull requests](https://arxiv.org/abs/2602.08915) (MSR 2026) found that Claude Code led in new features (72.6% accepted), which is most of this project, but Codex was ahead overall (77.9% against 71.9%). It had only 139 pull requests from Claude Code, and older models.
- Benchmarks do not measure time saved. [METR](https://metr.org/blog/2026-02-24-uplift-update/), which studies it with experienced developers, describes its own latest data as an unreliable signal. This is one more reason why this report gives no time-saving figure.

## How AI and author worked together

1. The agent writes a **proposal**: scope, requirements with scenarios, design and tasks.
2. The author **reviews and approves** it, or asks for changes. Nothing is added to the repository before this point, except the proposal itself.
3. The agent **implements** it, with a test for each scenario that can be tested.
4. The result is **verified** against the spec, reviewed and run on devices.
5. The author **approves the merge** of the pull request.

## Use in each phase

| Phase | What the agent did | What the author decided or corrected |
|---|---|---|
| Architecture design | Compared architectures and libraries for a KMP weather app and argued for each choice | **MVI instead of MVVM**, which the agent had proposed first. Work in phases, one pull request each, with code and documents in English |
| 0. Spec tooling | Set up OpenSpec and its commands | Asked whether ADRs overlap with specs; after the comparison, **adopted both**. Split the tooling from the build so each pull request could be reviewed |
| 1. Build foundation | Module structure, convention plugins, version catalog, MVI contract | **Material 3 Expressive** in spite of being a pre-release, and **JDK 25** for the Gradle daemon, after comparing it with 21 |
| 2. Core infrastructure | Ktor, Room, DataStore, forecast sync and design system | Questioned **DataStore versus SharedPreferences** before approving. Chose the **Fidelity** color style. Asked what was still open before closing the phase, then asked for the **missing tests and a code review**, which found the defects listed below |
| 3. Favorites and app shell | First feature end to end, both apps, navigation | Chose **placeholder screens** over hiding unfinished features or reordering the phases |
| 4. Search and forecast | The two remaining features and the typeface | Asked what **Google Sans Flex** was when the agent suggested it, and approved it as part of the proposal |
| 5. Quality and documentation | Architecture rules, README and this report | Approved the scope, leaving continuous integration out |

## The four areas the challenge asks about

**Architecture design.** The agent was most useful for comparing options quickly: each ADR lists the alternatives and why they were discarded. The decision stayed with the author; the change from MVVM to MVI shows the first suggestion was not simply accepted.

**Module structure.** The agent proposed layers as packages and moved the repeated Gradle setup to convention plugins, so a new module declares only its role and its own dependencies.

**Shared code.** Logic, UI and most tests were written once in `commonMain` and `commonTest`. Platform code is limited to small `expect`/`actual` pieces: HTTP engine, storage paths, language and dynamic color.

**Android and iOS compatibility.** Problems found and solved with the agent:

| Problem | Solution |
|---|---|
| Ktor's Darwin engine ignores the connect timeout, so iOS was not limited to 10 seconds | Set the socket timeout too, after reading Ktor's source ([ADR-0008](adr/0008-ktor-client-with-native-engines.md)) |
| Each platform keeps private files in a different place | Platform modules choose the path; on iOS, a test checks that the database is in Application Support |
| Typed routes need the serialization plugin where they are read on Kotlin/Native | Applied the plugin in `shared` |
| Each platform used its own system font | One bundled variable font ([ADR-0018](adr/0018-google-sans-flex-typeface.md)) |

## Where the AI was wrong

These defects were in code the agent wrote. They were found by review and tests before each merge:

| Defect | Found by |
|---|---|
| A failed cache write threw an exception that could close the app | Code review, Phase 2 |
| A corrupted preferences file crashed every screen that reads the unit | Code review, Phase 2 |
| Pulling to refresh during the opening refresh was ignored | Code review, Phase 3 |
| The search field never received focus, so the keyboard did not open | New UI test, Phase 4 |
| An architecture rule missed wildcard imports | Breaking each rule on purpose, Phase 5 |
| The tech stack document said Expressive APIs were used only in the design system, but the screens use them too | Checking the documents against the code, Phase 5 |

## Effect on speed and quality

**Speed.** The effort was not measured, so this report gives no time-saving figure. What can be observed:

- The agent repeated the slow loop of a multiplatform build (compile each target, read the error, fix, retry) without the author having to drive each step.
- Comparing libraries, writing ADRs and keeping documents in step with the code was cheap enough to do in every phase. This is the work usually skipped under time pressure.

**Decisions.** Alternatives arrived already compared, so the author's time went into choosing.

**Quality.** It was protected by the process, not by trust in the tool:

- Each phase's requirements are approved before its code is added, with scenarios that become tests.
- Shared tests run on the JVM and on the iOS simulator: 157 and 130 tests at the end of Phase 5, the JVM figure including the architecture rules.
- The architecture rules fail the build when a boundary is crossed, whoever writes the code.
- Both apps were run and walked through, on an Android phone (including the R8 release build) and on the iOS simulator.

## Limits and lessons

- **A passing test proves little until it has failed once.** Two checks in Phase 5 looked green without protecting anything, and only breaking the code on purpose showed it.
- **Ask what is missing.** In Phase 2 the agent had skipped the code review and left scenarios without tests. It listed them when asked, and the review then found two important defects.
- **The agent writes confident documents.** They need checking against the code like everything else.
- **Reading remains the author's job.** The volume of generated code makes small pull requests and short specs more important, not less.
