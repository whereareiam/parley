---
title: Triggers
description: Decide when an agent answers, with Conditia conditions.
---

A host decides when an agent is asked. With `trigger-conditia`, that decision is a [Conditia](https://github.com/whereareiam/conditia) requirements list about the message the agent heard, so an installation writes it in its config and mixes Parley's conditions with the host's own, such as roles or channels.

```yaml
triggers:
  - any:
      - mention:
      - reply:
      - words: [yui, юи]
      - [pattern: "\\?$", quiet: 10m, chance: 0.3]
```

| Condition | Holds when the message | Example |
| --- | --- | --- |
| `words` | names one of the words as a word of its own, in any case | `words: [yui, юи]` |
| `pattern` | contains a match of the regular expression | `pattern: "(?i)\\bbot\\b"` |
| `mention` | mentions the agent | `mention:` |
| `reply` | replies to a message of the agent | `reply:` |
| `quiet` | comes after the chat was quiet at least that long, written `30s`, `10m`, `2h`, `1d` or combined | `quiet: 10m` |

Conditia's own `chance`, `time` and `date` work beside them, and so do `any:` and `not:`.

## In a host

The host describes what the agent heard as a `Heard` (the text, whether it mentions or replies to the agent, how long the chat was quiet before it) and checks a place that has the part `TriggerParts.HEARD`, beside parts of its own:

```java
TriggerTypes.all().forEach(conditions.scope("assistant")::register);

Place triggers = conditions.place("agents.chatty.triggers", requires, TriggerParts.HEARD, MyParts.AUTHOR);
boolean addressed = triggers.check(Situation.of(TriggerParts.HEARD, new Heard(text, mentioned, replied, quiet))
        .and(MyParts.AUTHOR, author)).passed();
```

The types are registered in the host's own scope, so their names carry its prefix there, such as `assistant:words`. `trigger-conditia` compiles against `conditia-api` without shipping it: the host brings the Conditia it uses.
