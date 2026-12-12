---
title: Contributing
description: Build, test and change Parley.
---

## Building

- `./gradlew build` builds and tests every module and runs the checks: Shipshape's `verify*` tasks and `verifyArchitecture`.
- `VERSION=<version> ./gradlew publishToMavenLocal` puts a build into the local Maven repository, to try it in a host.

The build uses a Java 21 toolchain and downloads one when the machine has none.

## Modules

```text
parley-api/                         contracts: Agent, Transcript, AgentFeature, ProviderProtocol, models
parley-common/                      Parley, ProviderChain and Health, ChatAgent
parley-provider/
  provider-anthropic/               the Claude API
  provider-openai/                  OpenAI's protocol
parley-feature/
  feature-standing/
    standing-api/                   Standing, StandingStore, Stance
    standing-points/                PointsStanding, StandingFeature
  feature-trigger/
    trigger-api/                    Heard
    trigger-conditia/               the trigger conditions, TriggerParts, TriggerTypes
  feature-knowledge/
    knowledge-api/                  Sandbox, KnowledgeSource
    knowledge-sandbox/              FolderSandbox, SandboxFeature, the tools
    knowledge-source/
      source-git/                   GitSource
      source-files/                 FilesSource
parley-testing/                     ScriptedModel, ScriptedProtocol, MemoryTranscript
```

Modules depend only on APIs: providers and features on `parley-api` and their family's `-api`, never on `parley-common` or each other. What an agent can have goes under `parley-feature/`, each feature a family with its own `-api`; how models are reached goes under `parley-provider/`.

## Where things are decided

- `ChatAgent` builds the messages (`Conversation`), runs the tools (`Toolbox`) and asks its chain; the last round of tools offers none, so the model answers.
- `ProviderChain` asks its models in order; `FailureReading` reads a failure from LangChain4j's exception and the HTTP status beneath it; `Health` keeps what is skipped and until when.
- `FolderSandbox` fills, prunes and swaps fillings; `SandboxPath` keeps every tool inside the sandbox.

Add or update the closest test when behavior changes: `ProviderChainTest`, `FailureReadingTest`, `HealthTest`, `ChatAgentTest`, `ParleyTest`, and the tests beside each feature's classes.
