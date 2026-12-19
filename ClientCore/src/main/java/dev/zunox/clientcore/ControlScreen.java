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
    private static final float TEXT_SCALE = 0.82f;
    private static final int ROW_H = 112, GAP = 12;

    public ControlScreen() { super(Component.literal("Core Client")); }

    @Override protected void init() {
        panelW = Math.max(280, Math.min(width - 24, 980));
        panelH = Math.max(190, Math.min(height - 24, 640));
        left = (width - panelW) / 2;
        top = (height - panelH) / 2;
        scroll = 0;
    }

    private int contentTop() { return top + 140; }
    private int contentLeft() { return left + Math.max(112, Math.min(166, panelW < 520 ? 116 : panelW / 4)); }
    private int contentRight() { return left + panelW - 34; }
    private int contentBottom() { return top + panelH - 58; }
    private int columns() { return contentRight()-contentLeft() >= 720 ? 3 : contentRight()-contentLeft() >= 440 ? 2 : 1; }
    private int cellW() { return (contentRight() - contentLeft() - (columns() - 1) * 12) / columns(); }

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
            String name=itemName(i).toLowerCase(java.util.Locale.ROOT);
            String pageName=page.name().toLowerCase(java.util.Locale.ROOT);
            if(q.isEmpty() || name.contains(q) || pageName.contains(q) || (page==Page.HUD && "module".contains(q))) found.add(i);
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
        double mx=event.x(), my=event.y();
        // Minecraft 26.3 uses SDL mouse-button IDs: left click is 1 (not GLFW's old 0).
        if(event.button() != 1) return super.mouseClicked(event,doubleClick);
        if(mx>=left+panelW-34 && mx<=left+panelW-10 && my>=top+9 && my<=top+33) { onClose(); return true; }
        // Header navigation is only shown on wide layouts to avoid collisions on small screens.
        if(panelW>=650 && my>=top+9 && my<=top+36) {
            int navX=left+300;
            if(mx>=navX && mx<=navX+78) { page=Page.HUD; scroll=0; waitingForKey=null; search=""; searchFocused=false; return true; }
            if(mx>=navX+88 && mx<=navX+176) { page=Page.SETTINGS; scroll=0; waitingForKey=null; search=""; searchFocused=false; return true; }
            if(mx>=navX+186 && mx<=navX+286) { minecraft.gui.setScreen(new WaypointScreen()); return true; }
        }
        Page[] pages=Page.values();
        for(int i=0;i<pages.length;i++) {
            int x=left+10, y=top+54+i*35, w=Math.max(100,contentLeft()-left-20), h=30;
            if(mx>=x && mx<=x+w && my>=y && my<=y+h) {
                if(page!=pages[i]) { page=pages[i]; scroll=0; waitingForKey=null; }
                return true;
            }
        }
        if(mx>=contentLeft() && mx<=contentRight() && my>=top+82 && my<=top+112) { searchFocused=true; return true; }
        searchFocused=false;
        if(mx>=contentLeft() && mx<=contentRight() && my>=contentTop() && my<=contentBottom()) {
            int colW=cellW(), cols=columns(), gap=12;
            int relativeX=(int)mx-contentLeft()-3;
            int stride=colW+gap;
            int col=relativeX/stride;
            if(relativeX<0 || col<0 || col>=cols || relativeX%stride>=colW-6) return true;
            int row=(int)((my-contentTop()+scroll)/(ROW_H+GAP));
            int visibleIndex=row*cols+col;
            if(visibleIndex>=0 && visibleIndex<count()) { activate(visibleItems().get(visibleIndex)); return true; }
        }
        return super.mouseClicked(event,doubleClick);
    }

    @Override public boolean mouseScrolled(double mx,double my,double horizontal,double vertical) {
        // Let the content scroll while the pointer is anywhere inside the control panel.
        if(mx>=left+10 && mx<=left+panelW-10 && my>=top+48 && my<=top+panelH-10) {
            int rows=(count()+columns()-1)/columns();
            int total=rows*(ROW_H+GAP);
            int max=Math.max(0,total-(contentBottom()-contentTop()));
            scroll=Math.max(0,Math.min(max,scroll-(int)Math.round(vertical*38.0)));
            return true;
        }
        return super.mouseScrolled(mx,my,horizontal,vertical);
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

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        g.fill(0,0,width,height,0xB9000000);
        g.fill(left-1,top-1,left+panelW+1,top+panelH+1,0xFF080E17);
        g.fill(left,top,left+panelW,top+panelH,0xF20D1724);
        g.fill(left,top+panelH-38,left+panelW,top+panelH,0xFF101923);
        g.fill(left,top+panelH-39,left+panelW,top+panelH-38,0xFF2B3B49);
        g.fill(left,top,left+panelW,top+3,0xFF9BFF45);
        g.fill(left,top+4,left+panelW,top+46,0xFF101B29);
        g.fill(left+1,top+46,left+panelW-1,top+47,0xFF263747);
        g.fill(left+16,top+12,left+39,top+35,0xFF263D32);
        g.fill(left+16,top+12,left+39,top+14,0xFF9BFF45);
        smallText(g,"C",left+23,top+18,0xFF9BFF45,true);
        smallText(g,"CORE CLIENT",left+49,top+12,0xFFF0F5FA,true);
        smallText(g,"CLIENT CONTROL CENTER  /  FABRIC 26.3",left+49,top+27,0xFF8295A8,false);
        if(panelW>=650) {
            String[] nav={"MODS","SETTINGS","WAYPOINTS"};
            int[] nx={left+300,left+388,left+486};
            int[] nw={78,88,100};
            for(int i=0;i<3;i++) {
                boolean active=(i==0&&(page==Page.HUD||page==Page.VISUAL||page==Page.PERFORMANCE||page==Page.KEYBINDS||page==Page.LAYOUT))
                    ||(i==1&&page==Page.SETTINGS);
                g.fill(nx[i],top+10,nx[i]+nw[i],top+34,active?0xFF263D32:0xFF182534);
                if(active) g.fill(nx[i],top+10,nx[i]+nw[i],top+12,0xFF9BFF45);
                int tw=(int)Math.ceil(font.width(nav[i])*TEXT_SCALE);
                smallText(g,nav[i],nx[i]+(nw[i]-tw)/2,top+18,active?0xFFEAF5E9:0xFF9EADBD,true);
            }
        }
        g.fill(left+panelW-158,top+13,left+panelW-48,top+34,0xFF172B25);
        g.fill(left+panelW-151,top+20,left+panelW-145,top+26,0xFF9BFF45);
        smallText(g,"CORE ONLINE",left+panelW-139,top+19,0xFFB9E9B5,true);
        g.fill(left+panelW-35,top+9,left+panelW-10,top+33,0xFF243344);
        smallText(g,"X",left+panelW-27,top+17,0xFFE7EDF4,true);

        g.fill(left+1,top+48,left+contentLeft()-8,top+panelH-1,0xFF0A121D);
        g.fill(contentLeft()-9,top+48,contentLeft()-8,top+panelH-1,0xFF263747);
        String[] labels={"HUD","VISUALS","PERFORMANCE","KEYBINDS","LAYOUT","SETTINGS"};
        String[] icons={"▦","◈","⚡","⌨","↗","⚙"};
        for(int i=0;i<6;i++) {
            int x=left+10, y=top+54+i*35, w=Math.min(138,contentLeft()-left-20), h=30;
            boolean active=page.ordinal()==i, hover=mx>=x&&mx<=x+w&&my>=y&&my<=y+h;
            g.fill(x,y,x+w,y+h,active?0xFF263D32:hover?0xFF203044:0x00000000);
            if(active) g.fill(x,y+5,x+3,y+h-5,0xFF9BFF45);
            smallText(g,icons[i],x+11,y+12,active?0xFF9BFF45:0xFF8194A8,true);
            smallText(g,labels[i],x+34,y+12,active?0xFFE8F5E8:0xFF9EADBD,true);
        }
        g.fill(left+12,top+panelH-55,contentLeft()-20,top+panelH-54,0xFF263747);
        smallText(g,"CORE CLIENT",left+17,top+panelH-39,0xFF9BFF45,true);
        smallText(g,"FABRIC  /  26.3",left+17,top+panelH-26,0xFF718398,false);
        String heading=page==Page.HUD?"HUD MODULES":page==Page.VISUAL?"VISUAL CUSTOMIZATION":page==Page.PERFORMANCE?"GAME PERFORMANCE":page==Page.KEYBINDS?"KEYBIND CONFIGURATION":page==Page.LAYOUT?"HUD POSITIONING":"CLIENT SETTINGS";
        smallText(g,heading,contentLeft(),top+56,0xFFF1F5F9,true);
        g.fill(contentLeft(),top+82,contentRight(),top+112,searchFocused?0xFF20372D:0xFF142333);
        g.fill(contentLeft(),top+82,contentLeft()+3,top+112,searchFocused?0xFF9BFF45:0xFF526579);
        String searchLabel=search.isEmpty()?"Search modules and settings...":search;
        smallText(g,searchLabel,contentLeft()+12,top+93,search.isEmpty()?0xFF8294A8:0xFFE8EDF5,false);
        smallText(g,count()+" ITEMS",contentRight()-58,top+62,0xFF72869A,false);
        g.fill(contentLeft(),contentTop()-7,contentRight(),contentTop()-6,0xFF2A3A49);

        int cols=columns(), cw=cellW(), rows=(count()+cols-1)/cols;
        if(count()==0) {
            String empty="NO MATCHING MODULES";
            int emptyWidth=(int)Math.ceil(font.width(empty)*TEXT_SCALE);
            smallText(g,empty,contentLeft()+(contentRight()-contentLeft()-emptyWidth)/2,
                contentTop()+30,0xFF8294A8,true);
            String hint="Try another search term";
            int hintWidth=(int)Math.ceil(font.width(hint)*TEXT_SCALE);
            smallText(g,hint,contentLeft()+(contentRight()-contentLeft()-hintWidth)/2,
                contentTop()+49,0xFF65798E,false);
        }
        for(int i=0;i<count();i++) {
            int actual=visibleItems().get(i);
            int col=i%cols,row=i/cols;
            int x=contentLeft()+col*(cw+12)+3, y=contentTop()+row*(ROW_H+GAP)-scroll;
            int cardW=cw-6;
            if(y+ROW_H<=contentTop()||y>=contentBottom()) continue;
            int clipTop=Math.max(y,contentTop()), clipBottom=Math.min(y+ROW_H,contentBottom());
            boolean hover=mx>=x&&mx<=x+cardW&&my>=y&&my<=y+ROW_H&&my>=contentTop()&&my<=contentBottom();
            boolean togglePage=page==Page.HUD||page==Page.VISUAL;
            boolean on=togglePage&&itemEnabled(actual);
            int cardBg=hover?0xFF202D39:0xFF121D29;
            g.fill(x-1,clipTop-1,x+cardW+1,clipBottom+1,0xFF304050);
            g.fill(x,clipTop,x+cardW,clipBottom,cardBg);
            g.fill(x,clipTop,x+cardW,Math.min(clipBottom,y+2),0xFF9BFF45);
            // Large centered module symbol and title, inspired by Lunar's compact module tiles.
            String symbol = switch(page) {
                case HUD -> new String[]{"◉","◌","⌨","⌖","⬡","◇","➤","◷","▤","◴","◎","⌁","♢","✚","➟","»","⌄","◈","☼","▥"}[actual];
                case VISUAL -> new String[]{"⊕","⌕","☼"}[actual];
                case PERFORMANCE -> new String[]{"▥","◷","◇","✦","⚡"}[actual];
                case KEYBINDS -> "⌨";
                case LAYOUT -> "↗";
                case SETTINGS -> "⚙";
            };
            int symbolWidth=(int)Math.ceil(font.width(symbol)*TEXT_SCALE);
            if(y+14>=contentTop()&&y+34<=contentBottom()) smallText(g,symbol,x+(cardW-symbolWidth)/2,y+15,0xFFE5ECE8,true);
            String title=fitText(itemName(actual),Math.max(40,cw-24));
            int titleWidth=(int)Math.ceil(font.width(title)*TEXT_SCALE);
            if(y+43>=contentTop()&&y+57<=contentBottom()) smallText(g,title,x+(cardW-titleWidth)/2,y+44,0xFFD5DEE7,false);
            // Separate options strip, with a small settings glyph on the right.
            int optY=y+65;
            g.fill(x+1,Math.max(clipTop,optY),x+cardW-1,Math.min(clipBottom,optY+19),0xFF25313B);
            if(optY+13>=contentTop()&&optY+13<=contentBottom()) {
                String opt="O P T I O N S";
                int optWidth=(int)Math.ceil(font.width(opt)*TEXT_SCALE);
                smallText(g,opt,x+(cardW-optWidth)/2-7,optY+6,0xFFE5EAE7,true);
                smallText(g,"⚙",x+cardW-22,optY+5,0xFFCAD2CE,true);
            }
            // Wide state strip mirrors the reference: green enabled, muted red disabled.
            int stateY=y+86;
            int stateColor=togglePage?(on?0xFF16865C:0xFF9D2949):0xFF285B83;
            g.fill(x+1,Math.max(clipTop,stateY),x+cardW-1,Math.min(clipBottom,y+ROW_H-1),stateColor);
            String state=togglePage?(on?"E N A B L E D":"D I S A B L E D"):fitText(itemValue(actual),Math.max(50,cardW-20));
            int stateWidth=(int)Math.ceil(font.width(state)*TEXT_SCALE);
            if(stateY+14>=contentTop()&&stateY+14<=contentBottom()) smallText(g,state,x+(cardW-stateWidth)/2,stateY+7,0xFFF5F7F5,true);
        }
        // The content still scrolls with the mouse wheel, but the scrollbar is intentionally hidden.
        String footerLeft=fitText(page.name()+"  /  CONFIGURATION",Math.max(60,(contentRight()-contentLeft())/2));
        smallText(g,footerLeft,contentLeft(),top+panelH-25,0xFF718398,false);
        String footerRight=fitText("ESC TO CLOSE  ·  AUTO-SAVE",Math.max(70,(contentRight()-contentLeft())/2));
        int footerRightWidth=(int)Math.ceil(font.width(footerRight)*TEXT_SCALE);
        smallText(g,footerRight,contentRight()-footerRightWidth,top+panelH-25,0xFF718398,false);
        super.extractRenderState(g,mx,my,delta);
    }

    @Override public boolean isPauseScreen() { return false; }
}
