package me.whereareiam.parley.feature.clock;

import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.AgentFeature;
import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.model.feature.Tool;
import org.jetbrains.annotations.NotNull;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * The clock as a feature of an agent: the tool {@code now} answers with the date and time, in the host's zone or one
 * the model names.
 */
@RequiredArgsConstructor
public final class ClockFeature implements AgentFeature {
	private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy, HH:mm zzz (VV)", Locale.ENGLISH);

	private final @NotNull Clock clock;
	private final @NotNull ZoneId zone;

	@Override
	public @NotNull Contribution contribute(@NotNull Exchange exchange) {
		Tool now = Tool.named("now")
				.describedAs("The date and time now. Call it whenever a question depends on today's date or the time.")
				.optionalText("zone", "A time zone such as Europe/Berlin; the server's own (" + zone.getId() + ") when left out")
				.action(arguments -> now(arguments.optionalText("zone").map(ClockFeature::zone).orElse(zone)));

		return new Contribution(List.of(), List.of(now));
	}

	private String now(ZoneId in) {
		return ZonedDateTime.now(clock.withZone(in)).format(FORMAT);
	}

	private static ZoneId zone(String written) {
		try {
			return ZoneId.of(written);
		} catch (DateTimeException exception) {
			throw new ToolArgumentException("'" + written + "' is no time zone; write one such as Europe/Berlin.");
		}
	}
}
