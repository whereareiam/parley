package me.whereareiam.parley.model.chat;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * A message an agent is asked to answer.
 */
@Value
public class Exchange {
	/**
	 * The host's id of the message, which its scope's history comes before.
	 */
	@NotNull String id;

	/**
	 * Whose history it belongs to.
	 */
	@NotNull ChatScope scope;

	/**
	 * Who wrote it.
	 */
	@NotNull Speaker speaker;

	/**
	 * What they wrote.
	 */
	@NotNull String text;

	/**
	 * Text files they attached, read after the message.
	 */
	@NotNull List<Attachment> attachments;

	/**
	 * A message with attached text files.
	 *
	 * @param id          the host's id of the message
	 * @param scope       whose history it belongs to
	 * @param speaker     who wrote it
	 * @param text        what they wrote
	 * @param attachments text files they attached
	 */
	public Exchange(@NotNull String id, @NotNull ChatScope scope, @NotNull Speaker speaker, @NotNull String text,
			@NotNull List<Attachment> attachments) {
		this.id = id;
		this.scope = scope;
		this.speaker = speaker;
		this.text = text;
		this.attachments = List.copyOf(attachments);
	}

	/**
	 * A message without attachments.
	 *
	 * @param id      the host's id of the message
	 * @param scope   whose history it belongs to
	 * @param speaker who wrote it
	 * @param text    what they wrote
	 */
	public Exchange(@NotNull String id, @NotNull ChatScope scope, @NotNull Speaker speaker, @NotNull String text) {
		this(id, scope, speaker, text, List.of());
	}
}
