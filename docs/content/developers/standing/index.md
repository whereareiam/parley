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
        new Band("fond", 100, "Be openly fond of them.")));

PointsStanding standing = new PointsStanding(settings, store);
Agent chatty = parley.agent(agentSettings, transcript, List.of(new StandingFeature(standing)));
```

A band holds the points up to and including its `upTo`; the bands are read lowest first and must reach the highest points. The store keeps the points under the speaker's id:

```java
public interface StandingStore {
    int points(String speakerId);   // 0 for a member never seen
    void save(String speakerId, int points);
}
```

`Standing` is the contract (`stanceOf`, `adjust`); `PointsStanding` is its standard implementation, so a host can show a member their stance or reset it.
