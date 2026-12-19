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
        g.fill(0,0,width,height,0xB9000000);
        g.fill(12,12,width-12,height-12,0xF20D1724);
        g.fill(12,12,width-12,15,0xFF9BFF45);
        smallText(g,"CORE CLIENT  /  HUD EDITOR",28,29,0xFF9BFF45,true);
        smallText(g,"SELECT + DRAG  /  DROP TO SAVE  /  ESC TO RETURN",28,47,0xFF9EADBD,false);
        g.fill(28,64,width-28,65,0xFF263747);
        int i=0;
        for(var entry:labels.entrySet()) {
            int[] p=position(entry.getKey(),i++);
            int w=moduleWidth(entry.getKey(),entry.getValue());
            boolean active=entry.getKey().equals(selected);
            g.fill(p[0],p[1],p[0]+w,p[1]+moduleHeight(entry.getKey()),active?0xFF315B37:0xD90A1020);
            g.fill(p[0],p[1],p[0]+3,p[1]+moduleHeight(entry.getKey()),0xFF9BFF45);
            if(entry.getKey().equals("fpsGraph")) {
                g.fill(p[0]+8,p[1]+8,p[0]+116,p[1]+24,0xFF172635);
                for(int bar=0;bar<12;bar++) { int bh=3+(bar*7%13); g.fill(p[0]+10+bar*8,p[1]+23-bh,p[0]+15+bar*8,p[1]+23,0xFF9BFF45); }
            } else smallText(g,entry.getValue(),p[0]+10,p[1]+4,0xFFF1F5F9,true);
        }
        smallText(g,"ESC  ·  BACK TO CLIENT",28,height-28,0xFF9BFF45,true);
        super.extractRenderState(g,mx,my,delta);
    }
    @Override public boolean isPauseScreen() { return false; }
}
