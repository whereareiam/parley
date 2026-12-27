# Parley

**Parley** puts AI agents into chats for JVM hosts such as Discord bots and Minecraft plugins. An agent answers with the history of its scope (a channel, one member, or a thread), what its features add, and a **chain** of models at one or more providers: when a provider is down, rate limited, out of balance or refuses the key, it is skipped and the next model answers.

```java
Parley parley = Parley.of(settings, List.of(new AnthropicProtocol(), new OpenAiProtocol()), Clock.systemUTC());

Agent helper = parley.agent(
        AgentSettings.builder().name("Yui").chain("smart").instructions("You are Yui, the server's helper.").build(),
        transcript,
        List.of(new StandingFeature(standing), new SandboxFeature(sandbox, SandboxSettings.builder().build())));

Reply reply = helper.respond(new Exchange(messageId, ChatScope.thread(threadId), new Speaker(memberId, memberName), text));
```

- **Chains**: providers of the Claude API's or OpenAI's protocol (and every reseller that speaks it), models written `provider/model`, a chain per agent, and failures skipped by kind.
- **Judging while listening**: a cheap judge, such as TypeSafe's Jev or a chat model asked for yes or no, decides whether a message is meant for an agent that only listens, before the agent answers it.
- **Classifying**: a cheap chain says which of the host's categories a text falls into, and why, such as a post that is to be moderated.
- **Scopes**: a channel shared by everyone in it, one member's own talk, or a thread.
- **Standing**: points per member, nudged by how they talk, which pick the agent's tone.
- **Triggers**: when an agent answers, written as Conditia conditions (`words`, `pattern`, `mention`, `reply`, `quiet`) beside the host's own.
- **Memory and profiles**: notes an agent keeps about each member, and the host's facts it asks with `member_info`.
- **Tools**: written in a few lines with `Tool.named(…)`, arguments parsed for you; `now`, `roll` and `pick` ship with it.
- **Knowledge**: prepared sandboxes filled from git repositories and folders, read with search and read tools; nothing is fetched while the agent answers.

Parley builds on [LangChain4j](https://docs.langchain4j.dev) and needs Java 21 and no Spring.

## Documentation

- [Getting started](docs/content/developers/index.md)
- [Chains](docs/content/developers/chains/index.md)
- [Judging while listening](docs/content/developers/judging/index.md)
- [Classifying](docs/content/developers/classifying/index.md)
- [Standing](docs/content/developers/standing/index.md)
- [Knowledge](docs/content/developers/knowledge/index.md)
- [Triggers](docs/content/developers/triggers/index.md)
- [Memory](docs/content/developers/memory/index.md)
- [Profiles](docs/content/developers/profiles/index.md)
- [Tools](docs/content/developers/tools/index.md)
- [Extending](docs/content/developers/extending/index.md)
- [Contributing](docs/content/contributing/index.md)

## Licence

MIT, see [LICENSE](LICENSE).
