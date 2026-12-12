---
title: Extending
description: Features and protocols of your own.
---

## A feature

A feature is anything an agent has besides its chain. Before each answer, the agent asks every feature for a `Contribution`: paragraphs added to its instructions, and tools the model may call. A tool is a LangChain4j `ToolSpecification` and the action that runs when the model calls it, with the model's arguments as a JSON object.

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

A tool answers a mistake the model can correct, such as a path that does not exist, in words; an exception is a fault of the host or the feature and ends the answer. Two features must not contribute tools of the same name.

## A protocol

A protocol builds the LangChain4j `ChatModel` of one model of a provider and names the words its errors use for a balance that ran out. It turns its client's own retries off; the chain decides what follows a failure.

```java
public final class GeminiProtocol implements ProviderProtocol {
    public String name() { return "gemini"; }

    public ChatModel model(ProviderSettings provider, String model) {
        return GoogleAiGeminiChatModel.builder().apiKey(provider.getKey()).modelName(model).maxRetries(0).build();
    }

    public List<String> balanceMarkers() { return List.of("quota exceeded"); }
}
```

## Tests

`parley-testing` gives a `ScriptedProtocol` whose models answer from a script (`says`, `calls`, `fails`) and keep the requests they got, and a `MemoryTranscript`.

```java
ScriptedProtocol scripted = new ScriptedProtocol();
scripted.model("claude", "opus").fails(402, "payment required");
scripted.model("willow", "glm").says("hi");
```
