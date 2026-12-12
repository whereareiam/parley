---
title: Knowledge
description: Prepared folders an agent reads, filled from git repositories and folders.
---

An agent's knowledge is a **sandbox**: a folder prepared ahead, which the agent reads with three tools: `list_files`, `search_files` and `read_file`. Nothing outside the sandbox is reachable, and nothing is fetched while it answers. The host fills the sandbox from its **sources** once on the first start and again when it chooses, such as on a command or every day.

```java
FolderSandbox sandbox = new FolderSandbox(dataFolder.resolve("sandbox/helper"), List.of(
        new SandboxPart(new GitSource(GitSettings.builder()
                .name("yui")
                .url("https://github.com/whereareiam/Yui")
                .ref("dev")
                .build()), List.of("docs/**", "**/*.java", "README.md")),
        new SandboxPart(new FilesSource("notes", dataFolder.resolve("notes/helper")), List.of())
), Clock.systemUTC());
sandbox.fillOnce();

SandboxFeature knowledge = new SandboxFeature(sandbox, SandboxSettings.builder().promptFile("notes/AGENT.md").build());
Agent helper = parley.agent(agentSettings, transcript, List.of(knowledge));
```

## Sources

| Source | Artifact | Fills its folder with |
| --- | --- | --- |
| `GitSource` | `parley-knowledge-source-git` | a repository at a branch or tag, cloned without history; `.git` is removed. A `token` reads a private repository. |
| `FilesSource` | `parley-knowledge-source-files` | a folder of the host's, such as notes and instructions meant for the agent alone |

Each source fills a folder of its name. A `SandboxPart` keeps only the files its glob patterns include, relative to that folder; no patterns keep every file. Links are never kept.

## Filling

Each filling is a new folder beside the old one; agents keep reading the old one until the new one is complete, and when a source fails, the old one stays and `refresh` throws. The newest complete filling is found again after a restart, so `fillOnce` fills only a sandbox that was never filled.

## What the agent reads

| Setting | Default | Meaning |
| --- | --- | --- |
| `promptFile` | none | glob patterns of files put into the agent's instructions whole, such as its own instructions or a FAQ |
| `promptCharacters` | 60 000 | the most characters the prompt files add together |
| `searchResults` | 40 | the most lines one search returns |
| `readLines` | 400 | the most lines one read returns |
