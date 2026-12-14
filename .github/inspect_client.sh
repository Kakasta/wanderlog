#!/usr/bin/env bash
# Round 2: the GUI extractor, render pipelines, input and screen-opening API of every Minecraft version.
set -uo pipefail
JARS=$(find "$HOME/.gradle" -name '*.jar' -size +1k 2>/dev/null | grep -v -- '-sources' | sort -u)
CP=$(echo "$JARS" | tr '\n' ':')
MC_JAR=""
for j in $JARS; do
  if unzip -l "$j" 2>/dev/null | grep -q 'net/minecraft/client/Minecraft.class'; then MC_JAR="$j"; break; fi
done
echo "client jar: $MC_JAR"

echo "=== where is RenderPipelines / RenderPipeline ? ==="
for j in $JARS; do
  unzip -l "$j" 2>/dev/null | awk '{print $4}' | grep -E '/(RenderPipelines|RenderPipeline)\.class$' | sed "s|^|$(basename "$j"): |"
done | sort -u

p() { echo "=== javap $1 ($3) ==="; javap -cp "$CP" "$2" "$1" 2>&1 | grep -E "$3" | cut -c1-250; }

echo "=== GuiGraphicsExtractor (selected public methods) ==="
javap -cp "$CP" -public net.minecraft.client.gui.GuiGraphicsExtractor 2>&1 | grep -E 'blit|text|fill|outline|mouse|Scissor|pose|sprite|centered|hover|Hovered|setTooltip' | cut -c1-250

p net.minecraft.client.gui.screens.Screen -protected 'init\(|Screen\(|font|minecraft|clearWidgets|addRenderableWidget|addRenderableOnly|addWidget'
p net.minecraft.client.gui.components.events.GuiEventListener -public 'mouse|key|isMouseOver'
p net.minecraft.client.gui.components.events.AbstractContainerEventHandler -public 'mouse|key'
p net.minecraft.client.gui.components.Renderable -public 'extract|render'
p net.minecraft.client.MouseHandler -public 'xpos|ypos|getScaled|x\(|y\('
p net.minecraft.client.Minecraft -public 'setScreen|execute|screen|mouseHandler|getSoundManager|isSameThread|runnable'
p net.minecraft.client.sounds.SoundManager -public 'play\('
p net.minecraft.client.resources.sounds.SimpleSoundInstance -public 'forUI'
p com.mojang.blaze3d.platform.Window -public 'getGuiScaled|getWidth|getHeight'
p net.minecraft.world.entity.LivingEntity -public 'getItemInHand|getMainHandItem|getOffhandItem'
p net.minecraft.client.multiplayer.ClientPacketListener -public 'OpenBook|handleOpenBook'
exit 0
