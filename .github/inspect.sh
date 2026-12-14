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
