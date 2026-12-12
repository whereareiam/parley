---
title: Profiles
description: Facts the host keeps about members, which an agent asks with member_info when it needs them.
---

With `profile-tool`, an agent has the tool `member_info`: it asks the host's facts about the member it answers (`speaker`) or a member their message mentions, such as the languages they speak, when they joined and their roles. It asks only when a question needs it, so the facts cost nothing on other messages.

```java
Agent helper = parley.agent(settings, transcript, List.of(new ProfileFeature(profiles)));
```

The host answers through its `ProfileSource`, and only about members of the message, so the agent cannot look up anyone it likes:

```java
public interface ProfileSource {
    Optional<Profile> profile(Exchange exchange, String who);   // who: "speaker" or a mentioned member's name
}

new Profile("Ann", Map.of("languages", "Russian (primary), English", "joined", "8 months ago"));
```
