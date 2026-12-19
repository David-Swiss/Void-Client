package dev.zunox.clientcore;

import net.minecraft.client.input.KeyEvent;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class ControlScreen extends Screen {
    private enum Page { HUD, VISUAL, KEYBINDS, LAYOUT, SETTINGS }
    private Page page = Page.HUD;
    private String waitingForKey;
    private int left, top, panelW, panelH;

    public ControlScreen() { super(Component.literal("Core Client")); }

    @Override
    protected void init() {
        panelW = Math.min(760, width - 32);
        panelH = Math.min(460, height - 32);
        left = (width - panelW) / 2;
        top = (height - panelH) / 2;
        int sideW = 166;
        addRenderableWidget(nav("HUD", Page.HUD, left + 16, top + 92, sideW - 32));
        addRenderableWidget(nav("VISUAL", Page.VISUAL, left + 16, top + 138, sideW - 32));
        addRenderableWidget(nav("KEYBINDS", Page.KEYBINDS, left + 16, top + 184, sideW - 32));
        addRenderableWidget(nav("HUD LAYOUT", Page.LAYOUT, left + 16, top + 276, sideW - 32));
        addRenderableWidget(nav("SETTINGS", Page.SETTINGS, left + 16, top + 322, sideW - 32));
        addRenderableWidget(Button.builder(Component.literal("CLOSE  ×"), b -> onClose())
            .bounds(left + 18, top + panelH - 48, sideW - 36, 28).build());

        int contentX = left + sideW + 24;
        int contentW = panelW - sideW - 48;
        int cardW = (contentW - 14) / 2;
        if (page == Page.HUD) {
            addToggle("FPS Counter", "Live frames per second", () -> ClientCore.CONFIG.showFps, v -> ClientCore.CONFIG.showFps = v, contentX, top + 105, cardW);
            addToggle("CPS Counter", "Mouse clicks per second", () -> ClientCore.CONFIG.showCps, v -> ClientCore.CONFIG.showCps = v, contentX + cardW + 14, top + 105, cardW);
            addToggle("Keystrokes", "Keyboard input display", () -> ClientCore.CONFIG.showKeystrokes, v -> ClientCore.CONFIG.showKeystrokes = v, contentX, top + 175, cardW);
            addToggle("Coordinates", "Position and direction", () -> ClientCore.CONFIG.showCoords, v -> ClientCore.CONFIG.showCoords = v, contentX + cardW + 14, top + 175, cardW);
            addToggle("Armor HUD", "Equipment status overlay", () -> ClientCore.CONFIG.showArmor, v -> ClientCore.CONFIG.showArmor = v, contentX, top + 245, cardW);
            addToggle("HUD Master", "Show or hide the HUD", () -> ClientCore.CONFIG.hudEnabled, v -> ClientCore.CONFIG.hudEnabled = v, contentX + cardW + 14, top + 245, cardW);
            addToggle("Biome", "Current biome name", () -> ClientCore.CONFIG.showBiome, v -> ClientCore.CONFIG.showBiome = v, contentX, top + 315, cardW);
            addToggle("Direction", "Facing direction", () -> ClientCore.CONFIG.showDirection, v -> ClientCore.CONFIG.showDirection = v, contentX + cardW + 14, top + 315, cardW);
            addToggle("World Clock", "Show in-game time", () -> ClientCore.CONFIG.showClock, v -> ClientCore.CONFIG.showClock = v, contentX, top + 370, cardW);
        } else if (page == Page.VISUAL) {
            addToggle("Custom Crosshair", "Personalize your crosshair", () -> ClientCore.CONFIG.customCrosshair, v -> ClientCore.CONFIG.customCrosshair = v, contentX, top + 112, cardW);
            addToggle("Zoom", "Hold your zoom key to zoom", () -> ClientCore.CONFIG.zoomEnabled, v -> ClientCore.CONFIG.zoomEnabled = v, contentX + cardW + 14, top + 112, cardW);
            addToggle("Fullbright", "Increase world brightness", () -> ClientCore.CONFIG.fullbright, v -> ClientCore.CONFIG.fullbright = v, contentX, top + 190, cardW);
        } else if (page == Page.KEYBINDS) {
            addKeybind("Open Menu", "menu", ClientCore.menu, contentX, top + 100, contentW);
            addKeybind("Open Waypoints", "waypoint", ClientCore.waypoint, contentX, top + 146, contentW);
            addKeybind("Toggle HUD", "hud", ClientCore.hud, contentX, top + 192, contentW);
            addKeybind("Hold Zoom", "zoom", ClientCore.zoom, contentX, top + 238, contentW);
            addKeybind("Toggle Fullbright", "fullbright", ClientCore.fullbright, contentX, top + 284, contentW);
            addKeybind("Toggle Crosshair", "crosshair", ClientCore.crosshair, contentX, top + 330, contentW);
            addKeybind("Open Inventory", "inventory", ClientCore.inventory, contentX, top + 376, contentW);
        } else if (page == Page.LAYOUT) {
            addPosition("FPS", "fpsPos", contentX, top + 104, contentW);
            addPosition("Coordinates", "coordsPos", contentX, top + 140, contentW);
            addPosition("Biome", "biomePos", contentX, top + 176, contentW);
            addPosition("Armor", "armorPos", contentX, top + 212, contentW);
            addPosition("CPS", "cpsPos", contentX, top + 248, contentW);
            addPosition("Keystrokes", "keysPos", contentX, top + 284, contentW);
            addPosition("Direction", "directionPos", contentX, top + 320, contentW);
            addPosition("World Clock", "clockPos", contentX, top + 356, contentW);
        } else if (page == Page.SETTINGS) {
            addRenderableWidget(Button.builder(Component.literal("RESET HUD MODULES"), b -> {
                ClientCore.CONFIG.hudEnabled = true;
                ClientCore.CONFIG.showFps = true;
                ClientCore.CONFIG.showCoords = true;
                ClientCore.CONFIG.showArmor = true;
                ClientCore.CONFIG.showBiome = true;
                ClientCore.CONFIG.showDirection = true;
                ClientCore.CONFIG.showClock = false;
                ClientCore.CONFIG.showCps = false;
                ClientCore.CONFIG.showKeystrokes = false;
                ClientCore.CONFIG.save();
                rebuild();
            }).bounds(contentX, top + 112, contentW, 30).build());
            addRenderableWidget(Button.builder(Component.literal("RESET VISUAL MODULES"), b -> {
                ClientCore.CONFIG.customCrosshair = false;
                ClientCore.CONFIG.zoomEnabled = false;
                ClientCore.CONFIG.fullbright = false;
                ClientCore.CONFIG.save();
                rebuild();
            }).bounds(contentX, top + 154, contentW, 30).build());
            addRenderableWidget(Button.builder(Component.literal("RESET ALL KEYBINDS"), b -> {
                ClientCore.setBinding("menu", InputConstants.KEY_RSHIFT);
                ClientCore.setBinding("waypoint", InputConstants.KEY_F9);
                ClientCore.setBinding("hud", InputConstants.KEY_F8);
                ClientCore.setBinding("zoom", InputConstants.KEY_C);
                ClientCore.setBinding("fullbright", InputConstants.KEY_B);
                ClientCore.setBinding("crosshair", InputConstants.KEY_H);
                ClientCore.setBinding("inventory", InputConstants.KEY_I);
                rebuild();
            }).bounds(contentX, top + 196, contentW, 30).build());
        }
    }

    private Button nav(String title, Page target, int x, int y, int w) {
        return Button.builder(Component.literal((page == target ? "◆  " : "    ") + title), b -> {
            page = target;
            rebuild();
        }).bounds(x, y, w, 32).build();
    }

    private void addKeybind(String title, String id, net.minecraft.client.KeyMapping mapping, int x, int y, int w) {
        String label = waitingForKey != null && waitingForKey.equals(id)
            ? "PRESS A KEY  ·  ESC TO CANCEL"
            : mapping.getTranslatedKeyMessage().getString() + "   ✎";
        addRenderableWidget(Button.builder(Component.literal(title + "     " + label), b -> {
            waitingForKey = id;
            rebuild();
        }).bounds(x, y, w, 38).build());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (waitingForKey != null) {
            InputConstants.Key pressed = InputConstants.getKey(event);
            if (pressed.getValue() == InputConstants.KEY_ESCAPE) {
                waitingForKey = null;
                rebuild();
                return true;
            }
            ClientCore.setBinding(waitingForKey, pressed.getValue());
            waitingForKey = null;
            rebuild();
            return true;
        }
        return super.keyPressed(event);
    }

    private void addPosition(String title, String field, int x, int y, int w) {
        int current = switch (field) {
            case "fpsPos" -> ClientCore.CONFIG.fpsPos;
            case "coordsPos" -> ClientCore.CONFIG.coordsPos;
            case "biomePos" -> ClientCore.CONFIG.biomePos;
            case "armorPos" -> ClientCore.CONFIG.armorPos;
            case "cpsPos" -> ClientCore.CONFIG.cpsPos;
            case "keysPos" -> ClientCore.CONFIG.keysPos;
            case "directionPos" -> ClientCore.CONFIG.directionPos;
            default -> ClientCore.CONFIG.clockPos;
        };
        String[] names = {"TOP LEFT", "TOP RIGHT", "BOTTOM LEFT", "BOTTOM RIGHT"};
        addRenderableWidget(Button.builder(Component.literal(title + "     " + names[Math.floorMod(current, 4)] + "  ›"), b -> {
            int next = (current + 1) % 4;
            switch (field) {
                case "fpsPos" -> ClientCore.CONFIG.fpsPos = next;
                case "coordsPos" -> ClientCore.CONFIG.coordsPos = next;
                case "biomePos" -> ClientCore.CONFIG.biomePos = next;
                case "armorPos" -> ClientCore.CONFIG.armorPos = next;
                case "cpsPos" -> ClientCore.CONFIG.cpsPos = next;
                case "keysPos" -> ClientCore.CONFIG.keysPos = next;
                case "directionPos" -> ClientCore.CONFIG.directionPos = next;
                default -> ClientCore.CONFIG.clockPos = next;
            }
            ClientCore.CONFIG.save();
            rebuild();
        }).bounds(x, y, w, 30).build());
    }

    private void addToggle(String title, String subtitle, java.util.function.Supplier<Boolean> get,
                           java.util.function.Consumer<Boolean> set, int x, int y, int w) {
        addRenderableWidget(Button.builder(Component.literal(title + "     " + (get.get() ? "ON  ●" : "OFF  ○")), b -> {
            set.accept(!get.get());
            ClientCore.CONFIG.save();
            rebuild();
        }).bounds(x, y, w, 54).build());
    }

    private void rebuild() {
        clearWidgets();
        init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x9903080D);
        g.fill(left, top, left + panelW, top + panelH, 0xF20C1420);
        g.fill(left, top, left + 3, top + panelH, 0xFF9BFF45);
        g.fill(left + 1, top + 1, left + 166, top + panelH - 1, 0xF9101927);
        g.fill(left + 166, top + 1, left + 167, top + panelH - 1, 0xFF263342);
        g.text(font, "CORE CLIENT", left + 20, top + 24, 0xFF9BFF45, true);
        g.text(font, "CLIENT CONTROL CENTER", left + 20, top + 43, 0xFF8191A4, false);
        g.text(font, "MENU KEY: RIGHT SHIFT", left + 20, top + 61, 0xFF9BFF45, false);
        g.text(font, page == Page.HUD ? "HUD MODULES" : page == Page.VISUAL ? "VISUAL MODULES" : page == Page.KEYBINDS ? "KEYBIND SETTINGS" : page == Page.LAYOUT ? "HUD POSITION EDITOR" : "SETTINGS",
            left + 190, top + 34, 0xFFF1F5F9, true);
        g.text(font, page == Page.HUD ? "Compact on-screen information" :
            page == Page.VISUAL ? "Tune your visual experience" : page == Page.KEYBINDS ? "Select a row, then press the new key  ·  ESC cancels" : page == Page.LAYOUT ? "Choose where each HUD module appears" : "Manage your client setup",
            left + 190, top + 53, 0xFF8796A8, false);
        g.fill(left + 190, top + 78, left + panelW - 24, top + 79, 0xFF263342);
        int cx = left + 190;
        int cw = panelW - 214;
        if (page == Page.HUD) {
            for (int i = 0; i < 4; i++) {
                card(g, cx, top + 98 + i * 70, (cw - 14) / 2, 60);
                card(g, cx + (cw - 14) / 2 + 14, top + 98 + i * 70, (cw - 14) / 2, 60);
            }
            card(g, cx, top + 378, (cw - 14) / 2, 38);
        } else if (page == Page.VISUAL) {
            card(g, cx, top + 105, (cw - 14) / 2, 60);
            card(g, cx + (cw - 14) / 2 + 14, top + 105, (cw - 14) / 2, 60);
            card(g, cx, top + 183, (cw - 14) / 2, 60);
        } else if (page == Page.KEYBINDS) {
            for (int i = 0; i < 7; i++) card(g, cx, top + 94 + i * 46, cw, 42);
        } else if (page == Page.LAYOUT) {
            for (int i = 0; i < 8; i++) card(g, cx, top + 100 + i * 36, cw, 30);
        } else {
            for (int i = 0; i < 3; i++) card(g, cx, top + 106 + i * 42, cw, 34);
        }
        g.text(font, "CORE CLIENT  /  FABRIC", left + 20, top + panelH - 25, 0xFF667789, false);
        super.extractRenderState(g, mx, my, delta);
    }

    private void card(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFF111D2A);
        g.fill(x, y, x + w, y + 1, 0xFF2B3B4C);
        g.fill(x, y, x + 2, y + h, 0xFF9BFF45);
    }

    @Override public boolean isPauseScreen() { return false; }
}