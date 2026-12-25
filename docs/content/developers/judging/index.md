---
title: Judging while listening
description: Decide cheaply whether a message is meant for an agent that only listens.
---

A host often lets an agent keep listening to a chat for a while after it was addressed, so people can go on talking to it without naming it again. Asking the agent itself about every message it hears costs a full answer's tokens each time: its instructions, its history and its chain. A **listen judge** decides first, much more cheaply, whether a message is meant for the agent, and the host asks the agent only when it is.

A message that addressed the agent directly, such as a mention, a reply or its trigger words, needs no judge; the host asks the agent at once.

## Judges

A **judge** answers a yes-or-no question about a scene of a chat with how likely the answer is yes (`Judge.estimate`). Judges are declared beside the chains, by name, in `ParleySettings`, and are of two kinds:

- **A judging model** of a provider whose protocol judges, written `provider/model` like a chain's models. `parley-typesafe` brings `TypeSafeProtocol`, named `typesafe`, whose System One model Jev (`jev-latest`) answers with a probability.
- **A chain** whose chat models are asked the question with a short prompt, weigh it in a sentence and end with yes or no, for a host without a judging provider. That takes about a hundred output tokens. Yes counts as certain, no as certain not.

```java
ParleySettings settings = new ParleySettings(
        List.of(
                ProviderSettings.builder().name("claude").protocol("anthropic").key(System.getenv("CLAUDE_KEY")).build(),
                ProviderSettings.builder().name("typesafe").protocol("typesafe").key(System.getenv("JEV_KEY")).build()),
        List.of(new ChainSettings("smart", List.of(ModelReference.parse("claude/claude-opus-5-5"))),
                new ChainSettings("cheap", List.of(ModelReference.parse("claude/claude-haiku-5-5")))),
        List.of(JudgeSettings.model("jev", ModelReference.parse("typesafe/jev-latest")),
                JudgeSettings.chain("quick", "cheap")),
        HealthSettings.defaults());

Parley parley = Parley.of(settings, List.of(new AnthropicProtocol(), new TypeSafeProtocol()), Clock.systemUTC());
```

`Parley.of` refuses a judge whose provider's protocol does not judge, and a chain that names a provider whose protocol has no chat models, such as TypeSafe's.

## A listen judge

`parley.listenJudge(settings, transcript)` builds the listen judge of one agent, with the agent's own `Transcript`. It reads the last `lines` messages of the message's scope and the message itself, each written `name: text`, and asks the judge the `question`. The message is meant for the agent when the probability reaches the `threshold`.

```java
ListenJudge judge = parley.listenJudge(ListenSettings.builder()
        .judge("jev")
        .question("Is the last message meant for Yui, the server's AI girl: addressed to her by name, a reply to her, "
                + "or someone continuing their conversation with her? Not when people only talk to each other or about her.")
        .build(), transcript);

Judgement judgement = judge.judge(exchange);
if (judgement.isMeant()) reply = agent.respond(exchange);
```

| Setting | Default | Meaning |
| --- | --- | --- |
| `ListenSettings.judge` | needed | the name of the judge |
| `ListenSettings.question` | needed | the yes-or-no question about the last message, naming the agent the way its chat does |
| `ListenSettings.threshold` | 0.5 | how likely, from 0 to 1, a message must be meant for the agent |
| `ListenSettings.lines` | 8 | how many messages before it the judge reads |

The question above, with Jev at the default threshold, judged all 18 scenes of a test on a Discord server's chat correctly: people greeting the agent by name, going on with what it said, and people only talking to each other or about it.

`Judgement.getUsage()` gives the tokens the judge took, [in the same four counts](../chains/index.md#settings) as an answer's, so a host can count them against a budget, and `getProbability()` what the judge held. `judge` blocks until the judge answered, so call it off the chat's event thread. When the judge cannot answer it throws a `ParleyException`: `JudgeFailedException` from a judging model, or a chain's own exceptions; a host that only listens usually stays silent then.

## TypeSafe

`TypeSafeProtocol` posts to `https://api.typesafe.ai/v1/systemone`, or to a provider's own `url` followed by `/systemone`, with the key as a bearer token. The provider's `timeout` bounds each request, and nothing is retried. A refused request fails with TypeSafe's own words: its `detail` for 400, and its validation errors for 422. TypeSafe counts the tokens it read and wrote; at the time of writing it asks $0.042 per million tokens read, during its early access, and nothing for those it writes.
