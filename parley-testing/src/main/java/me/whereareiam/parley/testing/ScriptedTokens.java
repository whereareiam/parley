package me.whereareiam.parley.testing;

import dev.langchain4j.model.output.TokenUsage;
import lombok.Getter;
import me.whereareiam.parley.model.answer.Usage;
import org.jetbrains.annotations.NotNull;

/**
 * The tokens a scripted answer reports, a cache's among them, which LangChain4j's own counts have no place for.
 */
@Getter
final class ScriptedTokens extends TokenUsage {
	private final @NotNull Usage usage;

	ScriptedTokens(@NotNull Usage usage) {
		super(usage.getInput(), usage.getOutput());
		this.usage = usage;
	}
}
