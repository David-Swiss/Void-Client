package dev.zunox.clientcore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.util.Locale;
import com.mojang.blaze3d.platform.InputConstants;

public final class Hud {
 private Hud(){}
 public static void render(GuiGraphicsExtractor g,net.minecraft.client.DeltaTracker delta){
  Minecraft c=Minecraft.getInstance();
  if(ClientCore.CONFIG==null||c.player==null||c.level==null||c.gui.hud.isHidden())return;
  var cfg=ClientCore.CONFIG;
  int rows=(cfg.hudEnabled&&cfg.showFps?1:0)+(cfg.hudEnabled&&cfg.showCoords?1:0)+(cfg.hudEnabled&&cfg.showBiome?1:0)+(cfg.hudEnabled&&cfg.showArmor?1:0)+(cfg.hudEnabled&&cfg.showCps?1:0)+(cfg.hudEnabled&&cfg.showKeystrokes?1:0)+(cfg.hudEnabled&&cfg.showDirection?1:0)+(cfg.hudEnabled&&cfg.showClock?1:0);
  if(rows>0){int x=9,y=9;int panelWidth=215;
   if(cfg.showCoords)panelWidth=Math.max(panelWidth,c.font.width(String.format(Locale.ROOT,"XYZ  %.1f %.1f %.1f",c.player.getX(),c.player.getY(),c.player.getZ()))+14);
   if(cfg.showBiome){String biome=c.level.getBiome(c.player.blockPosition()).unwrapKey().map(k->k.toString()).orElse("unknown");panelWidth=Math.max(panelWidth,c.font.width("BIOME  "+biome)+14);}
   g.fill(5,5,5+panelWidth,13+rows*12,0xB20A1020);
   if(cfg.showFps&&cfg.hudEnabled){line(g,c,"FPS  "+c.getFps(),x,y,0xFF9BFF45);y+=12;}
   if(cfg.showCoords&&cfg.hudEnabled){line(g,c,String.format(Locale.ROOT,"XYZ  %.1f %.1f %.1f",c.player.getX(),c.player.getY(),c.player.getZ()),x,y,0xFFE8EDF5);y+=12;}
   if(cfg.showBiome&&cfg.hudEnabled){String b=c.level.getBiome(c.player.blockPosition()).unwrapKey().map(k->k.toString()).orElse("unknown");line(g,c,"BIOME  "+b,x,y,0xFFE8EDF5);y+=12;}
   if(cfg.showArmor&&cfg.hudEnabled){line(g,c,"ARMOR  "+c.player.getArmorValue(),x,y,0xFFE8EDF5);y+=12;}
   if(cfg.showCps&&cfg.hudEnabled){line(g,c,"CPS  L "+ClientCore.leftCps+"  R "+ClientCore.rightCps,x,y,0xFFE8EDF5);y+=12;}
   if(cfg.showKeystrokes&&cfg.hudEnabled){drawKeys(g,c, x,y);y+=12;}
   if(cfg.showDirection&&cfg.hudEnabled){line(g,c,"FACING  "+c.player.getDirection().getName().toUpperCase(Locale.ROOT),x,y,0xFFE8EDF5);y+=12;}
   if(cfg.showClock&&cfg.hudEnabled){line(g,c,"TIME  "+(c.level.getGameTime()%24000L),x,y,0xFFE8EDF5);}
  }
  if(cfg.customCrosshair&&c.options.getCameraType().isFirstPerson()&&!c.gui.hud.isHidden()){
   int cx=c.getWindow().getGuiScaledWidth()/2,cy=c.getWindow().getGuiScaledHeight()/2;
   g.fill(cx-7,cy,cx-3,cy+1,0xFF9BFF45);g.fill(cx+4,cy,cx+8,cy+1,0xFF9BFF45);
   g.fill(cx,cy-7,cx+1,cy-3,0xFF9BFF45);g.fill(cx,cy+4,cx+1,cy+8,0xFF9BFF45);
  }
 }
 private static void drawKeys(GuiGraphicsExtractor g,Minecraft c,int x,int y){
  boolean a=InputConstants.isKeyDown(InputConstants.KEY_A);
  boolean s=InputConstants.isKeyDown(InputConstants.KEY_S);
  boolean d=InputConstants.isKeyDown(InputConstants.KEY_D);
  boolean forward=InputConstants.isKeyDown(InputConstants.KEY_W);
  boolean jump=InputConstants.isKeyDown(InputConstants.KEY_SPACE);
  line(g,c,"KEYS  "+(forward?"[W]":" W ")+(a?"[A]":" A ")+(s?"[S]":" S ")+(d?"[D]":" D ")+(jump?"[SPACE]":" SPACE"),x,y,0xFF9BFF45);
 }
 private static void line(GuiGraphicsExtractor g,Minecraft c,String s,int x,int y,int color){g.text(c.font,s,x,y,color,true);}
}
