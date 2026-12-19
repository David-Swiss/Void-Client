package dev.zunox.clientcore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.util.Locale;

public final class Hud {
 private Hud(){}
 public static void render(GuiGraphicsExtractor g,net.minecraft.client.DeltaTracker delta){
  Minecraft c=Minecraft.getInstance();
  if(ClientCore.CONFIG==null||c.player==null||c.level==null||c.gui.hud.isHidden())return;
  var cfg=ClientCore.CONFIG;
  boolean enabled=cfg.hudEnabled;
  int rows=enabled?((cfg.showFps?1:0)+(cfg.showCoords?1:0)+(cfg.showBiome?1:0)+(cfg.showArmor?1:0)+(cfg.showCps?1:0)+(cfg.showKeystrokes?4:0)+(cfg.showDirection?1:0)+(cfg.showClock?1:0)):0;
  if(rows>0){
   int x=7,y=7;
   int panelWidth=0;
   if(cfg.showFps)panelWidth=Math.max(panelWidth,c.font.width("FPS "+c.getFps()));
   if(cfg.showCoords)panelWidth=Math.max(panelWidth,c.font.width(String.format(Locale.ROOT,"XYZ %.0f %.0f %.0f",c.player.getX(),c.player.getY(),c.player.getZ())));
   if(cfg.showBiome)panelWidth=Math.max(panelWidth,c.font.width("BIO "+biomeName(c)));
   if(cfg.showArmor)panelWidth=Math.max(panelWidth,c.font.width("ARM "+c.player.getArmorValue()));
   if(cfg.showCps)panelWidth=Math.max(panelWidth,c.font.width("CPS  L "+ClientCore.leftCps+"  R "+ClientCore.rightCps));
   if(cfg.showDirection)panelWidth=Math.max(panelWidth,c.font.width("DIR "+c.player.getDirection().getName().toUpperCase(Locale.ROOT)));
   if(cfg.showClock)panelWidth=Math.max(panelWidth,c.font.width("TIME  00:00"));
   if(cfg.showKeystrokes)panelWidth=Math.max(panelWidth,92);
   g.fill(4,4,11+panelWidth,9+rows*10,0xA80A1020);
   if(cfg.showFps){line(g,c,"FPS "+c.getFps(),x,y,0xFF9BFF45);y+=10;}
   if(cfg.showCoords){line(g,c,String.format(Locale.ROOT,"XYZ %.0f %.0f %.0f",c.player.getX(),c.player.getY(),c.player.getZ()),x,y,0xFFE8EDF5);y+=10;}
   if(cfg.showBiome){line(g,c,"BIO "+biomeName(c),x,y,0xFFE8EDF5);y+=10;}
   if(cfg.showArmor){line(g,c,"ARM "+c.player.getArmorValue(),x,y,0xFFE8EDF5);y+=10;}
   if(cfg.showCps){line(g,c,"CPS  L "+ClientCore.leftCps+"  R "+ClientCore.rightCps,x,y,0xFFE8EDF5);y+=10;}
   if(cfg.showKeystrokes){drawKeys(g,c,x,y);y+=42;}
   if(cfg.showDirection){line(g,c,"DIR "+c.player.getDirection().getName().toUpperCase(Locale.ROOT),x,y,0xFFE8EDF5);y+=10;}
   if(cfg.showClock){long ticks=Math.floorMod(c.level.getGameTime(),24000L);long clock=Math.floorMod(ticks+6000L,24000L);long hours=clock/1000L;long minutes=(clock%1000L)*60L/1000L;line(g,c,String.format(Locale.ROOT,"TIME  %02d:%02d",hours,minutes),x,y,0xFFE8EDF5);}
  }
  if(cfg.customCrosshair&&c.options.getCameraType().isFirstPerson()){
   int cx=c.getWindow().getGuiScaledWidth()/2,cy=c.getWindow().getGuiScaledHeight()/2;
   g.fill(cx-7,cy,cx-3,cy+1,0xFF9BFF45);g.fill(cx+4,cy,cx+8,cy+1,0xFF9BFF45);
   g.fill(cx,cy-7,cx+1,cy-3,0xFF9BFF45);g.fill(cx,cy+4,cx+1,cy+8,0xFF9BFF45);
  }
 }
 private static String biomeName(Minecraft c){return c.level.getBiome(c.player.blockPosition()).unwrapKey().map(k->{String s=k.toString();int separator=s.lastIndexOf(" / ");if(separator>=0)s=s.substring(separator+3);if(s.endsWith("]"))s=s.substring(0,s.length()-1);int namespace=s.indexOf(':');if(namespace>=0)s=s.substring(namespace+1);return s.replace("_"," ");}).orElse("unknown");}
 private static void drawKeys(GuiGraphicsExtractor g,Minecraft c,int x,int y){
  var o=c.options;
  key(g,c,x+22,y,24,18,keyLabel(o.keyUp),o.keyUp.isDown());
  key(g,c,x,y+20,24,18,keyLabel(o.keyLeft),o.keyLeft.isDown());
  key(g,c,x+22,y+20,24,18,keyLabel(o.keyDown),o.keyDown.isDown());
  key(g,c,x+44,y+20,24,18,keyLabel(o.keyRight),o.keyRight.isDown());
  key(g,c,x,y+40,68,16,"SPACE",o.keyJump.isDown());
  key(g,c,x+72,y,34,18,"LMB",c.mouseHandler.isLeftPressed());
  key(g,c,x+108,y,34,18,"RMB",c.mouseHandler.isRightPressed());
  g.text(c.font,""+ClientCore.leftCps+" | "+ClientCore.rightCps,x+82,y+23,0xFFB8C4D2,false);
 }
 private static void key(GuiGraphicsExtractor g,Minecraft c,int x,int y,int w,int h,String label,boolean down){
  int bg=down?0xFF9BFF45:0xD91B2634;
  int fg=down?0xFF07100A:0xFFF0F4F8;
  g.fill(x,y,x+w,y+h,0xFF05090F);
  g.fill(x+1,y+1,x+w-1,y+h-1,bg);
  int tx=x+(w-c.font.width(label))/2;
  g.text(c.font,label,tx,y+(h-8)/2,fg,true);
 }
 private static String keyLabel(net.minecraft.client.KeyMapping key){return key.getTranslatedKeyMessage().getString().toUpperCase(Locale.ROOT);}
 private static void line(GuiGraphicsExtractor g,Minecraft c,String s,int x,int y,int color){g.text(c.font,s,x,y,color,true);}
}
