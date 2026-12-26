---
title: Contributing
description: Build, test and change Parley.
---

## Building

- `./gradlew build` builds and tests every module and runs the checks: Shipshape's `verify*` tasks and `verifyArchitecture`.
- `VERSION=<version> ./gradlew publishToMavenLocal` puts a build into the local Maven repository, to try it in a host.

The build uses a Java 21 toolchain and downloads one when the machine has none.

## The live suite

`parley-live` holds tests that ask a real provider: a chain whose first provider refuses the key falls through to the real one, an agent follows who said what in a shared channel, rude and kind messages move a member's standing, and an agent looks things up in a sandbox and does not make up what it lacks, remembers what a member told it, and reads the clock. They spend tokens, so `test` and `build` leave them out; `liveTest` runs them:

```bash
PARLEY_LIVE_KEY_FILE=/path/to/key ./gradlew :parley-live:liveTest
```

The file holds a Claude API key and nothing else; keep it outside the repository. `PARLEY_LIVE_MODEL` picks the model, Claude Haiku 5.5 when not given, and `PARLEY_LIVE_EFFORT` how far it thinks (an `Effort`), `OFF` when not given; a model that always thinks needs one. A model answers in its own words, so the tests check what an answer must hold (the secret word, no made-up address, points below zero), not its wording.

## Modules

```text
src/                                Parley, the door: the one module a host names
parley-api/                         contracts: Agent, Transcript, AgentFeature, the protocols, judges, models
parley-bom/                         the versions of every published module
parley-common/                      the standard implementation: ProviderChain and Health, ChatAgent, the judges
parley-provider/
  provider-anthropic/               the Claude API
  provider-openai/                  OpenAI's protocol
  provider-typesafe/                TypeSafe's judging models
parley-feature/
  feature-clock/                    ClockFeature: now
  feature-chance/                   ChanceFeature: roll, pick
  feature-memory/
    memory-api/                     NoteStore, Note
    memory-notes/                   NotesFeature: remember
  feature-profile/
    profile-api/                    ProfileSource, Profile
    profile-tool/                   ProfileFeature: member_info
  feature-standing/
    standing-api/                   Standing, StandingStore, Stance, Regard
    standing-points/                PointsStanding, StandingFeature, ImpressionJudges
  feature-trigger/
    trigger-api/                    Heard
    trigger-conditia/               the trigger conditions, TriggerParts, TriggerTypes
  feature-knowledge/
    knowledge-api/                  Sandbox, KnowledgeSource
    knowledge-sandbox/              FolderSandbox, SandboxFeature, the tools
    knowledge-source/
      source-git/                   GitSource
      source-files/                 FilesSource
parley-testing/                     ScriptedModel, ScriptedProtocol, MemoryTranscript, TestArguments
parley-live/                        the live suite, tests only, never published
```

Modules depend only on APIs: providers and features on `parley-api` and their family's `-api`, never on `parley-common` or each other.

A published module names itself in its build file, `toolkitPublish { artifactId = "parley-..." }`: `parley` or a name starting with `parley-`, so its jar says it is Parley's among others, and short and independent of its folder, so moving a folder never changes what hosts write. Add it to `parley-bom` too; the build refuses a name without the prefix and a published module the BOM leaves out. Only Parley's root, the door, depends on `parley-common`, and a host depends on the root. What an agent can have goes under `parley-feature/`, each feature a family with its own `-api`; how models are reached goes under `parley-provider/`.

## Where things are decided

- `ChatAgent` builds the messages (`Conversation`), runs the tools (`Toolbox`, which parses their arguments with `JsonArguments` and answers a `ToolArgumentException` to the model) and asks its chain; the last round of tools offers none, so the model answers.
- `ProviderChain` asks its models in order; `FailureReading` reads a failure from LangChain4j's exception and the HTTP status beneath it; `Health` keeps what is skipped and until when.
- `FolderSandbox` fills, prunes and swaps fillings; `SandboxPath` keeps every tool inside the sandbox.

Add or update the closest test when behavior changes: `ProviderChainTest`, `FailureReadingTest`, `HealthTest`, `ChatAgentTest`, `ParleyTest`, and the tests beside each feature's classes.
