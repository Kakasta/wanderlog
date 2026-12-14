#!/usr/bin/env bash
# Prints the real class and method names of the game and Fabric API, so no code is written from memory.
set -uo pipefail
OUT=inspect.txt
: > "$OUT"

JARS=$(find "$HOME/.gradle" -name '*.jar' -size +1k 2>/dev/null | grep -v -- '-sources' | sort -u)
echo "jar count: $(echo "$JARS" | wc -l)" | tee -a "$OUT"

MC_JAR=""
for j in $JARS; do
  if unzip -l "$j" 2>/dev/null | grep -q 'net/minecraft/server/level/ServerPlayer.class'; then MC_JAR="$j"; break; fi
done
echo "minecraft jar: $MC_JAR" | tee -a "$OUT"
CP=$(echo "$JARS" | tr '\n' ':')

echo "=== class names of interest (game + Fabric API) ===" | tee -a "$OUT"
for j in $JARS; do
  unzip -l "$j" 2>/dev/null | awk '{print $4}' \
    | grep -E 'PlayerAdvancements|WrittenBookContent|Filterable|/DamageSource\.class|StructureManager|StructureStart|/CustomData\.class|/DataComponents\.class|/Commands\.class|ServerLivingEntityEvents|CommandRegistrationCallback|ServerTickEvents|AdvancementEvents|ServerPlayerEvents|PermissionProviderCheck|CommandPermissionLevels|/ServerPlayer\.class|/ItemStack\.class|ShapelessRecipe' \
    | sed "s|^|$(basename "$j"): |"
done | tee -a "$OUT"

show() {
  echo "=== javap -public $1 ===" | tee -a "$OUT"
  javap -cp "$CP" -public "$1" 2>&1 | tee -a "$OUT"
}

# Fabric API classes: found by name in the fabric-* module jars, then javap'd
echo "=== Fabric API classes ===" | tee -a "$OUT"
for j in $JARS; do
  case "$(basename "$j")" in fabric-*) ;; *) continue ;; esac
  unzip -l "$j" 2>/dev/null | awk '{print $4}' \
    | grep -E '/(ServerLivingEntityEvents|CommandRegistrationCallback|ServerTickEvents|ServerPlayerEvents|ServerLifecycleEvents)\.class$' \
    | sed 's|\.class$||; s|/|.|g'
done | sort -u > fabric_classes.txt
cat fabric_classes.txt | tee -a "$OUT"
while read -r c; do show "$c"; done < fabric_classes.txt

# Filtered views of big game classes
filtered() { # $1 class, $2 egrep
  echo "=== javap -public $1 (filtered) ===" | tee -a "$OUT"
  javap -cp "$CP" -public "$1" 2>&1 | grep -E "$2" | tee -a "$OUT"
}
filtered net.minecraft.world.entity.LivingEntity ' die\(|getKillCredit|isDeadOrDying'
filtered net.minecraft.server.level.ServerLevel 'getBiome|structureManager|getDayTime|getGameTime|dimension\(\)|getServer'
filtered net.minecraft.world.level.Level 'getBiome|dimension\(\)|getGameTime|getDayTime'
filtered net.minecraft.world.level.StructureManager 'public'
filtered net.minecraft.world.item.ItemStack 'getOrDefault|set\(|get\(|has\(|is\(|getHoverName|ItemStack\(net'
filtered net.minecraft.world.item.Items 'WRITTEN_BOOK|WRITABLE_BOOK|BOOK|FEATHER|COMPASS'
filtered net.minecraft.core.component.DataComponents 'WRITTEN_BOOK_CONTENT|CUSTOM_DATA|CUSTOM_NAME|ITEM_NAME|ENCHANTMENT_GLINT_OVERRIDE|LORE'
filtered net.minecraft.network.chat.Component 'static .*(literal|translatable|empty)'
filtered net.minecraft.world.entity.player.Inventory 'getContainerSize|getItem\(|getNonEquipmentItems|add\('
filtered net.minecraft.commands.Commands 'literal|hasPermission|argument|register'
filtered net.minecraft.commands.CommandPermissionLevels 'public'
filtered net.minecraft.server.permissions.PermissionProviderCheck 'public'
filtered net.minecraft.world.level.biome.Biome 'public'
filtered net.minecraft.core.Holder 'unwrapKey|value\(\)|is\('
filtered net.minecraft.server.MinecraftServer 'getWorldPath|getServerDirectory|overworld|getPlayerList'
filtered net.minecraft.world.level.storage.LevelResource 'public'


echo "##### ROUND 2 #####" | tee -a "$OUT"
for c in \
  'net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents$AfterDeath' \
  'net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents$EndTick' \
  'net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback' \
  net.minecraft.advancements.AdvancementHolder \
  net.minecraft.advancements.Advancement \
  net.minecraft.advancements.DisplayInfo \
  net.minecraft.advancements.AdvancementProgress \
  net.minecraft.world.level.biome.BiomeManager \
  net.minecraft.world.level.LevelReader \
  net.minecraft.world.level.storage.LevelData \
  net.minecraft.world.level.storage.ServerLevelData \
  net.minecraft.world.level.storage.WorldData \
  net.minecraft.world.level.levelgen.structure.StructureStart \
  net.minecraft.world.level.levelgen.structure.Structure \
  net.minecraft.world.level.Level ; do
  show "$c" | cut -c1-300
done
filtered net.minecraft.server.level.ServerPlayer 'ServerPlayer\.|serverLevel|level\(\)|getAdvancements|sendSystemMessage|displayClientMessage|getInventory|getGameProfile|getName|getScoreboardName|getPlainTextName'
filtered net.minecraft.world.entity.Entity 'blockPosition|getType\(\)|getName\(\)|getDisplayName|level\(\)|getX\(\)|getBlockX'
filtered net.minecraft.world.entity.EntityType 'ENDER_DRAGON|WITHER;|WARDEN|ELDER_GUARDIAN|getDescription|getDescriptionId'
filtered net.minecraft.core.registries.BuiltInRegistries 'ENTITY_TYPE|ITEM;|BIOME|STRUCTURE'
filtered net.minecraft.core.registries.Registries 'STRUCTURE;|BIOME;'
filtered net.minecraft.resources.Identifier 'toString|getPath|getNamespace|withDefaultNamespace|parse|fromNamespaceAndPath'
filtered net.minecraft.resources.ResourceKey 'identifier|location|registry'
filtered net.minecraft.network.chat.Component 'getString|toFlatList'
filtered net.minecraft.world.item.ItemStack 'getComponents|getOrDefault|get\\(|has\\(|isEmpty|copy\\('
filtered net.minecraft.core.component.DataComponentGetter 'get|getOrDefault'
filtered net.minecraft.server.network.ServerGamePacketListenerImpl 'ServerGamePacketListenerImpl\\('
filtered net.minecraft.world.level.GameRules 'public'
for c in \
  net.minecraft.server.PlayerAdvancements \
  net.minecraft.world.item.component.WrittenBookContent \
  net.minecraft.server.network.Filterable \
  net.minecraft.world.damagesource.DamageSource \
  net.minecraft.world.item.component.CustomData; do
  :
done

echo "=== ServerPlayer: methods that matter ===" | tee -a "$OUT"
javap -cp "$CP" -public net.minecraft.server.level.ServerPlayer 2>&1 \
  | grep -E 'die|getAdvancements|getStats|displayClientMessage|sendSystemMessage|getInventory|getName\(|level\(\)|blockPosition|serverLevel' | tee -a "$OUT"

echo "##### ROUND 3 #####" | tee -a "$OUT"
filtered net.minecraft.nbt.CompoundTag 'putString|getString|putBoolean|getStringOr|contains'
filtered net.minecraft.server.MinecraftServer 'getAdvancements|getWorldData'
filtered net.minecraft.server.ServerAdvancementManager 'public'
filtered net.minecraft.commands.CommandSourceStack 'getPlayerOrException|sendSuccess|sendFailure|getServer|getPlayer'
filtered net.minecraft.core.Registry 'getKey|get\\('
filtered net.minecraft.core.RegistryAccess 'lookupOrThrow|lookup\\('
filtered net.minecraft.advancements.AdvancementType 'TASK|GOAL|CHALLENGE'
show 'net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents$AllowDeath'
exit 0
