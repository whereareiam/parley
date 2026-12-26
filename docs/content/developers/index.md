---
title: Getting started
description: Put an AI agent into a chat with Parley.
---

Parley puts AI agents into chats. An agent answers a message with the history of its scope (a channel, one member, or a thread), what its features add (how it regards the member, what it knows), and the models of its chain: an ordered list of models at one or more providers, where a provider that is down, rate limited, out of balance or refuses the key is skipped and the next model answers. The host decides when an agent is asked, and posts the answer.

Parley builds on [LangChain4j](https://docs.langchain4j.dev): a chain is a LangChain4j `ChatModel`, tools are LangChain4j tool specifications, and providers are LangChain4j's model clients. It needs no Spring, so it runs in a Spring Boot bot as well as in a Minecraft plugin.

## Dependencies

Parley is published to the [public Maven registry](https://registry.whereareiam.me/maven/packages) under the group `me.whereareiam.parley`, and needs Java 21. Every artifact's name starts with `parley`, and `parley-bom` holds all their versions, so a host names the version once.

| Artifact | What it holds |
| --- | --- |
| `parley-api` | `Agent`, `Transcript`, `AgentFeature`, `ProviderProtocol` and `ChatProtocol`, `Judge`, `JudgeProtocol` and `ListenJudge`; the models `Exchange`, `Attachment`, `Reply`, `ToolUse`, `ChatScope`, `Speaker`, `Utterance`, `Contribution`, `Tool`, the settings, and the exceptions |
| `parley` | `Parley`, the door a host builds its agents with; it brings `parley-api` and Parley's standard implementation, `parley-common`, which a host never names |
| `parley-anthropic` | `AnthropicProtocol`: the Claude API |
| `parley-openai` | `OpenAiProtocol`: OpenAI's API and every API that speaks its protocol, such as resellers' |
| `parley-typesafe` | `TypeSafeProtocol`: TypeSafe's judging models, such as Jev: [Judging while listening](../judging/index.md) |
| `parley-standing-api`, `parley-standing-points` | how an agent regards each member: [Standing](../standing/index.md) |
| `parley-knowledge-api`, `parley-knowledge-sandbox`, `parley-knowledge-source-git`, `parley-knowledge-source-files` | prepared folders an agent reads: [Knowledge](../knowledge/index.md) |
| `parley-memory-api`, `parley-memory-notes` | notes an agent keeps about members: [Memory](../memory/index.md) |
| `parley-profile-api`, `parley-profile-tool` | the host's facts about members, asked with `member_info`: [Profiles](../profiles/index.md) |
| `parley-clock`, `parley-chance` | the general tools `now`, `roll` and `pick`: [Tools](../tools/index.md) |
| `parley-trigger-api`, `parley-trigger-conditia` | when an agent answers, as Conditia conditions: [Triggers](../triggers/index.md) |
| `parley-testing` | `ScriptedModel`, `ScriptedProtocol`, `MemoryTranscript` for tests |
| `parley-bom` | the versions of all of the above, for `platform(...)` |

```kotlin
repositories {
    maven("https://registry.whereareiam.me/maven/packages")
}

dependencies {
    implementation(platform("me.whereareiam.parley:parley-bom:<version>"))
    implementation("me.whereareiam.parley:parley")
    implementation("me.whereareiam.parley:parley-anthropic")
    implementation("me.whereareiam.parley:parley-openai")
}
```

## An agent

```java
ParleySettings settings = new ParleySettings(
        List.of(
                ProviderSettings.builder().name("claude").protocol("anthropic").key(System.getenv("CLAUDE_KEY")).build(),
                ProviderSettings.builder().name("willow").protocol("openai").url("https://api.hiwillow.tech/v1")
                        .key(System.getenv("WILLOW_KEY")).build()),
        List.of(new ChainSettings("smart", List.of(
                ModelReference.parse("claude/claude-opus-5-5"),
                ModelReference.parse("willow/gpt-6.2-sol")))),
        List.of(),
        HealthSettings.defaults());

Parley parley = Parley.of(settings, List.of(new AnthropicProtocol(), new OpenAiProtocol()), Clock.systemUTC());

Agent helper = parley.agent(
        AgentSettings.builder().name("Yui").chain("smart").instructions("You are Yui, the server's helper.").build(),
        transcript,
        List.of());

Reply reply = helper.respond(new Exchange(messageId, ChatScope.thread(threadId), new Speaker(memberId, memberName), text));
```

`respond` blocks until a model answered, so call it off the chat's event thread. It throws `ChainExhaustedException` when no model of the chain could answer, and `RefusedRequestException` when a model refused the request as malformed; both are a `ParleyException`. Tell the member in your own words.

Keys never go into a settings file: read them from the environment or the host's secret store.

## History

The agent reads its scope's history from the host's `Transcript`: `recent(exchange, limit)` returns the latest messages of the exchange's scope before its message (`Exchange.id`, the host's id of it), oldest first, each an `Utterance` with when it was written (`Utterance.at`). A chat that keeps its own history, such as a Discord channel, reads it from there and leaves `record` alone. A scope with no such place, such as one member across channels, keeps it itself in `record`, which the agent calls with the member's message and then its answer, each with the time the agent's clock gave it.

How much history the agent sees is set by two settings of `AgentSettings`: `historyLimit`, the most messages, and `historyAge`, how old a message may be. With a `historyAge` of 15 minutes the agent reads the messages of the last 15 minutes before it answers, still at most `historyLimit` of them, so a greeting in a quiet channel is not answered with a topic from hours earlier. The agent leaves the older messages out itself, so a `Transcript` only returns its latest ones. The message being answered is always read. Without a `historyAge` the agent reads the latest `historyLimit` messages, however old.

People often write one thought in several messages: "Fixed it", then "right, Yui?". What the writer of a message wrote right before it is read as one message with it, as long as there is at most a minute between each and nobody else wrote in between, the agent included.

```java
AgentSettings.builder().name("Yui").chain("smart").instructions("You are Yui.")
        .historyLimit(30)
        .historyAge(Duration.ofMinutes(15))
        .build();
```

Messages from people reach the model as `Name: text`, so it can follow several people in one channel. Text files a member attached, such as a crash log, go with their message as `Exchange` attachments, each under its name.

## Next

- [Chains](../chains/index.md): providers, models, and what happens when one fails.
- [Judging while listening](../judging/index.md): deciding cheaply whether a message is meant for a listening agent.
- [Standing](../standing/index.md) and [Knowledge](../knowledge/index.md): what an agent can have besides its chain.
- [Triggers](../triggers/index.md): when it answers, as Conditia conditions.
- [Memory](../memory/index.md) and [Profiles](../profiles/index.md): what an agent knows about members.
- [Tools](../tools/index.md): writing tools, and `now`, `roll` and `pick`.
- [Extending](../extending/index.md): features and protocols of your own.
