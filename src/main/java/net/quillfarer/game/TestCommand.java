package net.quillfarer.game;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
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
import net.quillfarer.core.SampleJournal;

/**
 * {@code /quillfarer test} (short form {@code /qtest}): gives the player a new Quillfarer already filled with sample
 * entries of every category, to try the screen or take screenshots. The journal you already carry is never touched.
 */
public final class TestCommand {
	private TestCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context,
			Commands.CommandSelection selection) {
		dispatcher.register(Commands.literal("quillfarer")
				.then(Commands.literal("test")
						.executes(ctx -> give(ctx.getSource()))));
		dispatcher.register(Commands.literal("qtest")
				.executes(ctx -> give(ctx.getSource())));
	}

	private static int give(CommandSourceStack source) throws CommandSyntaxException {
		ServerPlayer player = source.getPlayerOrException();
		QuillfarerConfig config = QuillfarerMod.config();
		String author = player.getName().getString();
		JournalState state = new JournalState();
		for (JournalEntry entry : SampleJournal.entries(config.language())) {
			state.add(entry);
		}
		ItemStack book = JournalBook.create(config, author);
		JournalBook.write(book, state, config, author);
		if (!player.getInventory().add(book)) {
			source.sendFailure(Component.literal(Messages.format(config.language(), "command.test_full")));
			return 0;
		}
		int count = state.entries().size();
		source.sendSuccess(() -> Component.literal(Messages.format(config.language(), "command.test", count)), false);
		return count;
	}
}
