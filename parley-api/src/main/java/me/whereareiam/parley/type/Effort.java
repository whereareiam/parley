package me.whereareiam.parley.type;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * How much work a model puts into an answer, its thinking before it included.
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum Effort {
	/**
	 * As much as the model does by itself; whether it thinks differs by model.
	 */
	MODEL_DEFAULT("default"),
	/**
	 * No thinking. Some models always think and refuse this.
	 */
	OFF("off"),
	/**
	 * The least, for quick answers.
	 */
	LOW("low"),
	/**
	 * A balance of care, speed and cost.
	 */
	MEDIUM("medium"),
	/**
	 * Thinks about most requests that gain from it.
	 */
	HIGH("high"),
	/**
	 * More than high, for long work.
	 */
	XHIGH("xhigh"),
	/**
	 * The most the model can do.
	 */
	MAX("max");

	/**
	 * The word settings and APIs write for it.
	 */
	private final @NotNull String word;
}
