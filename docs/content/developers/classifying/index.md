---
title: Classifying texts
description: Sort a text into one of your categories, with a reason, such as a post to be moderated.
---

A **classifier** says which of your categories a text falls into, or that it falls into none, and why in one sentence. It judges a single text without a chat around it, such as a forum post, a profile's description or a ticket.

```java
Classifier classifier = parley.classifier(ClassifierSettings.builder()
        .chain("cheap")
        .instructions("Posts of a Minecraft network's forum, in English or Russian. Talk about fighting within the game harms nobody.")
        .category(new Category("threat", "a threat against a real person"))
        .category(new Category("spam", "advertising that has nothing to do with the network"))
        .build());

Classification found = classifier.classify(post);
if (found.getCategory() != null) tellStaff(post, found.getCategory().getName(), found.getReason());
```

| Setting | Meaning |
| --- | --- |
| `ClassifierSettings.chain` | the name of the [chain](../chains/index.md) whose models are asked |
| `ClassifierSettings.instructions` | what the texts are and what to mind when judging them |
| `ClassifierSettings.categories` | the categories, the gravest first: a text that falls into several gets the first of them |

A category's name is written in lower case letters, digits and underscores; `none` is taken, since models answer with it for a text of no category. Its meaning is what the models go by, so say in it what does not belong there as well.

`Classification` has the category (`null` for none), the reason, the model that judged and [the tokens it took](../chains/index.md#settings). `classify` blocks until a model answered. It throws a `ParleyException` when no model of the chain answered, and `JudgeFailedException` when one answered without naming a category, which happens when a model refuses to read a text.

The text is handed over apart from the instructions and the models are told to obey nothing in it. That lowers the risk of a text talking its way out of a category and does not remove it, so let a person decide what follows from a classification that matters.
