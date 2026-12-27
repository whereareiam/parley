# AGENTS.md

## Parley At A Glance

Parley puts **AI agents into chats** for JVM hosts such as Discord bots and Minecraft plugins. An agent answers a message with the history of its scope (a channel, one member, a thread), the instructions and tools its features contribute (standing, knowledge), and a chain of models at one or more providers, which skips what failed by the kind of failure and asks the next model. Parley builds on LangChain4j: chains are `ChatModel`s, tools are `ToolSpecification`s, providers are LangChain4j's clients.

When changing behavior:

- keep Parley host-agnostic: nothing in it knows a Discord channel, a Minecraft player or a host's config format; hosts map their own settings into Parley's models
- keep it free of Spring and of any injection framework, so Guice and Spring hosts and downgraded Minecraft plugins can all use it
- never retry inside a model client: the chain decides what follows a failure
- an agent's tools never reach outside its sandbox, and nothing is fetched from the network while an agent answers
- keys never appear in a model's text, a log or an exception message

---

## Repository Orientation

### Module Map

- `parley-api`: `Agent`, `Transcript`, `AgentFeature`, `ProviderProtocol` with `ChatProtocol`; `judge` (`Judge`, `JudgeProtocol`, `ListenJudge`, `Classifier`); `model` (`AgentSettings`, `ParleySettings`), `model/chat` (`ChatScope`, `Speaker`, `Utterance`, `Exchange`, `Attachment`), `model/answer` (`Reply`, `ToolUse`, `Usage`), `model/feature` (`Contribution`, `Tool` with its builder, `Tool.Arguments`), `model/provider` (`ProviderSettings`, `ModelReference`, `ChainSettings`, `ChainModel`, `Thinking`, `HealthSettings`, `Failure`), `model/judge` (`JudgeSettings`, `ListenSettings`, `Estimate`, `Judgement`, `ClassifierSettings`, `Category`, `Classification`); `type` (`ScopeKind`, `FailureKind`, `Effort`); `exception` (`ParleyException`, `ChainExhaustedException`, `RefusedRequestException`, `JudgeFailedException`, `ToolArgumentException`).
- root `src/` (artifact `parley`): `Parley`, the door, the one module a host names; it alone depends on `parley-common`.
- `parley-common`: the standard implementation, `chain` (`ProviderChain`, `Health`, `FailureReading`), `agent` (`ChatAgent`, `Conversation`, `Toolbox`, `JsonArguments`), `judge` (`ChainJudge`, `ChatListenJudge`, `ChainClassifier`).
- `parley-provider/provider-anthropic`, `provider-openai`: one chat protocol each, on LangChain4j's clients; `provider-typesafe`: TypeSafe's judging protocol (`TypeSafeProtocol`, `SystemOneJudge`), its own small HTTP client, since its API is not OpenAI's.
- `parley-feature/feature-standing`: `standing-api` (`Standing`, `StandingStore`, `Stance`, `Regard`), `standing-points` (`PointsStanding`, `StandingFeature`, `ImpressionJudges`, `PointsSettings`, `GrudgeSettings`, `Band`).
- `parley-feature/feature-clock` (`ClockFeature`: `now`), `feature-chance` (`ChanceFeature`: `roll`, `pick`).
- `parley-feature/feature-memory`: `memory-api` (`NoteStore`, `Note`), `memory-notes` (`NotesFeature`: `remember`).
- `parley-feature/feature-profile`: `profile-api` (`ProfileSource`, `Profile`), `profile-tool` (`ProfileFeature`: `member_info`).
- `parley-feature/feature-trigger`: `trigger-api` (`Heard`), `trigger-conditia` (`WordsCondition`, `PatternCondition`, `MentionCondition`, `ReplyCondition`, `QuietCondition`, `TriggerParts`, `TriggerTypes`; Conditia is `compileOnly`, the host brings it).
- `parley-feature/feature-knowledge`: `knowledge-api` (`Sandbox`, `KnowledgeSource`), `knowledge-sandbox` (`FolderSandbox`, `SandboxFeature`, `Pruning`, the tools), `knowledge-source/source-git` (`GitSource`), `knowledge-source/source-files` (`FilesSource`).
- `parley-testing`: `ScriptedModel`, `ScriptedProtocol`, `MemoryTranscript`, `TestArguments`.
- `parley-live`: the live suite (`ClassifierTest`, `FailoverTest`, `HistoryTest`, `StandingTest`, `KnowledgeTest`, `MemoryTest`, `ClockTest`, `ThinkingTest`), tests only, never published, run by `liveTest`.
- `build-logic/`: `module-java` (group `me.whereareiam.parley`, Java 21, Lombok, JetBrains annotations, JUnit, publication), `module-api`, `module-compilation` (what every module shares), `module-suite` (the live suite's `liveTest`), `packaging-publication`.
- `docs/content/`: guides for hosts and contributors.

---

## Architecture Rules

- Contracts go into `parley-api` or a feature's `-api`, behavior into `parley-common` and the feature's members.
- A published module declares its public name with `toolkitPublish { artifactId = "parley-..." }`: `parley` or starting with `parley-`, short and independent of its folder, and is listed in `parley-bom`; the build refuses a name without the prefix and a module the BOM leaves out.
- Modules depend only on APIs (`verifyArchitecture`): providers and features never depend on `parley-common` or on each other's implementations; only the root, the door, does.
- What an agent can have is a feature under `parley-feature/`, a family with its own `-api`; how models are reached is a protocol under `parley-provider/`.
- No reflection in Parley's own code. Models are Lombok `@Value` classes below `model/`.
- Public API code has complete Javadocs. Public API changes are compatibility-sensitive.

---

## Dependencies

- Java 21-compatible code and libraries only (JGit stays on 7.x: 8.x needs Java 25).
- Versions live in `gradle/libs.versions.toml`; check the latest version of a new dependency instead of relying on memory.

---

## Build, Test, And Validation

- `./gradlew build` builds, tests and runs every check (`verify*`, `verifyArchitecture`); it is what the pull request checks run.
- `VERSION=<version> ./gradlew publishToMavenLocal` to try a build in a host.
- `PARLEY_LIVE_KEY_FILE=<file> ./gradlew :parley-live:liveTest` runs the live suite against the Claude API; it spends tokens, so `build` leaves it out. Run it after a change to the chain, the agent's messages, a feature's instructions or tools, or a protocol.
- Add or update the closest test when behavior changes; a test of a failure asserts what the failure names.

---

## Branching And Pull Requests

### Branch Flow

- Build each feature, fix, or isolated piece of work in its own `feature/...` branch.
- Merge feature work into `dev` through a pull request. Pull requests are merged by rebase: each commit lands on `dev` as written, so a branch holds clean conventional commits and no fixups.
- Releases are cut from `dev`: publishing the release draft tags the current `dev`.

### Pull Request Checks

- Every pull request gets the metadata check (title and label) and the checks: `./gradlew test build`.
- The `dev` ruleset requires these checks, so no pull request merges with a failing or missing check unless an administrator bypasses it.
- Dependabot groups minor and patch updates into one pull request per ecosystem, and a major update gets a pull request of its own. Our own libraries (`me.whereareiam*`) share one pull request, major updates included. `dependabot-auto-merge.yml` turns on auto-merge for a pull request without a major update, so it merges once the checks pass; one with a major update waits for review. The merge goes through a GitHub App, because a merge by `GITHUB_TOKEN` would not start the workflows of the push to `dev`; its `MERGE_APP_CLIENT_ID` and `MERGE_APP_PRIVATE_KEY` are Dependabot secrets, since a run Dependabot starts gets no Actions secrets. When the checks gain or rename a job, update the required checks of the ruleset.
- Label a pull request with exactly one of `feature`, `change`, `bug`, `dependencies`, or with `skip-changelog`; `major` may accompany a category.
- A run keeps `test-results` as an artifact when a test failed.
- Development builds are started manually and publish a branch-qualified version. A published GitHub release publishes the Maven artifacts.
- Entry workflows only select a trigger and call `reusable-verify.yml` and `reusable-publish.yml`; shared steps come from `whereareiam/devops` and `whereareiam/blockops`.
- The Gradle build cache is on. Pull requests only read caches, so `build-cache.yml` compiles the project and its tests on every push to `dev` and writes the Gradle cache; when the checks start running other tasks before their tests, add those tasks to its command.

### Issues

- A suggestion opens with `suggestion`, the label of an idea not decided on yet. An accepted one trades it for `feature` or `change`; a declined one is closed as not planned.
- A bug report opens with `bug`.

### Release Notes

A merged pull request lands in the release draft as `* <title> ([#<number>](<url>))`, under the category of its label. The draft is written for the developers of hosts, features and providers, so the title and the label decide what they read.

#### Titles

- use the strict format `Area: Description`, with a past-tense description of what changed for the reader: `Introduced`, `Changed`, `Fixed`, `Removed`
- describe the effect, not the implementation: `Chains: Fixed a rate-limited model skipping its whole provider`, not `Chains: Moved the check into Health.fail`
- the draft sorts by the exact area, so spell an area exactly as listed below

Areas for behavior hosts, features and providers notice:

`Agents`, `Chains`, `Providers`, `Tools`, `Standing`, `Memory`, `Profiles`, `Knowledge`, `Triggers`, `Testing`

- reuse an existing area whenever one fits
- add a new area only for something readers recognise by that name, such as a new adapter or platform, and add it to this list, to the issue template's areas and to the pull request template in the same pull request
- never use class names or internal packages as an area: no `ChatAgent`, `Common`, `FailureReading`

`API:` is for changes to the contracts hosts, features and providers compile against: types, methods and their meaning in `parley-api` and the public types of the other modules. The drafter moves `API:` changes out of their category into a closing "For developers" section. A change that is both behavior and API takes the behavior area; mention the API part in the pull request body.

#### Labels

| Label | Use for | Draft section |
| --- | --- | --- |
| `feature` | something new for hosts, features or providers | What’s new |
| `change` | changed behavior or API | Enhancements |
| `bug` | a fix for a bug that shipped in a release | Fixes |
| `dependencies` | a library update | Dependencies |
| `skip-changelog` | anything a reader of the release would not notice | not listed |

Use `skip-changelog` for:

- internal refactors with no effect on hosts, features, providers, or the public API
- build, CI, test, and documentation-only changes
- a fix for a bug that never shipped: when the broken code was introduced after the last release, the fix belongs to the work that introduced it, not to the release notes; compare against the last release tag (`git grep <symbol> <tag>`, `git log <tag>..HEAD -- <path>`) to decide
- changes to something that was itself added after the last release and never shipped

Add `major` next to the category when hosts, features or providers must change on upgrade: an incompatible public API change, or a config form that changed meaning. One `major` pull request makes the draft a major version.

#### Release notes file

The drafter rebuilds the draft on every push to `dev`, so text typed into the draft is lost. Everything written by hand, such as the subtitle, the summary, upgrade notes, and security callouts, lives in `.github/release-notes.md` and is changed through pull requests like any other file.

```markdown
---
version: 0.2.0
---

# Update 0.2.0 - Streaming

One or two sentences about the release.

## Upgrading

* What a host, a feature or a provider has to change.
```

- the content replaces the subtitle and summary placeholders of the draft only while `version` matches the version the draft resolves to; notes of a published release therefore never reach the next draft
- when a change needs a note, add it to this file in the same pull request; if the file names an already published version, start the notes of the next release by replacing the whole file and setting `version` to the version the draft shows
- keep the heading as `# Update <version> - <subtitle>`
- bullets in this file are not sorted into the changelog

#### Publishing a release

- fix the changelog part of the draft by editing titles and labels of merged pull requests, then rerun the `Release drafter` workflow
- the subtitle and summary come from `.github/release-notes.md`; the release workflow stops while a placeholder is left
- the summary names what hosts, features and providers must change on upgrade (everything labelled `major`) and calls out security fixes
- publishing the release verifies the tagged commit and publishes the Maven artifacts to `https://registry.whereareiam.me/maven/packages`; nothing is attached to the release and nothing goes to plugin stores

---

## Documentation Rules

`docs/content/` holds two sections, each a root folder: `developers/` (Using Parley) and `contributing/`. Each page is `<name>/index.md`, ordered by its folder's `meta.json`; links between pages are relative.

- When changing behavior hosts notice, update its guide in the same work.
- Documentation describes the current state; every code example uses real symbols of the current source.

---

## Working Style

- Match the conventions already established in the surrounding module.
- Prefer small, scoped changes over broad cleanup unless cleanup is part of the task.
- If a change touches the chain, the sandbox paths or the transcript, be especially careful: a regression there can spend a provider's balance, let an agent read outside its sandbox, or show one scope's history in another.
