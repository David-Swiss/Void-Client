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
        panelW = Math.max(280, width - 16);
        panelH = Math.max(180, height - 16);
        left = (width - panelW) / 2;
        top = (height - panelH) / 2;

        int navY = top + 48;
        int navGap = 4;
        int navW = (panelW - 24 - navGap * 4) / 5;
        Page[] pages = {Page.HUD, Page.VISUAL, Page.KEYBINDS, Page.LAYOUT, Page.SETTINGS};
        String[] labels = {"HUD", "VISUAL", "KEYS", "LAYOUT", "SETTINGS"};
        for (int i = 0; i < pages.length; i++) {
            addRenderableWidget(nav(labels[i], pages[i], left + 12 + i * (navW + navGap), navY, navW));
        }
        addRenderableWidget(Button.builder(Component.literal("×"), b -> onClose())
            .bounds(left + panelW - 30, top + 10, 20, 20).build());

        int contentX = left + 12;
        int contentW = panelW - 24;
        int y = top + 82;
        int gap = 6;
        if (page == Page.HUD) {
            int w = (contentW - gap * 2) / 3;
            addToggle("FPS", "Frames per second", () -> ClientCore.CONFIG.showFps, v -> ClientCore.CONFIG.showFps = v, contentX, y, w);
            addToggle("CPS", "Clicks per second", () -> ClientCore.CONFIG.showCps, v -> ClientCore.CONFIG.showCps = v, contentX + w + gap, y, w);
            addToggle("KEYSTROKES", "Keyboard display", () -> ClientCore.CONFIG.showKeystrokes, v -> ClientCore.CONFIG.showKeystrokes = v, contentX + (w + gap) * 2, y, w);
            addToggle("COORDS", "Player position", () -> ClientCore.CONFIG.showCoords, v -> ClientCore.CONFIG.showCoords = v, contentX, y + 34, w);
            addToggle("ARMOR", "Armor status", () -> ClientCore.CONFIG.showArmor, v -> ClientCore.CONFIG.showArmor = v, contentX + w + gap, y + 34, w);
            addToggle("BIOME", "Current biome", () -> ClientCore.CONFIG.showBiome, v -> ClientCore.CONFIG.showBiome = v, contentX + (w + gap) * 2, y + 34, w);
            addToggle("DIRECTION", "Facing direction", () -> ClientCore.CONFIG.showDirection, v -> ClientCore.CONFIG.showDirection = v, contentX, y + 68, w);
            addToggle("CLOCK", "World time", () -> ClientCore.CONFIG.showClock, v -> ClientCore.CONFIG.showClock = v, contentX + w + gap, y + 68, w);
            addToggle("HUD MASTER", "Show HUD", () -> ClientCore.CONFIG.hudEnabled, v -> ClientCore.CONFIG.hudEnabled = v, contentX + (w + gap) * 2, y + 68, w);
        } else if (page == Page.VISUAL) {
            int w = (contentW - gap * 2) / 3;
            addToggle("CROSSHAIR", "Green custom crosshair", () -> ClientCore.CONFIG.customCrosshair, v -> ClientCore.CONFIG.customCrosshair = v, contentX, y, w);
            addToggle("ZOOM", "Hold zoom key", () -> ClientCore.CONFIG.zoomEnabled, v -> ClientCore.CONFIG.zoomEnabled = v, contentX + w + gap, y, w);
            addToggle("FULLBRIGHT", "World brightness", () -> ClientCore.CONFIG.fullbright, v -> ClientCore.CONFIG.fullbright = v, contentX + (w + gap) * 2, y, w);
        } else if (page == Page.KEYBINDS) {
            String[] ids = {"menu", "waypoint", "hud", "zoom", "fullbright", "crosshair", "inventory"};
            String[] names = {"Open Menu", "Waypoints", "Toggle HUD", "Zoom", "Fullbright", "Crosshair", "Inventory"};
            int w = (contentW - gap) / 2;
            for (int i = 0; i < ids.length; i++) {
                net.minecraft.client.KeyMapping mapping = switch (ids[i]) {
                    case "menu" -> ClientCore.menu;
                    case "waypoint" -> ClientCore.waypoint;
                    case "hud" -> ClientCore.hud;
                    case "zoom" -> ClientCore.zoom;
                    case "fullbright" -> ClientCore.fullbright;
                    case "crosshair" -> ClientCore.crosshair;
                    default -> ClientCore.inventory;
                };
                addKeybind(names[i], ids[i], mapping, contentX + (i % 2) * (w + gap), y + (i / 2) * 31, w);
            }
        } else if (page == Page.LAYOUT) {
            String[] ids = {"fpsPos", "coordsPos", "biomePos", "armorPos", "cpsPos", "keysPos", "directionPos", "clockPos"};
            String[] names = {"FPS", "Coordinates", "Biome", "Armor", "CPS", "Keystrokes", "Direction", "World Clock"};
            int w = (contentW - gap) / 2;
            for (int i = 0; i < ids.length; i++) {
                addPosition(names[i], ids[i], contentX + (i % 2) * (w + gap), y + (i / 2) * 31, w);
            }
        } else {
            String[] names = {"RESET HUD", "RESET VISUALS", "RESET KEYBINDS"};
            for (int i = 0; i < names.length; i++) {
                final int action = i;
                addRenderableWidget(Button.builder(Component.literal(names[i]), b -> {
                    if (action == 0) {
                        ClientCore.CONFIG.hudEnabled = true;
                        ClientCore.CONFIG.showFps = true;
                        ClientCore.CONFIG.showCoords = true;
                        ClientCore.CONFIG.showArmor = true;
                        ClientCore.CONFIG.showBiome = true;
                        ClientCore.CONFIG.showDirection = true;
                        ClientCore.CONFIG.showClock = false;
                        ClientCore.CONFIG.showCps = false;
                        ClientCore.CONFIG.showKeystrokes = false;
                    } else if (action == 1) {
                        ClientCore.CONFIG.customCrosshair = false;
                        ClientCore.CONFIG.zoomEnabled = false;
                        ClientCore.CONFIG.fullbright = false;
                    } else {
                        ClientCore.setBinding("menu", InputConstants.KEY_RSHIFT);
                        ClientCore.setBinding("waypoint", InputConstants.KEY_F9);
                        ClientCore.setBinding("hud", InputConstants.KEY_F8);
                        ClientCore.setBinding("zoom", InputConstants.KEY_C);
                        ClientCore.setBinding("fullbright", InputConstants.KEY_B);
                        ClientCore.setBinding("crosshair", InputConstants.KEY_H);
                        ClientCore.setBinding("inventory", InputConstants.KEY_I);
                    }
                    ClientCore.CONFIG.save();
                    rebuild();
                }).bounds(contentX, y + i * 34, contentW, 28).build());
            }
        }
    }

    private Button nav(String title, Page target, int x, int y, int w) {
        return Button.builder(Component.literal((page == target ? "• " : "") + title), b -> {
            page = target;
            waitingForKey = null;
            rebuild();
        }).bounds(x, y, w, 24).build();
    }

    private void addKeybind(String title, String id, net.minecraft.client.KeyMapping mapping, int x, int y, int w) {
        String label = waitingForKey != null && waitingForKey.equals(id)
            ? "PRESS KEY / ESC"
            : mapping.getTranslatedKeyMessage().getString();
        addRenderableWidget(Button.builder(Component.literal(title + "  :  " + label), b -> {
            waitingForKey = id;
            rebuild();
        }).bounds(x, y, w, 26).build());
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
        addRenderableWidget(Button.builder(Component.literal(title + "  ·  " + names[Math.floorMod(current, 4)]), b -> {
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
        }).bounds(x, y, w, 26).build());
    }

    private void addToggle(String title, String subtitle, java.util.function.Supplier<Boolean> get,
                           java.util.function.Consumer<Boolean> set, int x, int y, int w) {
        addRenderableWidget(Button.builder(Component.literal(title + "  " + (get.get() ? "ON" : "OFF")), b -> {
            set.accept(!get.get());
            ClientCore.CONFIG.save();
            rebuild();
        }).bounds(x, y, w, 28).build());
    }

    private void rebuild() {
        clearWidgets();
        init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0xB0000000);
        g.fill(left, top, left + panelW, top + panelH, 0xF20C1420);
        g.fill(left, top, left + panelW, top + 2, 0xFF9BFF45);
        g.fill(left + 1, top + 1, left + panelW - 1, top + 39, 0xFF111D2A);
        g.text(font, "CORE CLIENT", left + 12, top + 12, 0xFF9BFF45, true);
        g.text(font, page == Page.HUD ? "HUD MODULES" : page == Page.VISUAL ? "VISUALS" :
            page == Page.KEYBINDS ? "KEYBINDS" : page == Page.LAYOUT ? "HUD LAYOUT" : "SETTINGS",
            left + 112, top + 12, 0xFFF1F5F9, true);
        g.fill(left + 10, top + 76, left + panelW - 10, top + 77, 0xFF263342);
        super.extractRenderState(g, mx, my, delta);
    }

    @Override public boolean isPauseScreen() { return false; }
}