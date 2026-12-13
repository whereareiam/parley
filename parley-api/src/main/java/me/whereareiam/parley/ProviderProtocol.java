package me.whereareiam.parley;

import me.whereareiam.parley.judge.JudgeProtocol;
import org.jetbrains.annotations.NotNull;

/**
 * The protocol a provider's API speaks, named by provider settings. What the API offers decides what it is: a
 * {@link ChatProtocol} builds chat models for chains, a {@link JudgeProtocol} builds judges.
 */
public interface ProviderProtocol {
	/**
	 * The protocol's name, as provider settings name it.
	 *
	 * @return the name, such as {@code anthropic}
	 */
	@NotNull String name();
}
