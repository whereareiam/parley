---
title: Tools
description: Write a tool in a few lines, and the general tools that ship with Parley.
---

A tool is something the model may call while it answers. A feature contributes tools with its instructions, and Parley runs the calls, reads the arguments and answers the model.

## Writing one

```java
Tool remember = Tool.named("remember")
        .describedAs("Keeps a short note about the person you are answering.")
        .text("note", "A few words")
        .action(arguments -> {
            store.add(speaker, arguments.text("note"));
            return "Remembered.";
        });
```

| Parameter | Declared with | Read with |
| --- | --- | --- |
| a text it must give | `text(name, description)` | `arguments.text(name)` |
| a text it may give | `optionalText(name, description)` | `arguments.optionalText(name)` |
| a whole number it must give | `whole(name, description)` | `arguments.whole(name)` |
| a whole number it may give | `optionalWhole(name, description)` | `arguments.optionalWhole(name)` |
| a list of texts | `texts(name, description)` | `arguments.texts(name)` |

Parley parses the model's arguments once. Reading one that is missing or of another kind throws a `ToolArgumentException` naming it, and so may the action, for a mistake the model can correct, such as a path that does not exist; Parley answers its message to the model, which may try again. Any other exception is a fault of the host or the feature and ends the answer.

After an answer, `Reply.getTools()` lists the tools the model called, with their arguments and results, so a host can act on one, such as by showing buttons the model asked for.

A test runs an action with `TestArguments` from `parley-testing`: `tool.getAction().run(new TestArguments(Map.of("note", "hi")))`.

## General tools

| Feature | Artifact | Tools |
| --- | --- | --- |
| `ClockFeature(clock, zone)` | `feature-clock` | `now`: the date and time, in the host's zone or one the model names; models cannot tell the time on their own |
| `ChanceFeature(random)` | `feature-chance` | `roll`: dice written `2d6`, `d20` or `3d6+2`, each die shown; `pick`: one of a list |

Tools that belong to a feature come with it: knowledge's `list_files`, `search_files` and `read_file`, standing's `note_impression`, memory's `remember`, profiles' `member_info`.
