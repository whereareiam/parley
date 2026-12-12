package me.whereareiam.parley.model.feature;

import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.model.chat.request.json.JsonArraySchema;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import dev.langchain4j.model.chat.request.json.JsonStringSchema;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import me.whereareiam.parley.exception.ToolArgumentException;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * A tool a model may call while answering: what the model is told about it, and what runs when it calls it. Written
 * with {@link #named(String)}; Parley reads the model's arguments and answers a mistake in them to the model.
 *
 * <pre>{@code
 * Tool remember = Tool.named("remember")
 *         .describedAs("Keeps a short note about the person you are answering.")
 *         .text("note", "A few words")
 *         .action(arguments -> {
 *             store.add(speaker, arguments.text("note"));
 *             return "Remembered.";
 *         });
 * }</pre>
 */
@Value
public class Tool {
	/**
	 * The tool's name, description and parameters, as the model sees them.
	 */
	@NotNull ToolSpecification specification;

	/**
	 * What runs when the model calls it.
	 */
	@NotNull Action action;

	/**
	 * Starts writing a tool.
	 *
	 * @param name the tool's name, as the model sees it, in lower case with underscores
	 * @return the builder
	 */
	public static @NotNull Builder named(@NotNull String name) {
		return new Builder(name);
	}

	/**
	 * What runs when a model calls a tool.
	 */
	@FunctionalInterface
	public interface Action {
		/**
		 * Runs the tool. A mistake the model can correct, such as a path that does not exist, is thrown as a
		 * {@link ToolArgumentException} and answered to the model; any other exception is a fault of the host or the
		 * feature.
		 *
		 * @param arguments the model's arguments
		 * @return the result the model reads
		 */
		@NotNull String run(@NotNull Arguments arguments);
	}

	/**
	 * The arguments a model called a tool with. Reading one that is missing or of another kind throws a
	 * {@link ToolArgumentException} naming it, which Parley answers to the model.
	 */
	public interface Arguments {
		/**
		 * A text the model must give.
		 *
		 * @param name the parameter's name
		 * @return the text
		 * @throws ToolArgumentException when it is missing or not a text
		 */
		@NotNull String text(@NotNull String name);

		/**
		 * A text the model may give.
		 *
		 * @param name the parameter's name
		 * @return the text, or empty when it is missing
		 * @throws ToolArgumentException when it is not a text
		 */
		@NotNull Optional<String> optionalText(@NotNull String name);

		/**
		 * A whole number the model must give.
		 *
		 * @param name the parameter's name
		 * @return the number
		 * @throws ToolArgumentException when it is missing or not a whole number
		 */
		int whole(@NotNull String name);

		/**
		 * A whole number the model may give.
		 *
		 * @param name the parameter's name
		 * @return the number, or empty when it is missing
		 * @throws ToolArgumentException when it is not a whole number
		 */
		@NotNull OptionalInt optionalWhole(@NotNull String name);

		/**
		 * A list of texts the model must give.
		 *
		 * @param name the parameter's name
		 * @return the texts
		 * @throws ToolArgumentException when it is missing or not a list of texts
		 */
		@NotNull List<String> texts(@NotNull String name);
	}

	/**
	 * Writes a tool: its description and parameters, then its action.
	 */
	@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
	public static final class Builder {
		private final @NotNull String name;
		private final @NotNull JsonObjectSchema.Builder parameters = JsonObjectSchema.builder();
		private final @NotNull List<String> required = new ArrayList<>();
		private @NotNull String description = "";

		/**
		 * Says what the tool does and when the model calls it.
		 *
		 * @param description the description
		 * @return this builder
		 */
		public @NotNull Builder describedAs(@NotNull String description) {
			this.description = description;
			return this;
		}

		/**
		 * Adds a text the model must give.
		 *
		 * @param name        the parameter's name
		 * @param description what it is
		 * @return this builder
		 */
		public @NotNull Builder text(@NotNull String name, @NotNull String description) {
			required.add(name);
			return optionalText(name, description);
		}

		/**
		 * Adds a text the model may give.
		 *
		 * @param name        the parameter's name
		 * @param description what it is, and what leaving it out means
		 * @return this builder
		 */
		public @NotNull Builder optionalText(@NotNull String name, @NotNull String description) {
			parameters.addStringProperty(name, description);
			return this;
		}

		/**
		 * Adds a whole number the model must give.
		 *
		 * @param name        the parameter's name
		 * @param description what it is
		 * @return this builder
		 */
		public @NotNull Builder whole(@NotNull String name, @NotNull String description) {
			required.add(name);
			return optionalWhole(name, description);
		}

		/**
		 * Adds a whole number the model may give.
		 *
		 * @param name        the parameter's name
		 * @param description what it is, and what leaving it out means
		 * @return this builder
		 */
		public @NotNull Builder optionalWhole(@NotNull String name, @NotNull String description) {
			parameters.addIntegerProperty(name, description);
			return this;
		}

		/**
		 * Adds a list of texts the model must give.
		 *
		 * @param name        the parameter's name
		 * @param description what it is
		 * @return this builder
		 */
		public @NotNull Builder texts(@NotNull String name, @NotNull String description) {
			required.add(name);
			parameters.addProperty(name, JsonArraySchema.builder().description(description).items(new JsonStringSchema()).build());
			return this;
		}

		/**
		 * Finishes the tool with what runs when the model calls it.
		 *
		 * @param action what runs
		 * @return the tool
		 */
		public @NotNull Tool action(@NotNull Action action) {
			ToolSpecification specification = ToolSpecification.builder()
					.name(name)
					.description(description)
					.parameters(parameters.required(required).build())
					.build();

			return new Tool(specification, action);
		}
	}
}
