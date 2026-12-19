package dev.zunox.clientcore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.LinkedHashMap;
import java.util.Map;

public final class HudEditorScreen extends Screen {
    private static final float TEXT_SCALE = 0.88f;

    private void smallText(GuiGraphicsExtractor g,String value,int x,int y,int color,boolean shadow) {
        g.pose().pushMatrix();
        g.pose().translate(x,y);
        g.pose().scale(TEXT_SCALE,TEXT_SCALE);
        g.text(font,value,0,0,color,shadow);
        g.pose().popMatrix();
    }

    private final Map<String,String> labels = new LinkedHashMap<>();
    private String selected;
    private int dragOffsetX, dragOffsetY;

    public HudEditorScreen() {
        super(Component.literal("Core Client HUD Editor"));
        labels.put("fps","FPS");
        labels.put("fpsGraph","FPS Graph");
        labels.put("coords","Coordinates");
        labels.put("biome","Biome");
        labels.put("armor","Armor");
        labels.put("cps","CPS");
        labels.put("direction","Direction");
        labels.put("clock","World Clock");
        labels.put("memory","Memory Usage");
        labels.put("session","Session Timer");
        labels.put("ping","Ping");
        labels.put("durability","Durability");
        labels.put("effects","Potion Effects");
        labels.put("speed","Speed");
        labels.put("sprint","Sprint");
        labels.put("sneak","Sneak");
        labels.put("dimension","Dimension");
        labels.put("light","Light Level");
        labels.put("keys","Keystrokes");
    }

    private int[] position(String id, int index) {
        int sw=Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int sh=Minecraft.getInstance().getWindow().getGuiScaledHeight();
        double x=ClientCore.CONFIG.hudX.getOrDefault(id, defaultX(index));
        double y=ClientCore.CONFIG.hudY.getOrDefault(id, defaultY(index));
        int moduleW=moduleWidth(id,labels.get(id));
        int safeX=Math.max(4,Math.min(Math.max(4,sw-moduleW-4),(int)(x*sw)));
        int safeY=Math.max(4,Math.min(Math.max(4,sh-moduleHeight(id)-4),(int)(y*sh)));
        return new int[]{safeX,safeY};
    }
    private double defaultX(int i) { return (i%2==1)?0.78:0.02; }
    private double defaultY(int i) { return 0.04+(i/2)*0.095; }
    private int moduleWidth(String id,String label) {
        if(id.equals("keys"))return 96;
        if(id.equals("fpsGraph"))return 124;
        return Math.max(60,(int)Math.ceil(font.width(label)*TEXT_SCALE)+14);
    }

    private int moduleHeight(String id) { return id.equals("keys") ? 38 : id.equals("fpsGraph") ? 30 : 17; }

    private boolean enabled(String id) {
        if (!ClientCore.CONFIG.hudEnabled) return false;
        return switch (id) {
            case "fps" -> ClientCore.CONFIG.showFps;
            case "fpsGraph" -> ClientCore.CONFIG.showFpsGraph;
            case "coords" -> ClientCore.CONFIG.showCoords;
            case "biome" -> ClientCore.CONFIG.showBiome;
            case "armor" -> ClientCore.CONFIG.showArmor;
            case "cps" -> ClientCore.CONFIG.showCps;
            case "direction" -> ClientCore.CONFIG.showDirection;
            case "clock" -> ClientCore.CONFIG.showClock;
            case "memory" -> ClientCore.CONFIG.showMemory;
            case "session" -> ClientCore.CONFIG.showSessionTime;
            case "ping" -> ClientCore.CONFIG.showPing;
            case "durability" -> ClientCore.CONFIG.showDurability;
            case "effects" -> ClientCore.CONFIG.showEffects;
            case "speed" -> ClientCore.CONFIG.showSpeed;
            case "sprint" -> ClientCore.CONFIG.showSprint;
            case "sneak" -> ClientCore.CONFIG.showSneak;
            case "dimension" -> ClientCore.CONFIG.showDimension;
            case "light" -> ClientCore.CONFIG.showLight;
            case "keys" -> ClientCore.CONFIG.showKeystrokes;
            default -> false;
        };
    }

    private void move(String id,double x,double y) {
        int sw=Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int sh=Minecraft.getInstance().getWindow().getGuiScaledHeight();
        int maxX=Math.max(4,sw-moduleWidth(id,labels.get(id))-4);
        int maxY=Math.max(4,sh-moduleHeight(id)-4);
        double safeX=Math.max(4,Math.min(maxX,x));
        double safeY=Math.max(4,Math.min(maxY,y));
        ClientCore.CONFIG.hudX.put(id,safeX/sw);
        ClientCore.CONFIG.hudY.put(id,safeY/sh);
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        // SDL in Minecraft 26.3 reports the left mouse button as 1.
        if(event.button()!=1) return super.mouseClicked(event,doubleClick);
        int i=0;
        for(var entry:labels.entrySet()) {
            int[] p=position(entry.getKey(),i++);
            int w=moduleWidth(entry.getKey(),entry.getValue());
            if(event.x()>=p[0]&&event.x()<=p[0]+w&&event.y()>=p[1]&&event.y()<=p[1]+moduleHeight(entry.getKey())) {
                selected=entry.getKey();
                dragOffsetX=(int)event.x()-p[0];
                dragOffsetY=(int)event.y()-p[1];
                return true;
            }
        }
        return super.mouseClicked(event,doubleClick);
    }

    @Override public boolean mouseDragged(MouseButtonEvent event,double dragX,double dragY) {
        if(selected!=null) {
            int index=0;
            for(String id:labels.keySet()) { if(id.equals(selected)) break; index++; }
            int[] current=position(selected,index);
            move(selected,current[0]+(int)Math.round(dragX),current[1]+(int)Math.round(dragY));
            return true;
        }
        return super.mouseDragged(event,dragX,dragY);
    }

    @Override public boolean mouseReleased(MouseButtonEvent event) {
        if(event.button()==1) {
            if(selected!=null) ClientCore.CONFIG.save();
            selected=null;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override public void onClose() { Minecraft.getInstance().gui.setScreen(new ControlScreen()); }

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        g.fill(0,0,width,height,0xE9060B13);
        // Subtle alignment grid for precise placement.
        for (int x = 20; x < width; x += 40)
            g.fill(x, 0, x + 1, height, 0x182B4254);
        for (int y = 20; y < height; y += 40)
            g.fill(0, y, width, y + 1, 0x182B4254);

        // Compact floating toolbar; draggable previews are rendered above it.
        g.fill(12,12,width-12,62,0xF20D1724);
        g.fill(12,12,width-12,14,0xFF9BFF45);
        g.fill(24,25,52,53,0xFF1B3028);
        g.fill(24,25,52,28,0xFF9BFF45);
        smallText(g,"C",34,34,0xFF9BFF45,true);
        smallText(g,"CORE CLIENT  /  HUD EDITOR",64,25,0xFFF1F5F9,true);
        smallText(g,"DRAG TO MOVE  ·  RELEASE TO SAVE  ·  ESC TO RETURN",64,42,0xFF8296AA,false);

        String status = selected == null ? "SELECT A MODULE" : "MOVING  /  " + labels.get(selected).toUpperCase(java.util.Locale.ROOT);
        int statusWidth = (int)Math.ceil(font.width(status)*TEXT_SCALE);
        smallText(g,fit(status,Math.max(60,width-112)),Math.max(64,width-statusWidth-28),34,
                selected == null ? 0xFF8FA2B5 : 0xFF9BFF45,true);

        // Soft safe-area frame.
        g.fill(8,72,width-8,73,0x553B5265);
        g.fill(8,height-8,width-8,height-7,0x553B5265);
        g.fill(8,72,9,height-8,0x553B5265);
        g.fill(width-9,72,width-8,height-8,0x553B5265);

        String footer="HUD ELEMENTS  /  " + labels.size() + "  ·  POSITIONS SAVE AUTOMATICALLY";
        int footerWidth=(int)Math.ceil(font.width(footer)*TEXT_SCALE);
        g.fill(12,height-34,width-12,height-12,0xF20D1724);
        smallText(g,fit(footer,Math.max(80,width-48)),Math.max(24,(width-footerWidth)/2),
                height-25,0xFF8195A8,false);

        int i=0;
        for(var entry:labels.entrySet()) {
            String id=entry.getKey();
            int[] p=position(id,i++);
            int w=moduleWidth(id,entry.getValue());
            int h=moduleHeight(id);
            boolean active=id.equals(selected);
            boolean over=mx>=p[0]&&mx<=p[0]+w&&my>=p[1]&&my<=p[1]+h;
            boolean shown=enabled(id);
            int base=active?0xE8335B3C:shown?0xD9162735:0xA90A111B;
            g.fill(p[0]-1,p[1]-1,p[0]+w+1,p[1]+h+1,
                    active?0xFF9BFF45:over?0xFF607D91:0xFF26394A);
            g.fill(p[0],p[1],p[0]+w,p[1]+h,base);
            g.fill(p[0],p[1],p[0]+3,p[1]+h,
                    active||shown?0xFF9BFF45:0xFF526476);

            if(id.equals("fpsGraph")) {
                g.fill(p[0]+8,p[1]+7,p[0]+116,p[1]+24,0xFF172635);
                for(int bar=0;bar<12;bar++) {
                    int bh=3+(bar*7%13);
                    g.fill(p[0]+10+bar*8,p[1]+23-bh,p[0]+15+bar*8,p[1]+23,
                            shown?0xFF9BFF45:0xFF566574);
                }
            } else {
                smallText(g,entry.getValue(),p[0]+10,p[1]+4,
                        shown?0xFFF1F5F9:0xFF8090A0,true);
            }
            String flag=shown?"ON":"OFF";
            int fw=(int)Math.ceil(font.width(flag)*TEXT_SCALE);
            smallText(g,flag,p[0]+w-fw-7,p[1]+4,
                    shown?0xFF9BFF45:0xFF718091,true);
        }

        super.extractRenderState(g,mx,my,delta);
    }

    private String fit(String value,int maxWidth) {
        String result=value;
        while(!result.isEmpty()&&font.width(result)*TEXT_SCALE>maxWidth)
            result=result.substring(0,result.length()-1);
        if(!result.equals(value)&&result.length()>1)
            result=result.substring(0,result.length()-1)+"…";
        return result;
    }
    @Override public boolean isPauseScreen() { return false; }
}
