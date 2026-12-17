#!/usr/bin/env bash
# Round 4: how the game delivers mouse clicks to a Screen, and which vanilla widgets are available (26.4).
set -uo pipefail
exec > >(tee inspect.txt) 2>&1
JARS=$(find "$HOME/.gradle" -name '*.jar' -size +1k 2>/dev/null | grep -v -- '-sources' | sort -u)
CP=$(echo "$JARS" | tr '\n' ':')
MC_JAR=""
for j in $JARS; do
  if unzip -l "$j" 2>/dev/null | grep -q 'net/minecraft/client/Minecraft.class'; then MC_JAR="$j"; break; fi
done
echo "client jar: $MC_JAR"

echo "=== Screen: input related methods ==="
javap -cp "$CP" -public net.minecraft.client.gui.screens.Screen 2>&1 | grep -iE 'mouse|click|release|drag|scroll|keyPressed|children|addRenderable|addWidget|isMouseOver|shouldCloseOnEsc|onClose' | cut -c1-250

echo "=== MouseHandler: what onButton / onPress call ==="
javap -cp "$CP" -p -c net.minecraft.client.MouseHandler 2>&1 | grep -E '^  [a-z].*\(|invoke.*(Screen|MouseButtonEvent|mouseClicked|mouseReleased|MouseButtonInfo)' | cut -c1-250

echo "=== MouseHandler.onButton, how x and y are computed (lines up to MouseButtonEvent.<init>) ==="
javap -cp "$CP" -p -c net.minecraft.client.MouseHandler 2>&1 | awk '/public void onButton\(/{f=1} f&&/MouseButtonEvent."<init>"/{print; exit} f' | grep -E 'invoke|getfield|dload|dmul|ddiv|i2d' | cut -c1-200

echo "=== MouseButtonEvent / MouseButtonInfo ==="
javap -cp "$CP" -public net.minecraft.client.input.MouseButtonEvent 2>&1 | cut -c1-250
javap -cp "$CP" -public net.minecraft.client.input.MouseButtonInfo 2>&1 | cut -c1-250

echo "=== ContainerEventHandler mouse methods ==="
javap -cp "$CP" -public net.minecraft.client.gui.components.events.ContainerEventHandler 2>&1 | grep -iE 'mouse|click' | cut -c1-250

echo "=== Button, AbstractButton, AbstractWidget ==="
javap -cp "$CP" -public net.minecraft.client.gui.components.Button 2>&1 | cut -c1-250
javap -cp "$CP" -public net.minecraft.client.gui.components.Button\$Builder 2>&1 | cut -c1-250
javap -cp "$CP" -public net.minecraft.client.gui.components.AbstractWidget 2>&1 | grep -iE 'render|extract|setPosition|setX|setY|setWidth|visible|active|mouseClicked|onClick|isMouseOver|playDownSound' | cut -c1-250
javap -cp "$CP" -public net.minecraft.client.gui.components.AbstractButton 2>&1 | grep -iE 'render|extract|onPress|mouseClicked|keyPressed|Event' | cut -c1-250

echo "=== BookViewScreen mouse + page methods ==="
javap -cp "$CP" -p net.minecraft.client.gui.screens.inventory.BookViewScreen 2>&1 | cut -c1-250
exit 0
