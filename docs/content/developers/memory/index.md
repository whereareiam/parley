---
title: Memory
description: Short notes an agent keeps about each member and reads the next time they talk.
---

With `memory-notes`, an agent keeps short notes about members. When it learns something lasting about the member it answers (what they like, build or are learning), it calls `remember` with a few words; the next time that member talks, in any scope, its latest notes join its instructions. It is told never to note passwords, secrets or private details such as addresses or health.

```java
NotesFeature memory = new NotesFeature(store, Clock.systemUTC(), 10, 200);   // the latest 10 notes, 200 characters each
Agent chatty = parley.agent(settings, transcript, List.of(memory));
```

The host keeps the notes in its `NoteStore`, by the member's id:

```java
public interface NoteStore {
    List<Note> notes(String speakerId, int limit);   // the latest, oldest first
    void add(String speakerId, Note note);
}
```
