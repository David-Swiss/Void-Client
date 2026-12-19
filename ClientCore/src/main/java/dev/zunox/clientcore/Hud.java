package dev.zunox.clientcore;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import java.util.Locale;

public final class Hud {
 private Hud(){}
 public static void render(DrawContext ctx){
  MinecraftClient c=MinecraftClient.getInstance();
  if(ClientCore.CONFIG==null||!ClientCore.CONFIG.hudEnabled||c.player==null||c.world==null)return;
  var cfg=ClientCore.CONFIG;int rows=(cfg.showFps?1:0)+(cfg.showCoords?1:0)+(cfg.showBiome?1:0)+(cfg.showArmor?1:0);
  if(rows==0)return;int x=9,y=9;ctx.fill(5,5,190,13+rows*12,0x990A1020);
  if(cfg.showFps){line(ctx,c,"FPS  "+c.getCurrentFps(),x,y,0xFF8CFFB2);y+=12;}
  if(cfg.showCoords){line(ctx,c,String.format(Locale.ROOT,"XYZ  %.1f %.1f %.1f",c.player.getX(),c.player.getY(),c.player.getZ()),x,y,0xFFE8EDF5);y+=12;}
  if(cfg.showBiome){String b=c.world.getBiome(c.player.getBlockPos()).getKey().map(k->k.getValue().getPath()).orElse("unknown");line(ctx,c,"BIOME  "+b,x,y,0xFFE8EDF5);y+=12;}
  if(cfg.showArmor)line(ctx,c,"ARMOR  "+c.player.getArmor(),x,y,0xFFE8EDF5);
 }
 private static void line(DrawContext ctx,MinecraftClient c,String s,int x,int y,int color){ctx.drawTextWithShadow(c.textRenderer,Text.literal(s),x,y,color);}
}
