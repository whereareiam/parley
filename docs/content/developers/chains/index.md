---
title: Chains
description: Providers, models and what happens when one fails.
---

A **provider** is one account at an API: a name, the protocol its API speaks (`anthropic` or `openai` for chat models, `typesafe` for [judges](../judging/index.md)), its address when not the protocol's own, and its key. A **model** is written `provider/model`, such as `claude/claude-opus-5-6` or `willow/glm-5.4`; one provider usually offers several. A **chain** is an ordered list of models, and each agent names the chain it asks, so a help agent and a chat agent can ask different models.

```java
new ChainSettings("smart", List.of(ChainModel.parse("claude/claude-opus-5-6"), ChainModel.parse("willow/gpt-6.2-sol")));
new ChainSettings("cheap", List.of(ChainModel.parse("willow/glm-5.4"), ChainModel.parse("claude/claude-haiku-5-5")));
```

## How far a model thinks

Each model of a chain has its own `Thinking`: an `Effort` and the room for it. It belongs to the chain's entry and not to the provider, since models differ in what they take, and one model may answer quickly in one chain and think longer in another:

```java
new ChainSettings("chat", List.of(ChainModel.parse("claude/claude-haiku-5-5", Thinking.off())));
new ChainSettings("help", List.of(
        ChainModel.parse("claude/claude-haiku-5-5", Thinking.of(Effort.MEDIUM)),
        ChainModel.parse("claude/claude-opus-5-6", Thinking.of(Effort.LOW, 8192))));
```

| Effort | The model |
| --- | --- |
| `MODEL_DEFAULT` | thinks as much as it does by itself, which differs by model; so does a model without a `Thinking` |
| `OFF` | does not think |
| `LOW`, `MEDIUM`, `HIGH`, `XHIGH`, `MAX` | decides for each message whether to think and how long, more readily the higher the effort |

The room, 4096 tokens when not given, is what a request allows on top of the answer's most tokens (`AgentSettings.maxReply`, `ProviderSettings.maxTokens`), because the Claude API counts thinking against them. A model that does not think by itself can use that room for a longer answer, so give it `Thinking.off()` where the length matters.

A model refuses an effort it does not take, and the request then fails with a `RefusedRequestException` that names the model. Among the Claude models, Opus 5.6 and Sonnet 5.6 always think and refuse `OFF`; Haiku 4.5 and Opus 4.5 do not take an effort with thinking, so they need `OFF` or the default. [Claude's own table](https://platform.claude.com/docs/en/build-with-claude/thinking/reference/configuration) lists every model. The `openai` protocol leaves thinking to the model: `Parley.of` refuses any other effort than the default there.

## When a model fails

A request goes to the first model of the chain that is not skipped. When it fails, the failure decides what is skipped and for how long, and the next model is asked:

| Failure | Read from | Skipped | For |
| --- | --- | --- | --- |
| down | a timeout, a refused connection, a 5xx or 408 status | the provider | `HealthSettings.down`, 1 minute |
| rate limited | 429 | the model | the time the provider named, else `rateLimited`, 1 minute |
| out of balance | 402, or a balance marker in the error's body | the provider | `outOfBalance`, 30 minutes |
| bad key | 401, 403 | the provider | until `Parley` is built again |
| missing model | 404 | the model | until `Parley` is built again |
| malformed request | another 4xx | nothing | the request fails with `RefusedRequestException`, since the next model would most likely refuse it too |

What is skipped is shared by every chain of one `Parley`: a provider whose balance ran out is skipped by all chains that name it. A model that answers clears its own and its provider's failures. Build `Parley` again when the settings change; it then forgets every failure.

No provider gives a running-out balance a status of its own: the Claude API answers 402, or 400 or 429 naming the credit balance; OpenAI answers 429 with `insufficient_quota`. Each protocol names the words it knows (`ChatProtocol.balanceMarkers`), and a provider's settings add more with `balanceMarker(...)` for an API that words it its own way:

```java
ProviderSettings.builder().name("willow").protocol("openai").url("https://api.hiwillow.tech/v1").key(key)
        .balanceMarker("insufficient balance")
        .build();
```

## Settings

| Setting | Default | Meaning |
| --- | --- | --- |
| `ProviderSettings.timeout` | 2 minutes | how long one answer may take |
| `ProviderSettings.maxTokens` | 4096 | the most tokens one answer may have |
| `ChainModel.thinking` | the model's own | how far a model of a chain thinks before it answers: [How far a model thinks](#how-far-a-model-thinks) |
| `AgentSettings.historyLimit` | 30 | the most messages of the scope's history the agent sees |
| `AgentSettings.historyAge` | any age | how old a message of the scope's history may be for the agent to see it: [History](../index.md#history) |
| `AgentSettings.toolRounds` | 6 | the most times the agent may call tools before it must answer |
| `AgentSettings.maxReply` | the provider's | the most tokens one of the agent's answers may have, whatever the provider allows |

The Claude API's instructions are cached, since they repeat with every message. Each model's own retries are off: the chain decides what follows a failure.

`Reply.getUsage()` gives the tokens an answer took over all its requests, tool rounds included, so a host can budget them. Each token is in one of four counts:

| Count | Tokens |
| --- | --- |
| `getInput()` | read by the models at the ordinary price |
| `getCacheRead()` | read from the provider's cache, at a fraction of that price |
| `getCacheWritten()` | read and kept in the provider's cache for the next request, which the Claude API charges a little more for |
| `getOutput()` | written by the models |

`total()` is all four together. Providers price them differently, so a budget that follows the cost weighs them itself, for example with a tenth of the tokens read from the cache:

```java
Usage usage = reply.getUsage();
long counted = usage.getInput() + usage.getCacheWritten() + usage.getOutput() + usage.getCacheRead() / 10;
```

An OpenAI-compatible API's `getCacheWritten()` stays 0: what it keeps in its cache is part of `getInput()`.

`Reply.getFinish()` says how the model's last message ended: its `Ending` (`ANSWERED`, `CUT_OFF` at the most tokens, `REFUSED`, or `OTHER`) and the kinds of content it held (`TEXT`, `THINKING`, `TOOL_CALLS`), so a host can tell an empty answer's cause. A model that ends with nothing but its thinking is asked once to write its answer. The Anthropic protocol reads the API's own response, which tells a refusal apart and says that a model thought even where it leaves out the text.

A chain is itself a LangChain4j `ChatModel` (`parley.chain("smart")`), so LangChain4j's own services can ask it too. A Claude model of such a chain needs `OFF` or the default effort when a request asks for a response format, such as a JSON schema: LangChain4j has no setting for the effort yet, and Parley's own takes the format's place in the request.
