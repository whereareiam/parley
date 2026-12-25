---
title: Standing
description: How an agent regards each member, and how it changes its tone.
---

Standing is how an agent regards a member. With `parley-standing-points`, each member has points between two bounds, kept in the host's `StandingStore`. The bands the points fall in each name a tone, and the agent is told the tone of the member it answers. Before each answer, [judges](../judging/index.md#judges) decide how the member's message came across, which moves the points; the model that answers only learns the tone that results.

```java
PointsSettings settings = new PointsSettings(-100, 100, 5, List.of(
        new Band("angry", -60, "Be curt and visibly annoyed, but never insulting."),
        new Band("cold", -20, "Be cool and short."),
        new Band("neutral", 19, "Be friendly."),
        new Band("warm", 59, "Be warm and a little playful."),
        new Band("fond", 100, "Be openly fond of them.")),
        new GrudgeSettings(5, "cold", Duration.ofDays(1)));

PointsStanding standing = new PointsStanding(settings, store, Clock.systemUTC());
ImpressionJudges judges = ImpressionJudges.of("Yui", question -> parley.listenJudge(
        ListenSettings.builder().judge("jev").question(question).build(), transcript));
Agent chatty = parley.agent(agentSettings, transcript, List.of(new StandingFeature(standing, judges)));
```

A band holds the points up to and including its `upTo`; the bands are read lowest first and must reach the highest points. The store keeps a `Regard` under the speaker's id: the points, since when the member has them, and when the agent last forgave them:

```java
public interface StandingStore {
    Optional<Regard> regard(String speakerId);   // empty for a member never seen
    void save(String speakerId, Regard regard);
}
```

## How a message is judged

The first argument of `ImpressionJudges.of` is what the chat calls the agent. The questions are asked one after the other, and the first yes decides, so a message counts only once:

1. **Is it hostile to the agent?** It lowers the points.
2. **Is it an apology?** Only asked while there is a grudge an apology can end, which it then ends.
3. **Is it kind to the agent?** It raises the points.

The judges only read who wrote each line, so every question says that the agent answers the last message, and that it is said to the agent unless it names or answers somebody else. That way a bare "sorry" counts, and one to another member does not. "Sorry" that only opens a question or a correction is neither an apology nor kind.

An ordinary message moves nothing. Otherwise the change is `maxDelta` times the judge's probability, at least 1: the surer the judge, the more the message counts. The settings of each listen judge say from which probability an answer is a yes, and how many earlier lines it reads. To ask other questions, build the `ImpressionJudges` from three listen judges of your own.

That is one to three small requests before an answer. Their tokens are part of `Reply.getUsage()`. Each judgement is logged with its probability. When a judge cannot answer, the points stay as they are and the agent answers all the same.

The model has no tool for its standing and is not told that messages are rated. A small model that rates a message while answering it writes about the rating, or loses its answer beside the tool call.

## Grudges

Points below zero are a grudge. `GrudgeSettings` says how it heals:

- `fade`: how many points it loses in a day, up to 0. Points above zero stay. With `0`, only the member's own words make up for it.
- `forgiven`: the band an accepted apology lifts a member to, from any lower one. It must lie below 0. While a member is in a lower band, each message that is not hostile is judged for an apology. The model is then told to forgive them, in the new band's tone; without one, it is told not to say that it forgives them. With `null`, an apology only counts as kind words.
- `forgiveEvery`: how long after an accepted apology none is accepted from the same member, so nobody insults the agent and takes it back each time. Meanwhile the model is told not to say that it forgives them.

`GrudgeSettings.lasting()` has neither.

`Standing` is the contract (`stanceOf`, `adjust`, `forgive`); `PointsStanding` is its standard implementation, so a host can show a member their stance or reset it.
