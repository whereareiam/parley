---
title: Standing
description: How an agent regards each member, and how it changes its tone.
---

Standing is how an agent regards a member. With `parley-standing-points`, each member has points between two bounds, kept in the host's `StandingStore`. The bands the points fall in each name a tone, and the agent is told the tone of the member it answers. While answering, the model calls the tool `note_impression` once with a change of at most `maxDelta` either way: positive for kind or helpful words, negative for rude or hostile ones, 0 for ordinary talk. No extra request is made for it.

```java
PointsSettings settings = new PointsSettings(-100, 100, 5, List.of(
        new Band("angry", -60, "Be curt and visibly annoyed, but never insulting."),
        new Band("cold", -20, "Be cool and short."),
        new Band("neutral", 19, "Be friendly."),
        new Band("warm", 59, "Be warm and a little playful."),
        new Band("fond", 100, "Be openly fond of them.")),
        new GrudgeSettings(5, "cold", Duration.ofDays(1)));

PointsStanding standing = new PointsStanding(settings, store, Clock.systemUTC());
Agent chatty = parley.agent(agentSettings, transcript, List.of(new StandingFeature(standing)));
```

A band holds the points up to and including its `upTo`; the bands are read lowest first and must reach the highest points. The store keeps a `Regard` under the speaker's id: the points, since when the member has them, and when the agent last forgave them:

```java
public interface StandingStore {
    Optional<Regard> regard(String speakerId);   // empty for a member never seen
    void save(String speakerId, Regard regard);
}
```

## Grudges

Points below zero are a grudge. `GrudgeSettings` says how it heals:

- `fade`: how many points it loses in a day, up to 0. Points above zero stay. With `0`, only the member's own words make up for it.
- `forgiven`: the band an accepted apology lifts a member to, from any lower one. It must lie below 0. While a member is in a lower band, the model has a second tool, `accept_apology`, for a sincere apology, and is told the new band's tone at once, so its answer already fits it. With `null`, an apology only counts as kind words.
- `forgiveEvery`: how long after an accepted apology none is accepted from the same member, so nobody insults the agent and takes it back each time. Meanwhile the model is told not to say that it forgives them.

`GrudgeSettings.lasting()` has neither.

`Standing` is the contract (`stanceOf`, `adjust`, `forgive`); `PointsStanding` is its standard implementation, so a host can show a member their stance or reset it.
