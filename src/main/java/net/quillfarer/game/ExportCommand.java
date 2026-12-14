package net.quillfarer.game;

import com.mojang.brigadier.CommandDispatcher;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.quillfarer.QuillfarerMod;
import net.quillfarer.core.JournalEntry;
import net.quillfarer.core.JournalState;
import net.quillfarer.core.Messages;
import net.quillfarer.core.QuillfarerConfig;

/** {@code /quillfarer export}: writes the full journal of the Quillfarer you carry to a text file. */
public final class ExportCommand {
	private ExportCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context,
			Commands.CommandSelection selection) {
		dispatcher.register(Commands.literal("quillfarer")
				.then(Commands.literal("export")
						.executes(ctx -> export(ctx.getSource()))));
	}

	private static int export(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer player = source.getPlayerOrException();
		QuillfarerConfig config = QuillfarerMod.config();
		ItemStack book = QuillfarerEvents.findBook(player);
		if (book == null) {
			source.sendFailure(Component.literal(Messages.format(config.language(), "command.no_journal")));
			return 0;
		}
		JournalState state = JournalBook.read(book);
		String text = state.entries().stream().map(JournalEntry::text).collect(Collectors.joining("\n"));
		String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
		Path file = source.getServer().getServerDirectory().resolve("quillfarer")
				.resolve(player.getName().getString() + "-" + stamp + ".txt");
		try {
			Files.createDirectories(file.getParent());
			Files.writeString(file, text + "\n", StandardCharsets.UTF_8);
		} catch (IOException e) {
			QuillfarerMod.LOGGER.warn("Could not export the journal to {}", file, e);
			source.sendFailure(Component.literal(e.getMessage()));
			return 0;
		}
		source.sendSuccess(() -> Component.literal(Messages.format(config.language(), "command.exported", file)), false);
		return 1;
	}
}
