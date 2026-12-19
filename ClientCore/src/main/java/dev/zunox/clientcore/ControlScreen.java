package dev.zunox.clientcore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class ControlScreen extends Screen {
 public ControlScreen(){super(Component.literal("ClientCore"));}
 @Override protected void init(){
  int x=width/2-145,y=height/2-65;
  addRenderableWidget(toggle("HUD",()->ClientCore.CONFIG.hudEnabled,v->ClientCore.CONFIG.hudEnabled=v,x,y));
  addRenderableWidget(toggle("FPS",()->ClientCore.CONFIG.showFps,v->ClientCore.CONFIG.showFps=v,x,y+27));
  addRenderableWidget(toggle("Coordinates",()->ClientCore.CONFIG.showCoords,v->ClientCore.CONFIG.showCoords=v,x,y+54));
  addRenderableWidget(toggle("Biome",()->ClientCore.CONFIG.showBiome,v->ClientCore.CONFIG.showBiome=v,x+155,y));
  addRenderableWidget(toggle("Armor",()->ClientCore.CONFIG.showArmor,v->ClientCore.CONFIG.showArmor=v,x+155,y+27));
  addRenderableWidget(Button.builder(Component.literal("Waypoints ("+ClientCore.CONFIG.waypoints.size()+")"),b->Minecraft.getInstance().gui.setScreen(new WaypointScreen())).bounds(x+155,y+54,135,20).build());
  addRenderableWidget(Button.builder(Component.literal("Inventory overview"),b->Minecraft.getInstance().gui.setScreen(new InventoryScreen())).bounds(x,y+81,290,20).build());
  addRenderableWidget(Button.builder(Component.literal("Close"),b->onClose()).bounds(x,y+108,290,20).build());
 }
 private Button toggle(String name,java.util.function.Supplier<Boolean> get,java.util.function.Consumer<Boolean> set,int x,int y){
  return Button.builder(label(name,get.get()),b->{set.accept(!get.get());ClientCore.CONFIG.save();b.setMessage(label(name,get.get()));}).bounds(x,y,135,20).build();
 }
 private Component label(String n,boolean v){return Component.literal(n+": "+(v?"ON":"OFF"));}
 @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta){
  int x=width/2-158,y=height/2-108;
  g.fill(x,y,x+316,y+225,0xF20B1425);g.fill(x+1,y+1,x+315,y+3,0xFF8CFFB2);
  g.text(font,"CLIENTCORE",x+14,y+12,0xFF8CFFB2,true);
  g.text(font,"CONTROL CENTER  /  LOCAL SETTINGS",x+14,y+28,0xFFB7C2D5,true);
  super.extractRenderState(g,mx,my,delta);
 }
 @Override public boolean isPauseScreen(){return false;}
}
