#!/usr/bin/env bash
# Prints the real class and method names of the game and Fabric API, so no code is written from memory.
set -uo pipefail
OUT=inspect.txt
: > "$OUT"

JARS=$(find "$HOME/.gradle" -name '*.jar' -size +100k 2>/dev/null | grep -v -- '-sources' | sort -u)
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

for c in \
  net.minecraft.server.PlayerAdvancements \
  net.minecraft.world.item.component.WrittenBookContent \
  net.minecraft.server.network.Filterable \
  net.minecraft.world.damagesource.DamageSource \
  net.minecraft.world.item.component.CustomData \
  net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents \
  net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback \
  net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents; do
  show "$c"
done

echo "=== ServerPlayer: methods that matter ===" | tee -a "$OUT"
javap -cp "$CP" -public net.minecraft.server.level.ServerPlayer 2>&1 \
  | grep -E 'die|getAdvancements|getStats|displayClientMessage|sendSystemMessage|getInventory|getName\(|level\(\)|blockPosition|serverLevel' | tee -a "$OUT"
