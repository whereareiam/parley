---
title: Extending
description: Features and protocols of your own.
---

## A feature

A feature is anything an agent has besides its chain. Before each answer, the agent asks every feature for a `Contribution`: paragraphs added to its instructions, and tools the model may call, written as [Tools](../tools/index.md) describes. A feature that asks a judge or a model for it gives the tokens as the third argument, and they count towards the answer's.

```java
public final class TimeFeature implements AgentFeature {
    private final Clock clock;

    public TimeFeature(Clock clock) {
        this.clock = clock;
    }

    @Override
    public Contribution contribute(Exchange exchange) {
        return new Contribution(List.of("It is now " + clock.instant() + "."), List.of());
    }
}
```

A tool throws a `ToolArgumentException` for a mistake the model can correct, which Parley answers to the model; any other exception is a fault of the host or the feature and ends the answer. Two features must not contribute tools of the same name.

## A protocol

A protocol is how a provider's API is reached, named by provider settings. A `ChatProtocol` builds the LangChain4j `ChatModel` of one model of a provider and names the words its errors use for a balance that ran out. It gives the model the `Thinking` its chain asks for, or throws an `IllegalArgumentException` when the API has no such setting, and returns the tokens to keep free for it from `reserved`. It turns its client's own retries off; the chain decides what follows a failure. An API that counts what its cache served overrides `usage`, so those tokens reach `Usage.getCacheRead()` and `getCacheWritten()` and are not counted twice.

```java
public final class GeminiProtocol implements ChatProtocol {
    public String name() { return "gemini"; }

    public ChatModel model(ProviderSettings provider, String model, Thinking thinking) {
        if (thinking.getEffort() != Effort.MODEL_DEFAULT)
            throw new IllegalArgumentException("The protocol 'gemini' leaves thinking to " + model);

        return GoogleAiGeminiChatModel.builder().apiKey(provider.getKey()).modelName(model).maxRetries(0).build();
    }

    public List<String> balanceMarkers() { return List.of("quota exceeded"); }
}
```

A `JudgeProtocol` builds the `Judge` of one model of a provider instead, for an API whose models answer questions about a chat, such as TypeSafe's: [Judging while listening](../judging/index.md). A judge retries nothing and throws a `JudgeFailedException` when it cannot answer, never with the key in its message.

## Tests

`parley-testing` gives a `ScriptedProtocol` whose models answer from a script (`says`, `calls`, `fails`), report the `Usage` a test gives `says`, and keep the requests they got, and a `MemoryTranscript`.

```java
ScriptedProtocol scripted = new ScriptedProtocol();
scripted.model("claude", "opus").fails(402, "payment required");
scripted.model("willow", "glm").says("hi");
```
