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
  int rows=enabled?((cfg.showFps?1:0)+(cfg.showCoords?1:0)+(cfg.showBiome?1:0)+(cfg.showArmor?1:0)+(cfg.showCps?1:0)+(cfg.showKeystrokes?1:0)+(cfg.showDirection?1:0)+(cfg.showClock?1:0)):0;
  if(rows>0){
   int x=7,y=7;
   int panelWidth=0;
   if(cfg.showFps)panelWidth=Math.max(panelWidth,c.font.width("FPS "+c.getFps()));
   if(cfg.showCoords)panelWidth=Math.max(panelWidth,c.font.width(String.format(Locale.ROOT,"XYZ %.0f %.0f %.0f",c.player.getX(),c.player.getY(),c.player.getZ())));
   if(cfg.showBiome){String biome=biomeName(c);panelWidth=Math.max(panelWidth,c.font.width("BIO "+biome));}
   if(cfg.showArmor)panelWidth=Math.max(panelWidth,c.font.width("ARM "+c.player.getArmorValue()));
   if(cfg.showCps)panelWidth=Math.max(panelWidth,c.font.width("CPS  L "+ClientCore.leftCps+"  R "+ClientCore.rightCps));
   if(cfg.showKeystrokes)panelWidth=Math.max(panelWidth,c.font.width("KEYS "+keyLabel(c.options.keyUp)+" "+keyLabel(c.options.keyLeft)+" "+keyLabel(c.options.keyDown)+" "+keyLabel(c.options.keyRight)+" "+keyLabel(c.options.keyJump)));
   if(cfg.showDirection)panelWidth=Math.max(panelWidth,c.font.width("DIR "+c.player.getDirection().getName().toUpperCase(Locale.ROOT)));
   if(cfg.showClock)panelWidth=Math.max(panelWidth,c.font.width("TIME  00:00"));
   g.fill(4,4,11+panelWidth,9+rows*10,0xA80A1020);
   if(cfg.showFps){line(g,c,"FPS "+c.getFps(),x,y,0xFF9BFF45);y+=10;}
   if(cfg.showCoords){line(g,c,String.format(Locale.ROOT,"XYZ %.0f %.0f %.0f",c.player.getX(),c.player.getY(),c.player.getZ()),x,y,0xFFE8EDF5);y+=10;}
   if(cfg.showBiome){String b=biomeName(c);line(g,c,"BIO "+b,x,y,0xFFE8EDF5);y+=10;}
   if(cfg.showArmor){line(g,c,"ARM "+c.player.getArmorValue(),x,y,0xFFE8EDF5);y+=10;}
   if(cfg.showCps){line(g,c,"CPS L"+ClientCore.leftCps+" R"+ClientCore.rightCps,x,y,0xFFE8EDF5);y+=10;}
   if(cfg.showKeystrokes){drawKeys(g,c,x,y);y+=10;}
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
 private static String keyLabel(net.minecraft.client.KeyMapping key){return key.getTranslatedKeyMessage().getString();}
 private static void drawKeys(GuiGraphicsExtractor g,Minecraft c,int x,int y){
  var o=c.options;
  String s="KEYS  "+(o.keyUp.isDown()?"["+keyLabel(o.keyUp)+"]":keyLabel(o.keyUp))+" "+
   (o.keyLeft.isDown()?"["+keyLabel(o.keyLeft)+"]":keyLabel(o.keyLeft))+" "+
   (o.keyDown.isDown()?"["+keyLabel(o.keyDown)+"]":keyLabel(o.keyDown))+" "+
   (o.keyRight.isDown()?"["+keyLabel(o.keyRight)+"]":keyLabel(o.keyRight))+" "+
   (o.keyJump.isDown()?"["+keyLabel(o.keyJump)+"]":keyLabel(o.keyJump));
  line(g,c,s,x,y,0xFF9BFF45);
 }
 private static void line(GuiGraphicsExtractor g,Minecraft c,String s,int x,int y,int color){g.text(c.font,s,x,y,color,true);}
}
