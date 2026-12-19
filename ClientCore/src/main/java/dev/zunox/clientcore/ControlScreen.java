package dev.zunox.clientcore;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class ControlScreen extends Screen {
    private enum Page { HUD, VISUAL, PERFORMANCE, KEYBINDS, LAYOUT, SETTINGS }
    private Page page = Page.HUD;
    private String waitingForKey;
    private int left, top, panelW, panelH, scroll;
    private String search = "";
    private boolean searchFocused = false;
    private int nextPreset = 0;
    private int confirmResetIndex = -1;
    private static final float TEXT_SCALE = 0.82f;
    private static final int GAP = 10;

    public ControlScreen() { super(Component.literal("Core Client")); }

    @Override protected void init() {
        panelW = Math.max(1, Math.min(1080, width - 24));
        panelH = Math.max(1, Math.min(680, height - 24));
        left = Math.max(0, (width - panelW) / 2);
        top = Math.max(0, (height - panelH) / 2);
        scroll = 0;
        confirmResetIndex = -1;
    }

    private boolean compactSidebar() { return panelW < 560; }
    private boolean compactHeight() { return panelH < 390; }
    private boolean tinyHeight() { return panelH < 270; }
    private int sidebarWidth() {
        return compactSidebar() ? 54 : Math.max(124, Math.min(184, panelW / 5));
    }
    private int sidebarNavTop() { return top + (tinyHeight() ? 56 : compactHeight() ? 58 : 82); }
    private int sidebarStep() { return tinyHeight() ? 20 : compactHeight() ? 28 : 39; }
    private int sidebarItemHeight() { return tinyHeight() ? 18 : compactHeight() ? 24 : 33; }
    private int rowHeight() { return tinyHeight() ? 46 : compactHeight() ? 54 : 60; }
    private int rowStride() { return rowHeight() + GAP; }
    private int searchTop() { return top + (tinyHeight() ? 67 : compactHeight() ? 82 : 98); }
    private int contentTop() { return top + (tinyHeight() ? 96 : compactHeight() ? 112 : 132); }
    private int contentLeft() { return left + sidebarWidth() + (compactSidebar() ? 10 : 18); }
    private int contentRight() { return left + panelW - (compactSidebar() ? 12 : 24); }
    private int contentBottom() { return top + panelH - (tinyHeight() ? 8 : compactHeight() ? 18 : 48); }
    private int columns() { return contentRight() - contentLeft() >= 690 ? 2 : 1; }
    private int cellW() { return Math.max(1, (contentRight() - contentLeft() - (columns() - 1) * GAP) / columns()); }
    private int maxScroll() {
        int rows = (count() + columns() - 1) / columns();
        int totalHeight = rows == 0 ? 0 : rows * rowStride() - GAP;
        int overflow = Math.max(0, totalHeight - Math.max(0, contentBottom() - contentTop()));
        return overflow == 0 ? 0 : ((overflow + rowStride() - 1) / rowStride()) * rowStride();
    }
    private String pageTitle() {
        return switch(page) {
            case HUD -> "HUD MODULES";
            case VISUAL -> "VISUAL CUSTOMIZATION";
            case PERFORMANCE -> "PERFORMANCE";
            case KEYBINDS -> "KEYBIND SETTINGS";
            case LAYOUT -> "HUD LAYOUT";
            case SETTINGS -> "CLIENT SETTINGS";
        };
    }
    private String pageSubtitle() {
        return switch(page) {
            case HUD -> "Choose which information appears in-game.";
            case VISUAL -> "Customize your local visual experience.";
            case PERFORMANCE -> "Adjust client-side settings for smoother play.";
            case KEYBINDS -> "Set the keyboard shortcuts used by Core Client.";
            case LAYOUT -> "Place every HUD element where you want it.";
            case SETTINGS -> "Manage and reset your client configuration.";
        };
    }
    private String itemIcon(int i) {
        if(page == Page.HUD) return new String[]{"FPS","CPS","KEY","XYZ","ARM","BIO","DIR","CLK","RAM","SES","ALL","NET","DUR","FX","SPD","SPR","SNK","DIM","LGT","GPH"}[i];
        if(page == Page.VISUAL) return new String[]{"AIM","ZOO","LIT"}[i];
        if(page == Page.PERFORMANCE) return new String[]{"RND","SIM","ENT","FX","OPT"}[i];
        if(page == Page.KEYBINDS) return "KEY";
        if(page == Page.LAYOUT) return i == 18 ? "EDIT" : "POS";
        return new String[]{"HUD","VIS","KEY"}[i];
    }

    private void smallText(GuiGraphicsExtractor g,String value,int x,int y,int color,boolean shadow) {
        g.pose().pushMatrix();
        g.pose().translate(x,y);
        g.pose().scale(TEXT_SCALE,TEXT_SCALE);
        g.text(font,value,0,0,color,shadow);
        g.pose().popMatrix();
    }

    private String fitText(String value,int maxWidth) {
        String result=value;
        while(!result.isEmpty() && font.width(result)*TEXT_SCALE>maxWidth) result=result.substring(0,result.length()-1);
        if(!result.equals(value) && result.length()>1) result=result.substring(0,result.length()-1)+"…";
        return result;
    }

    private int rawCount() {
        return switch (page) {
            case HUD -> 20;
            case VISUAL -> 3;
            case PERFORMANCE -> 5;
            case KEYBINDS -> 7;
            case LAYOUT -> 19;
            case SETTINGS -> 3;
        };
    }

    private java.util.List<Integer> visibleItems() {
        java.util.List<Integer> found = new java.util.ArrayList<>();
        String q = search.toLowerCase(java.util.Locale.ROOT).trim();
        for (int i=0;i<rawCount();i++) {
            String name = itemName(i).toLowerCase(java.util.Locale.ROOT);
            String description = itemDescription(i).toLowerCase(java.util.Locale.ROOT);
            if (q.isEmpty() || name.contains(q) || description.contains(q)) found.add(i);
        }
        return found;
    }
    private int count() { return visibleItems().size(); }

    private String itemName(int i) {
        return switch (page) {
            case HUD -> new String[]{"FPS Counter","CPS Counter","Keystrokes","Coordinates","Armor HUD","Biome","Direction","World Clock","Memory Usage","Session Timer","HUD Master","Ping Display","Durability HUD","Active Effects","Speed HUD","Sprint Status","Sneak Status","Dimension","Light Level","FPS Graph"}[i];
            case VISUAL -> new String[]{"Custom Crosshair","Zoom","Fullbright"}[i];
            case PERFORMANCE -> new String[]{"Render Distance","Simulation Distance","Entity Distance","Particles","Performance Preset"}[i];
            case KEYBINDS -> new String[]{"Open Menu","Open Waypoints","Toggle HUD","Hold Zoom","Toggle Fullbright","Toggle Crosshair","Open Inventory"}[i];
            case LAYOUT -> new String[]{"FPS Position","Coordinates Position","Biome Position","Armor Position","CPS Position","Keystrokes Position","Direction Position","Clock Position","Memory Position","Session Timer Position","Ping Position","Durability Position","Effects Position","Speed Position","Sprint Position","Sneak Position","Dimension Position","Light Position","Open HUD Editor"}[i];
            case SETTINGS -> new String[]{"Reset HUD Modules","Reset Visual Modules","Reset All Keybinds"}[i];
        };
    }

    private boolean itemEnabled(int i) {
        return switch (page) {
            case HUD -> switch (i) {
                case 0 -> ClientCore.CONFIG.showFps; case 1 -> ClientCore.CONFIG.showCps;
                case 2 -> ClientCore.CONFIG.showKeystrokes; case 3 -> ClientCore.CONFIG.showCoords;
                case 4 -> ClientCore.CONFIG.showArmor; case 5 -> ClientCore.CONFIG.showBiome;
                case 6 -> ClientCore.CONFIG.showDirection; case 7 -> ClientCore.CONFIG.showClock;
                case 8 -> ClientCore.CONFIG.showMemory; case 9 -> ClientCore.CONFIG.showSessionTime;
                case 11 -> ClientCore.CONFIG.showPing; case 12 -> ClientCore.CONFIG.showDurability;
                case 13 -> ClientCore.CONFIG.showEffects; case 14 -> ClientCore.CONFIG.showSpeed;
                case 15 -> ClientCore.CONFIG.showSprint; case 16 -> ClientCore.CONFIG.showSneak;
                case 17 -> ClientCore.CONFIG.showDimension; case 18 -> ClientCore.CONFIG.showLight; case 19 -> ClientCore.CONFIG.showFpsGraph;
                default -> ClientCore.CONFIG.hudEnabled;
            };
            case VISUAL -> switch (i) {
                case 0 -> ClientCore.CONFIG.customCrosshair; case 1 -> ClientCore.CONFIG.zoomEnabled;
                default -> ClientCore.CONFIG.fullbright;
            };
            default -> false;
        };
    }

    private String itemDescription(int i) {
        return switch(page) {
            case HUD -> new String[]{
                "Show your current frames per second.",
                "Display left and right clicks per second.",
                "Live movement keys and mouse buttons.",
                "Show your current world coordinates.",
                "Display your equipped armor value.",
                "Show the biome you are currently in.",
                "Display the direction you are facing.",
                "Show the current in-game world time.",
                "Show Java memory usage and its configured limit.",
                "Show time elapsed since Core Client started.",
                "Enable or disable every HUD module.",
                "Display your current network ping in milliseconds.",
                "Show remaining durability for armor and the held item.",
                "List active status effects and their remaining time.",
                "Show your current horizontal movement speed.",
                "Show whether sprinting is active.",
                "Show whether sneaking is active.",
                "Display the current Minecraft dimension.",
                "Show the local block light level from 0 to 15.",
                "Display a compact live history of your frame rate."
            }[i];
            case VISUAL -> new String[]{
                "Replace the vanilla crosshair with a clean custom design.",
                "Toggle the client zoom feature.",
                "Increase the game's brightness locally."
            }[i];
            case PERFORMANCE -> new String[]{
                "Lower view distance to reduce chunk rendering work.",
                "Lower simulation range to reduce ticking work.",
                "Reduce how far entities are rendered.",
                "Cycle particle density to reduce visual effects.",
                "Apply Low, Balanced or Quality settings to Minecraft."
            }[i];
            case KEYBINDS -> new String[]{
                "Choose the keyboard key that opens this menu.",
                "Choose the key for your saved waypoints.",
                "Choose the key that toggles the HUD.",
                "Choose the key used while zooming.",
                "Choose the key that toggles fullbright.",
                "Choose the key that toggles the crosshair.",
                "Choose the key that opens the inventory view."
            }[i];
            case LAYOUT -> i==18 ? "Open the editor and drag each HUD module freely." : "Cycle through the four screen corners.";
            case SETTINGS -> new String[]{
                "Restore the default HUD module visibility.",
                "Turn off custom visual modules.",
                "Restore the default client key assignments."
            }[i];
        };
    }

    private String itemValue(int i) {
        if (page == Page.HUD || page == Page.VISUAL) return itemEnabled(i) ? "ON" : "OFF";
        if (page == Page.PERFORMANCE) return switch(i) { case 0 -> PerformanceManager.renderDistance()+" chunks"; case 1 -> PerformanceManager.simulationDistance()+" chunks"; case 2 -> String.format(java.util.Locale.ROOT,"%.0f%%",PerformanceManager.entityDistance()*100); case 3 -> PerformanceManager.particles(); default -> "APPLY PRESET"; };
        if (page == Page.KEYBINDS) {
            net.minecraft.client.KeyMapping m = mapping(i);
            return waitingForKey != null && waitingForKey.equals(bindingId(i))
                ? "PRESS KEY  ·  ESC CANCEL" : m.getTranslatedKeyMessage().getString();
        }
        if (page == Page.LAYOUT) {
            if(i==18) return "DRAG MODULES";
            int p = position(i);
            return new String[]{"TOP LEFT","TOP RIGHT","BOTTOM LEFT","BOTTOM RIGHT"}[Math.floorMod(p,4)];
        }
        return "CLICK TO RESET";
    }

    private net.minecraft.client.KeyMapping mapping(int i) {
        return switch (i) {
            case 0 -> ClientCore.menu; case 1 -> ClientCore.waypoint; case 2 -> ClientCore.hud;
            case 3 -> ClientCore.zoom; case 4 -> ClientCore.fullbright; case 5 -> ClientCore.crosshair;
            default -> ClientCore.inventory;
        };
    }
    private String bindingId(int i) {
        return new String[]{"menu","waypoint","hud","zoom","fullbright","crosshair","inventory"}[i];
    }
    private int position(int i) {
        return switch(i) {
            case 0 -> ClientCore.CONFIG.fpsPos; case 1 -> ClientCore.CONFIG.coordsPos;
            case 2 -> ClientCore.CONFIG.biomePos; case 3 -> ClientCore.CONFIG.armorPos;
            case 4 -> ClientCore.CONFIG.cpsPos; case 5 -> ClientCore.CONFIG.keysPos;
            case 6 -> ClientCore.CONFIG.directionPos; case 7 -> ClientCore.CONFIG.clockPos;
            case 8 -> ClientCore.CONFIG.memoryPos; case 9 -> ClientCore.CONFIG.sessionPos;
            case 10 -> ClientCore.CONFIG.pingPos; case 11 -> ClientCore.CONFIG.durabilityPos; case 12 -> ClientCore.CONFIG.effectsPos;
            case 13 -> ClientCore.CONFIG.speedPos; case 14 -> ClientCore.CONFIG.sprintPos; case 15 -> ClientCore.CONFIG.sneakPos;
            case 16 -> ClientCore.CONFIG.dimensionPos; default -> ClientCore.CONFIG.lightPos;
        };
    }
    private void setPosition(int i, int v) {
        switch(i) {
            case 0 -> ClientCore.CONFIG.fpsPos=v; case 1 -> ClientCore.CONFIG.coordsPos=v;
            case 2 -> ClientCore.CONFIG.biomePos=v; case 3 -> ClientCore.CONFIG.armorPos=v;
            case 4 -> ClientCore.CONFIG.cpsPos=v; case 5 -> ClientCore.CONFIG.keysPos=v;
            case 6 -> ClientCore.CONFIG.directionPos=v; case 7 -> ClientCore.CONFIG.clockPos=v;
            case 8 -> ClientCore.CONFIG.memoryPos=v; case 9 -> ClientCore.CONFIG.sessionPos=v;
            case 10 -> ClientCore.CONFIG.pingPos=v; case 11 -> ClientCore.CONFIG.durabilityPos=v; case 12 -> ClientCore.CONFIG.effectsPos=v;
            case 13 -> ClientCore.CONFIG.speedPos=v; case 14 -> ClientCore.CONFIG.sprintPos=v; case 15 -> ClientCore.CONFIG.sneakPos=v;
            case 16 -> ClientCore.CONFIG.dimensionPos=v; default -> ClientCore.CONFIG.lightPos=v;
        }
    }

    private void activate(int i) {
        if (page == Page.HUD) {
            switch(i) {
                case 0 -> ClientCore.CONFIG.showFps=!ClientCore.CONFIG.showFps;
                case 1 -> ClientCore.CONFIG.showCps=!ClientCore.CONFIG.showCps;
                case 2 -> ClientCore.CONFIG.showKeystrokes=!ClientCore.CONFIG.showKeystrokes;
                case 3 -> ClientCore.CONFIG.showCoords=!ClientCore.CONFIG.showCoords;
                case 4 -> ClientCore.CONFIG.showArmor=!ClientCore.CONFIG.showArmor;
                case 5 -> ClientCore.CONFIG.showBiome=!ClientCore.CONFIG.showBiome;
                case 6 -> ClientCore.CONFIG.showDirection=!ClientCore.CONFIG.showDirection;
                case 7 -> ClientCore.CONFIG.showClock=!ClientCore.CONFIG.showClock;
                case 8 -> ClientCore.CONFIG.showMemory=!ClientCore.CONFIG.showMemory;
                case 9 -> ClientCore.CONFIG.showSessionTime=!ClientCore.CONFIG.showSessionTime;
                case 10 -> ClientCore.CONFIG.hudEnabled=!ClientCore.CONFIG.hudEnabled;
                case 11 -> ClientCore.CONFIG.showPing=!ClientCore.CONFIG.showPing;
                case 12 -> ClientCore.CONFIG.showDurability=!ClientCore.CONFIG.showDurability;
                case 13 -> ClientCore.CONFIG.showEffects=!ClientCore.CONFIG.showEffects;
                case 14 -> ClientCore.CONFIG.showSpeed=!ClientCore.CONFIG.showSpeed;
                case 15 -> ClientCore.CONFIG.showSprint=!ClientCore.CONFIG.showSprint;
                case 16 -> ClientCore.CONFIG.showSneak=!ClientCore.CONFIG.showSneak;
                case 17 -> ClientCore.CONFIG.showDimension=!ClientCore.CONFIG.showDimension;
                case 18 -> ClientCore.CONFIG.showLight=!ClientCore.CONFIG.showLight;
                case 19 -> ClientCore.CONFIG.showFpsGraph=!ClientCore.CONFIG.showFpsGraph;
            }
        } else if (page == Page.VISUAL) {
            if(i==0) ClientCore.CONFIG.customCrosshair=!ClientCore.CONFIG.customCrosshair;
            else if(i==1) ClientCore.CONFIG.zoomEnabled=!ClientCore.CONFIG.zoomEnabled;
            else ClientCore.CONFIG.fullbright=!ClientCore.CONFIG.fullbright;
        } else if (page == Page.PERFORMANCE) {
            if(i==0) PerformanceManager.cycleRenderDistance();
            else if(i==1) PerformanceManager.cycleSimulationDistance();
            else if(i==2) PerformanceManager.cycleEntityDistance();
            else if(i==3) PerformanceManager.cycleParticles();
            else { PerformanceManager.applyPreset(nextPreset); nextPreset=(nextPreset+1)%3; }
        } else if (page == Page.KEYBINDS) {
            waitingForKey = bindingId(i);
        } else if (page == Page.LAYOUT) {
            if(i==18) { minecraft.gui.setScreen(new HudEditorScreen()); return; }
            setPosition(i,(position(i)+1)%4);
            String id=new String[]{"fps","coords","biome","armor","cps","keys","direction","clock","memory","session","ping","durability","effects","speed","sprint","sneak","dimension","light"}[i];
            ClientCore.CONFIG.hudX.remove(id); ClientCore.CONFIG.hudY.remove(id);
        } else if (page == Page.SETTINGS) {
            if(i==0) {
                ClientCore.CONFIG.hudEnabled=true; ClientCore.CONFIG.showFps=true;
                ClientCore.CONFIG.showCoords=true; ClientCore.CONFIG.showArmor=true;
                ClientCore.CONFIG.showBiome=true; ClientCore.CONFIG.showDirection=true;
                ClientCore.CONFIG.showClock=false; ClientCore.CONFIG.showCps=false;
                ClientCore.CONFIG.showKeystrokes=false; ClientCore.CONFIG.showMemory=false;
                ClientCore.CONFIG.showSessionTime=false; ClientCore.CONFIG.showPing=true;
                ClientCore.CONFIG.showDurability=false; ClientCore.CONFIG.showEffects=false;
                ClientCore.CONFIG.showSpeed=false; ClientCore.CONFIG.showSprint=false; ClientCore.CONFIG.showSneak=false;
                ClientCore.CONFIG.showDimension=false; ClientCore.CONFIG.showLight=false; ClientCore.CONFIG.showFpsGraph=false;
                ClientCore.CONFIG.fpsPos=0;ClientCore.CONFIG.coordsPos=0;ClientCore.CONFIG.biomePos=0;ClientCore.CONFIG.armorPos=0;
                ClientCore.CONFIG.cpsPos=1;ClientCore.CONFIG.keysPos=1;ClientCore.CONFIG.directionPos=0;ClientCore.CONFIG.clockPos=0;
                ClientCore.CONFIG.memoryPos=1;ClientCore.CONFIG.sessionPos=1;ClientCore.CONFIG.pingPos=0;
                ClientCore.CONFIG.durabilityPos=3;ClientCore.CONFIG.effectsPos=3;
                ClientCore.CONFIG.speedPos=1;ClientCore.CONFIG.sprintPos=1;ClientCore.CONFIG.sneakPos=1;
                ClientCore.CONFIG.dimensionPos=1;ClientCore.CONFIG.lightPos=1;
                ClientCore.CONFIG.hudX.clear(); ClientCore.CONFIG.hudY.clear();
            } else if(i==1) {
                ClientCore.CONFIG.customCrosshair=false; ClientCore.CONFIG.zoomEnabled=false;
                ClientCore.CONFIG.fullbright=false;
            } else {
                ClientCore.setBinding("menu",InputConstants.KEY_RSHIFT);
                ClientCore.setBinding("waypoint",InputConstants.KEY_F9);
                ClientCore.setBinding("hud",InputConstants.KEY_F8);
                ClientCore.setBinding("zoom",InputConstants.KEY_C);
                ClientCore.setBinding("fullbright",InputConstants.KEY_B);
                ClientCore.setBinding("crosshair",InputConstants.KEY_H);
                ClientCore.setBinding("inventory",InputConstants.KEY_I);
            }
        }
        ClientCore.CONFIG.save();
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        // Minecraft 26.3 reports the left mouse button as SDL button 1.
        if (event.button() != 1) return super.mouseClicked(event, doubleClick);

        if (mx >= left + panelW - 36 && mx <= left + panelW - 10
                && my >= top + 12 && my <= top + 38) {
            onClose();
            return true;
        }

        // Header navigation: Modules, Waypoints and Settings.
        if (panelW >= 740 && my >= top + 9 && my <= top + 42) {
            int modulesX = left + 254;
            int waypointsX = left + 344;
            int settingsX = left + 456;
            if (mx >= modulesX && mx <= modulesX + 78) {
                page = Page.HUD; scroll = 0; waitingForKey = null; search = "";
                searchFocused = false; confirmResetIndex = -1; return true;
            }
            if (mx >= waypointsX && mx <= waypointsX + 100) {
                minecraft.gui.setScreen(new WaypointScreen());
                return true;
            }
            if (mx >= settingsX && mx <= settingsX + 88) {
                page = Page.SETTINGS; scroll = 0; waitingForKey = null; search = "";
                searchFocused = false; confirmResetIndex = -1; return true;
            }
        }

        // Sidebar categories.
        for (int i = 0; i < Page.values().length; i++) {
            int x = left + (compactSidebar() ? 6 : 12), y = sidebarNavTop() + i * sidebarStep();
            int w = sidebarWidth() - (compactSidebar() ? 12 : 24);
            if (mx >= x && mx <= x + w && my >= y && my <= y + sidebarItemHeight()) {
                if (page != Page.values()[i]) {
                    page = Page.values()[i];
                    scroll = 0;
                    waitingForKey = null;
                    confirmResetIndex = -1;
                }
                return true;
            }
        }

        // Search field.
        if (mx >= contentLeft() && mx <= contentRight()
                && my >= searchTop() && my <= searchTop() + 28) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;

        // Module rows. The full row is the action target; no decorative fake buttons.
        if (mx >= contentLeft() && mx <= contentRight()
                && my >= contentTop() && my <= contentBottom()) {
            int cols = columns(), cw = cellW(), stride = cw + GAP;
            int relX = (int)mx - contentLeft();
            int col = relX / stride;
            if (col < 0 || col >= cols || relX % stride >= cw) return true;

            int relY = (int)my - contentTop() + scroll;
            int row = relY / rowStride();
            if (relY % rowStride() >= rowHeight()) return true;
            int visibleIndex = row * cols + col;
            if (visibleIndex >= 0 && visibleIndex < count()) {
                int actual = visibleItems().get(visibleIndex);
                if (page == Page.SETTINGS) {
                    // Two-step confirmation prevents accidental configuration resets.
                    if (confirmResetIndex == actual) {
                        activate(actual);
                        confirmResetIndex = -1;
                    } else {
                        confirmResetIndex = actual;
                    }
                } else {
                    activate(actual);
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (mx >= left + 8 && mx <= left + panelW - 8
                && my >= top + 48 && my <= top + panelH - 8) {
            int steps = (int)Math.round(vertical);
            if (steps == 0 && vertical != 0) steps = vertical > 0 ? 1 : -1;
            scroll = Math.max(0, Math.min(maxScroll(), scroll - steps * rowStride()));
            return true;
        }
        return super.mouseScrolled(mx, my, horizontal, vertical);
    }

    @Override public boolean keyPressed(KeyEvent event) {
        if(waitingForKey!=null) {
            InputConstants.Key key=InputConstants.getKey(event);
            if(key.getValue()==InputConstants.KEY_ESCAPE) waitingForKey=null;
            else { ClientCore.setBinding(waitingForKey,key.getValue()); waitingForKey=null; }
            return true;
        }
        if(searchFocused) {
            int code=InputConstants.getKey(event).getValue();
            if(code==InputConstants.KEY_ESCAPE) { searchFocused=false; return true; }
            if(code==InputConstants.KEY_BACKSPACE) { if(!search.isEmpty()) search=search.substring(0,search.length()-1); scroll=0; return true; }
            if(code>=32 && code<=126 && search.length()<32) { search+=(char)code; scroll=0; return true; }
            return true;
        }
        return super.keyPressed(event);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        // Premium, original Core Client control center: compact navigation and readable module rows.
        g.fill(0, 0, width, height, 0xC900050B);
        g.fill(left - 2, top - 2, left + panelW + 2, top + panelH + 2, 0xFF050A11);
        g.fill(left, top, left + panelW, top + panelH, 0xF20C1622);
        g.fill(left, top, left + panelW, top + 52, 0xFF0D141B);
        g.fill(left, top, left + panelW, top + 3, 0xFF9BFF45);
        g.fill(left + 1, top + 51, left + panelW - 1, top + 52, 0xFF202B34);

        // Brand block.
        g.fill(left + 18, top + 12, left + 46, top + 40, 0xFF1B3028);
        g.fill(left + 18, top + 12, left + 46, top + 15, 0xFF9BFF45);
        smallText(g, "C", left + 28, top + 21, 0xFF9BFF45, true);
        smallText(g, "CORE CLIENT", left + 57, top + 12, 0xFFF1F5F9, true);
        smallText(g, "CLIENT CONTROL CENTER", left + 57, top + 28, 0xFF8A9890, false);

        // Header tabs.
        if (panelW >= 740) {
            String[] tabs = {"MODULES", "WAYPOINTS", "SETTINGS"};
            int[] xs = {left + 254, left + 344, left + 456};
            int[] ws = {78, 100, 88};
            for (int i = 0; i < tabs.length; i++) {
                boolean active = (i == 0 && page != Page.SETTINGS)
                        || (i == 2 && page == Page.SETTINGS);
                boolean hover = mx >= xs[i] && mx <= xs[i] + ws[i]
                        && my >= top + 9 && my <= top + 42;
                int bg = active ? 0xFF18251D : hover ? 0xFF17212A : 0xFF152332;
                g.fill(xs[i], top + 11, xs[i] + ws[i], top + 40, bg);
                if (active) g.fill(xs[i], top + 11, xs[i] + ws[i], top + 13, 0xFF9BFF45);
                int tw = (int)Math.ceil(font.width(tabs[i]) * TEXT_SCALE);
                smallText(g, tabs[i], xs[i] + (ws[i] - tw) / 2, top + 22,
                        active ? 0xFFDAF7D0 : 0xFFB2BDB5, true);
            }
        }

        // Client status and close control.
        if (panelW >= 520) {
            g.fill(left + panelW - 158, top + 15, left + panelW - 49, top + 37, 0xFF17241D);
            g.fill(left + panelW - 149, top + 23, left + panelW - 143, top + 29, 0xFF9BFF45);
            smallText(g, "CLIENT READY", left + panelW - 136, top + 22, 0xFFBCE7B4, true);
        }
        g.fill(left + panelW - 38, top + 11, left + panelW - 11, top + 39, 0xFF17212A);
        smallText(g, "X", left + panelW - 29, top + 21, 0xFFF0F4F0, true);

        // Sidebar.
        int sideRight = left + sidebarWidth();
        g.fill(left + 1, top + 53, sideRight, top + panelH - 1, 0xFF090E14);
        g.fill(sideRight, top + 53, sideRight + 1, top + panelH - 1, 0xFF202B34);
        if (!compactHeight() && !compactSidebar())
            smallText(g, "WORKSPACE", left + 18, top + 66, 0xFF687E93, true);
        String[] labels = {"HUD", "VISUALS", "PERFORMANCE", "KEYBINDS", "LAYOUT", "SETTINGS"};
        String[] icons = {"H", "V", "P", "K", "L", "S"};
        for (int i = 0; i < Page.values().length; i++) {
            int x = left + (compactSidebar() ? 6 : 12), y = sidebarNavTop() + i * sidebarStep();
            int w = sidebarWidth() - (compactSidebar() ? 12 : 24);
            int h = sidebarItemHeight();
            boolean active = page.ordinal() == i;
            boolean hover = mx >= x && mx <= x + w && my >= y && my <= y + h;
            g.fill(x, y, x + w, y + h,
                    active ? 0xFF18251D : hover ? 0xFF192838 : 0x00000000);
            if (active) g.fill(x, y + 5, x + 3, y + h - 5, 0xFF9BFF45);
            smallText(g, icons[i], x + (compactSidebar() ? 17 : 11), y + (compactHeight() ? 6 : 12),
                    active ? 0xFF9BFF45 : 0xFF89958F, true);
            if (!compactSidebar()) smallText(g, labels[i], x + 31, y + 12,
                    active ? 0xFFDDF5D5 : 0xFFB2BDB5, true);
        }
        if (!compactHeight() && !compactSidebar()) {
            g.fill(left + 14, top + panelH - 57, sideRight - 14, top + panelH - 56, 0xFF202B34);
            smallText(g, "CORE CLIENT", left + 18, top + panelH - 42, 0xFF9BFF45, true);
            smallText(g, "FABRIC  /  26.3", left + 18, top + panelH - 28, 0xFF77847C, false);
        }

        // Main content heading and search.
        int cx = contentLeft(), cr = contentRight();
        int titleY = top + (tinyHeight() ? 36 : compactHeight() ? 52 : 65);
        smallText(g, fitText(pageTitle(), Math.max(50, cr - cx - 6)), cx, titleY, 0xFFF1F5F9, true);
        if (!compactHeight()) smallText(g, fitText(pageSubtitle(), Math.max(50, cr - cx - 6)),
                cx, top + 81, 0xFF89958F, false);
        String countLabel = count() + (count() == 1 ? " ITEM" : " ITEMS");
        int countWidth = (int)Math.ceil(font.width(countLabel) * TEXT_SCALE);
        if (cr - cx > 280) smallText(g, countLabel, cr - countWidth, titleY, 0xFF89958F, false);

        boolean searchHover = mx >= cx && mx <= cr && my >= searchTop() && my <= searchTop() + 28;
        g.fill(cx, searchTop(), cr, searchTop() + 28,
                searchFocused ? 0xFF17241D : searchHover ? 0xFF18232B : 0xFF111A22);
        g.fill(cx, searchTop(), cx + 3, searchTop() + 28,
                searchFocused ? 0xFF9BFF45 : 0xFF46564B);
        smallText(g, search.isEmpty() ? "SEARCH MODULES..." : search,
                cx + 12, searchTop() + 10, search.isEmpty() ? 0xFF77847C : 0xFFE8EDF5, false);

        g.fill(cx, contentTop() - 8, cr, contentTop() - 7, 0xFF202B34);

        // Module row grid.
        int cols = columns(), cw = cellW();
        if (count() == 0) {
            String empty = "NO MATCHING MODULES";
            int ew = (int)Math.ceil(font.width(empty) * TEXT_SCALE);
            smallText(g, empty, cx + (cr - cx - ew) / 2, contentTop() + 28, 0xFF8294A8, true);
            smallText(g, "Try a different search term.", cx + 12, contentTop() + 47,
                    0xFF65798E, false);
        }

        for (int i = 0; i < count(); i++) {
            int actual = visibleItems().get(i);
            int col = i % cols, row = i / cols;
            int x = cx + col * (cw + GAP);
            int y = contentTop() + row * rowStride() - scroll;
            int cardRight = x + cw;
            int cardBottom = y + rowHeight();
            if (y < contentTop() || cardBottom > contentBottom()) continue;

            int clipTop = Math.max(y, contentTop());
            int clipBottom = Math.min(cardBottom, contentBottom());
            boolean hover = mx >= x && mx <= cardRight && my >= y && my <= cardBottom
                    && my >= contentTop() && my <= contentBottom();
            boolean togglePage = page == Page.HUD || page == Page.VISUAL;
            boolean enabled = togglePage && itemEnabled(actual);
            boolean compactCard = cw < 320 || rowHeight() < 70;

            g.fill(x - 1, clipTop - 1, cardRight + 1, clipBottom + 1,
                    hover ? 0xFF52634F : 0xFF26323A);
            g.fill(x, clipTop, cardRight, clipBottom,
                    hover ? 0xFF141E26 : 0xFF10171E);
            g.fill(x, clipTop, x + 3, clipBottom,
                    togglePage && enabled ? 0xFF9BFF45 : 0xFF314557);

            // Consistent compact module icon.
            int iconLeft = x + (compactCard ? 8 : 11);
            int iconTop = y + (compactCard ? (rowHeight() - 28) / 2 : 19);
            int iconSize = compactCard ? 28 : 36;
            g.fill(iconLeft, iconTop, iconLeft + iconSize, iconTop + iconSize,
                    hover ? 0xFF263B4A : 0xFF18232B);
            g.fill(iconLeft, iconTop, iconLeft + 2, iconTop + iconSize,
                    togglePage && enabled ? 0xFF9BFF45 : 0xFF53645A);
            String icon = itemIcon(actual);
            int iw = (int)Math.ceil(font.width(icon) * TEXT_SCALE);
            smallText(g, icon, iconLeft + (iconSize - iw) / 2,
                    iconTop + (iconSize == 28 ? 10 : 14),
                    togglePage && enabled ? 0xFFBFF3A8 : 0xFFE0E8E2, true);

            int textX = x + (compactCard ? 46 : 58);
            int textMax = Math.max(42, cw - (compactCard ? 116 : 160));
            String title = fitText(itemName(actual), textMax);
            smallText(g, title, textX, y + (compactCard ? 16 : 20), 0xFFF0F4F0, true);
            if (!compactCard) {
                String description = fitText(itemDescription(actual), textMax);
                smallText(g, description, textX, y + 40, 0xFF89958F, false);
            }

            // Real state/action chip at the right. Settings resets require confirmation.
            if (togglePage) {
                String state = enabled ? "ON" : "OFF";
                int switchW = compactCard ? 30 : 37;
                int sx = cardRight - (compactCard ? 39 : 49), sy = y + (compactCard ? 21 : 27);
                smallText(g, enabled ? "ON" : "OFF", cardRight - (compactCard ? 68 : 83),
                        y + (compactCard ? 25 : 31), enabled ? 0xFF9BFF45 : 0xFF8393A3, true);
                g.fill(sx, sy, sx + switchW, sy + (compactCard ? 18 : 20),
                        enabled ? 0xFF315B39 : 0xFF29343D);
                int knobX = enabled ? sx + switchW - 14 : sx + 2;
                g.fill(knobX, sy + 3, knobX + 12, sy + (compactCard ? 15 : 17),
                        enabled ? 0xFFB8F39D : 0xFF9AA8B5);
            } else {
                String value = page == Page.SETTINGS && confirmResetIndex == actual
                        ? "CONFIRM?" : itemValue(actual);
                int maxValueWidth = Math.max(48, Math.min(96, cw / 3));
                value = fitText(value, maxValueWidth - 12);
                int valueWidth = (int)Math.ceil(font.width(value) * TEXT_SCALE);
                int chipW = Math.max(54, Math.min(maxValueWidth, valueWidth + 18));
                int chipX = cardRight - chipW - 11;
                g.fill(chipX, y + 25, cardRight - 11, y + 49,
                        page == Page.SETTINGS && confirmResetIndex == actual
                                ? 0xFF67452A : 0xFF1B2922);
                smallText(g, value, chipX + (chipW - valueWidth) / 2, y + 32,
                        page == Page.SETTINGS && confirmResetIndex == actual
                                ? 0xFFFFD18A : 0xFFB8C7D5, true);
            }
        }

        // Footer and discreet scroll affordance; there is no visible scrollbar.
        if (!compactHeight()) {
            int footerY = top + panelH - 30;
            g.fill(cx, footerY - 7, cr, footerY - 6, 0xFF202B34);
            smallText(g, page.name() + "  /  CORE CLIENT", cx, footerY + 5, 0xFF77847C, false);
            String footer = maxScroll() > 0 ? "SCROLL TO BROWSE  ·  ESC TO CLOSE" : "ESC TO CLOSE  ·  AUTO-SAVE";
            int fw = (int)Math.ceil(font.width(footer) * TEXT_SCALE);
            if (cr - cx > fw + 12) smallText(g, footer, cr - fw, footerY + 5, 0xFF77847C, false);
        }
        super.extractRenderState(g, mx, my, delta);
    }

    @Override public boolean isPauseScreen() { return false; }
}
