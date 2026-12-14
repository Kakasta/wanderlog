#!/usr/bin/env bash
# Prints the real client-side class and method names (game + Fabric API) so no UI code is written from memory.
set -uo pipefail

JARS=$(find "$HOME/.gradle" -name '*.jar' -size +1k 2>/dev/null | grep -v -- '-sources' | sort -u)
CP=$(echo "$JARS" | tr '\n' ':')
MC_JAR=""
for j in $JARS; do
  if unzip -l "$j" 2>/dev/null | grep -q 'net/minecraft/client/Minecraft.class'; then MC_JAR="$j"; break; fi
done
echo "client jar: $MC_JAR"

echo "=== classes: gui graphics / render state / input ==="
unzip -l "$MC_JAR" | awk '{print $4}' \
  | grep -E 'net/minecraft/client/(gui/GuiGraphics|gui/render/state|input/|gui/screens/Screen\.class|gui/screens/inventory/BookViewScreen|gui/components/(Button|AbstractWidget|Renderable|events/GuiEventListener)\.class|renderer/RenderPipelines|resources/sounds/SimpleSoundInstance)' \
  | grep -v '\$' | sed 's|\.class$||; s|/|.|g' | head -60

j() { echo "=== javap $1 ($2) ==="; javap -cp "$CP" -public "$1" 2>&1 | grep -E "$2" | cut -c1-260; }

j net.minecraft.client.gui.screens.Screen 'render|extract|mouse|key|char|init\(|onClose|isPauseScreen|addRenderableWidget|extends|Screen\(|public .* (font|minecraft|width|height)|renderBackground|shouldCloseOnEsc|keyPressed'
j net.minecraft.client.gui.GuiGraphics 'class|blit|drawString|drawCenteredString|drawWordWrap|fill\(|enableScissor|disableScissor|pose|setTooltip|renderTooltip|text\(|submit|textWithBackdrop|centeredText'
j net.minecraft.client.gui.Font 'split|width\(|lineHeight|wordWrapHeight|public final int'
j net.minecraft.client.gui.components.Button 'builder|bounds|build|onPress'
j net.minecraft.client.Minecraft 'setScreen|getInstance|execute\(|public .*player|getSoundManager|font;|getWindow|screen'
j net.minecraft.client.player.LocalPlayer 'getItemInHand|getMainHandItem|getOffhandItem'
j net.minecraft.client.renderer.RenderPipelines 'GUI_TEXTURED|GUI;'
j net.minecraft.client.resources.sounds.SimpleSoundInstance 'forUI'
j net.minecraft.sounds.SoundEvents 'BOOK_PAGE_TURN|UI_BUTTON_CLICK'
j net.minecraft.client.gui.screens.inventory.BookViewScreen 'class|BookViewScreen\(|BookAccess'
j net.minecraft.resources.Identifier 'fromNamespaceAndPath|withDefaultNamespace|parse'
j net.minecraft.network.chat.Component 'translatable|literal|getString'
j net.minecraft.network.chat.FormattedText 'getString'
j net.minecraft.util.FormattedCharSequence 'class'

# every class with a nested type that looks like an input event
for c in net.minecraft.client.input.MouseButtonEvent net.minecraft.client.input.KeyEvent net.minecraft.client.input.MouseButtonInfo; do
  j "$c" 'public'
done

echo "=== Fabric API: screen events + client init ==="
FJ=$(for x in $JARS; do case "$(basename "$x")" in fabric-*) echo "$x";; esac; done)
for x in $FJ; do
  unzip -l "$x" 2>/dev/null | awk '{print $4}' \
    | grep -E '/(ScreenEvents|ScreenEvents\$AfterInit|ClientModInitializer|ClientTickEvents)(\$[A-Za-z]+)?\.class$' \
    | sed 's|\.class$||; s|/|.|g'
done | sort -u | while read -r c; do
  echo "=== javap $c ==="; javap -cp "$CP" -public "$c" 2>&1 | cut -c1-260
done
exit 0
