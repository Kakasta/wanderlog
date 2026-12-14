package net.wanderlog.game;

import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.wanderlog.WanderlogMod;
import net.wanderlog.core.JournalEntry;
import net.wanderlog.core.JournalEntry.Category;
import net.wanderlog.core.JournalState;
import net.wanderlog.core.Messages;
import net.wanderlog.core.WanderlogConfig;

/** Hooks the game events that feed the journal. Everything here runs on the server. */
public final class WanderlogEvents {
	/** One light scan every 2 seconds, and only for players who carry a Wanderlog. */
	private static final int SCAN_INTERVAL_TICKS = 40;
	private static final long TICKS_PER_DAY = 24000L;
	private static final int MILESTONE_EVERY_DAYS = 100;
	private static final Set<String> BOSSES = Set.of("ender_dragon", "wither", "warden", "elder_guardian");
	private static int tickCounter;

	private WanderlogEvents() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(WanderlogEvents::onTick);
		ServerLivingEntityEvents.ALLOW_DEATH.register(WanderlogEvents::onAllowDeath);
		ServerLivingEntityEvents.AFTER_DEATH.register(WanderlogEvents::onAfterDeath);
	}

	/** First Wanderlog found in the player's inventory, or null. */
	public static ItemStack findBook(ServerPlayer player) {
		Inventory inventory = player.getInventory();
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (JournalBook.isWanderlog(stack)) {
				return stack;
			}
		}
		return null;
	}

	private static void onTick(MinecraftServer server) {
		if (++tickCounter % SCAN_INTERVAL_TICKS != 0) {
			return;
		}
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			ItemStack book = findBook(player);
			if (book != null) {
				scan(server, player, book);
			}
		}
	}

	private static void scan(MinecraftServer server, ServerPlayer player, ItemStack book) {
		WanderlogConfig config = WanderlogMod.config();
		JournalState state = JournalBook.read(book);
		ServerLevel level = player.level();
		BlockPos pos = player.blockPosition();
		int day = currentDay(level);
		boolean changed = false;

		if (config.enabled(Category.BIOME)) {
			Holder<Biome> biome = level.getBiome(pos.getX(), pos.getY(), pos.getZ());
			String id = biome.unwrapKey().map(key -> key.identifier().toString()).orElse(null);
			if (id != null && state.markSeen("biome:" + id)) {
				add(state, config, Category.BIOME, day, "entry.biome", day, prettify(id));
				changed = true;
			}
		}

		if (config.enabled(Category.STRUCTURE)) {
			for (Structure structure : level.structureManager().getAllStructuresAt(pos).keySet()) {
				StructureStart start = level.structureManager().getStructureAt(pos, structure);
				if (start == null || !level.structureManager().structureHasPieceAt(pos, start)) {
					continue;
				}
				String id = String.valueOf(level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getKey(structure));
				if (state.markSeen("structure:" + id)) {
					add(state, config, Category.STRUCTURE, day, "entry.structure", day, prettify(id));
					changed = true;
				}
			}
		}

		if (config.enabled(Category.ADVANCEMENT)) {
			boolean firstScan = state.markSeen("init:advancements");
			for (AdvancementHolder holder : server.getAdvancements().getAllAdvancements()) {
				DisplayInfo display = holder.value().display().orElse(null);
				if (display == null || display.type() == AdvancementType.TASK) {
					continue;
				}
				String key = "advancement:" + holder.id();
				if (state.hasSeen(key) || !player.getAdvancements().getOrStartProgress(holder).isDone()) {
					continue;
				}
				state.markSeen(key);
				changed = true;
				// Advancements earned before the book existed are remembered silently, not written.
				if (!firstScan) {
					add(state, config, Category.ADVANCEMENT, day, "entry.advancement", day, display.title().getString());
				}
			}
			changed |= firstScan;
		}

		if (config.enabled(Category.MILESTONE) && day > 0 && day % MILESTONE_EVERY_DAYS == 0
				&& state.markSeen("milestone:" + day)) {
			add(state, config, Category.MILESTONE, day, "entry.milestone", day);
			changed = true;
		}

		if (changed) {
			JournalBook.write(book, state, config, player.getName().getString());
		}
	}

	private static boolean onAllowDeath(LivingEntity entity, DamageSource source, float amount) {
		if (entity instanceof ServerPlayer player) {
			WanderlogConfig config = WanderlogMod.config();
			ItemStack book = findBook(player);
			if (book != null && config.enabled(Category.DEATH)) {
				JournalState state = JournalBook.read(book);
				BlockPos pos = player.blockPosition();
				ServerLevel level = player.level();
				int day = currentDay(level);
				String dimension = dimensionLabel(config, level.dimension().identifier().getPath());
				add(state, config, Category.DEATH, day, "entry.death", day, causeOf(config, source), dimension,
						pos.getX(), pos.getY(), pos.getZ());
				JournalBook.write(book, state, config, player.getName().getString());
			}
		}
		return true;
	}

	private static void onAfterDeath(LivingEntity entity, DamageSource source) {
		if (entity instanceof ServerPlayer) {
			return;
		}
		String typeId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
		boolean boss = BOSSES.contains(typeId);
		if (!boss || !(entity.getKillCredit() instanceof ServerPlayer player)) {
			return;
		}
		WanderlogConfig config = WanderlogMod.config();
		ItemStack book = findBook(player);
		if (book == null || !config.enabled(Category.BOSS)) {
			return;
		}
		JournalState state = JournalBook.read(book);
		int day = currentDay(player.level());
		add(state, config, Category.BOSS, day, "entry.boss", day, entity.getName().getString());
		JournalBook.write(book, state, config, player.getName().getString());
	}

	private static void add(JournalState state, WanderlogConfig config, Category category, int day, String key, Object... args) {
		state.add(new JournalEntry(category, day, Messages.format(config.language(), key, args)));
	}

	private static int currentDay(ServerLevel level) {
		return (int) (level.getOverworldClockTime() / TICKS_PER_DAY);
	}

	private static String causeOf(WanderlogConfig config, DamageSource source) {
		if (source.getEntity() != null) {
			return Messages.format(config.language(), "cause.killed_by", source.getEntity().getName().getString());
		}
		String key = "cause." + source.getMsgId().toLowerCase(Locale.ROOT).replace("_", "");
		return Messages.has(config.language(), key)
				? Messages.format(config.language(), key)
				: Messages.format(config.language(), "cause.unknown");
	}

	private static String dimensionLabel(WanderlogConfig config, String path) {
		String key = "dim." + path;
		return Messages.has(config.language(), key) ? Messages.format(config.language(), key) : path;
	}

	/** "minecraft:dark_forest" becomes "Dark Forest". */
	static String prettify(String id) {
		String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
		StringBuilder out = new StringBuilder();
		for (String word : path.replace('/', ' ').split("[_ ]")) {
			if (word.isEmpty()) {
				continue;
			}
			if (!out.isEmpty()) {
				out.append(' ');
			}
			out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
		}
		return out.toString();
	}
}
