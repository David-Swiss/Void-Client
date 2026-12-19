package dev.zunox.clientcore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import java.util.Locale;

public final class Hud {
 private Hud(){}
 public static void render(GuiGraphicsExtractor g, net.minecraft.client.DeltaTracker delta){
  Minecraft c=Minecraft.getInstance();
  if(ClientCore.CONFIG==null||!ClientCore.CONFIG.hudEnabled||c.player==null||c.level==null||c.gui.hud.isHidden())return;
  var cfg=ClientCore.CONFIG;int rows=(cfg.showFps?1:0)+(cfg.showCoords?1:0)+(cfg.showBiome?1:0)+(cfg.showArmor?1:0);
  if(rows==0)return;int x=9,y=9;g.fill(5,5,195,13+rows*12,0x990A1020);
  if(cfg.showFps){line(g,c,"FPS  "+c.getFps(),x,y,0xFF8CFFB2);y+=12;}
  if(cfg.showCoords){line(g,c,String.format(Locale.ROOT,"XYZ  %.1f %.1f %.1f",c.player.getX(),c.player.getY(),c.player.getZ()),x,y,0xFFE8EDF5);y+=12;}
  if(cfg.showBiome){String b=c.level.getBiome(c.player.blockPosition()).unwrapKey().map(k->k.location().getPath()).orElse("unknown");line(g,c,"BIOME  "+b,x,y,0xFFE8EDF5);y+=12;}
  if(cfg.showArmor)line(g,c,"ARMOR  "+c.player.getArmorValue(),x,y,0xFFE8EDF5);
 }
 private static void line(GuiGraphicsExtractor g,Minecraft c,String s,int x,int y,int color){g.text(c.font,s,x,y,color,true);}
}
