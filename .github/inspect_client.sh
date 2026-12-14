#!/usr/bin/env bash
# Round 3: the GUI pipeline constants of 26.4 (GuiPipeline) and the exact blit/text signatures of every version.
set -uo pipefail
JARS=$(find "$HOME/.gradle" -name '*.jar' -size +1k 2>/dev/null | grep -v -- '-sources' | sort -u)
CP=$(echo "$JARS" | tr '\n' ':')
MC_JAR=""
for j in $JARS; do
  if unzip -l "$j" 2>/dev/null | grep -q 'net/minecraft/client/Minecraft.class'; then MC_JAR="$j"; break; fi
done
echo "client jar: $MC_JAR"

echo "=== classes named *GuiPipeline* / *GuiPipelines* ==="
unzip -l "$MC_JAR" | awk '{print $4}' | grep -E 'GuiPipeline' | sed 's|\.class$||; s|/|.|g'

for c in net.minecraft.client.gui.GuiPipeline net.minecraft.client.gui.GuiPipelines; do
  echo "=== javap $c ==="
  javap -cp "$CP" -public "$c" 2>&1 | cut -c1-250
done

echo "=== RenderPipelines GUI fields (every location) ==="
for c in net.minecraft.client.renderer.pipeline.RenderPipelines net.minecraft.client.renderer.RenderPipelines; do
  echo "--- $c"
  javap -cp "$CP" -public "$c" 2>&1 | grep -E 'GUI|class not found' | cut -c1-250
done

echo "=== Font text(...) and fill(...) on the extractor ==="
javap -cp "$CP" -public net.minecraft.client.gui.GuiGraphicsExtractor 2>&1 | grep -E ' (text|fill)\(net.minecraft.client.gui.Font, java.lang.String|fill\(int' | cut -c1-250

echo "=== Minecraft.setScreen* and SoundEvents page turn ==="
javap -cp "$CP" -public net.minecraft.client.Minecraft 2>&1 | grep -E 'setScreen' | cut -c1-250
javap -cp "$CP" -public net.minecraft.sounds.SoundEvents 2>&1 | grep -E 'BOOK_PAGE_TURN' | cut -c1-250
exit 0
