package dev.zunox.clientcore;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class ControlScreen extends Screen {
 public ControlScreen(){super(Text.literal("ClientCore"));}
 @Override protected void init(){
  int x=width/2-145,y=height/2-75;
  addDrawableChild(toggle("HUD",()->ClientCore.CONFIG.hudEnabled,v->ClientCore.CONFIG.hudEnabled=v,x,y));
  addDrawableChild(toggle("FPS",()->ClientCore.CONFIG.showFps,v->ClientCore.CONFIG.showFps=v,x,y+27));
  addDrawableChild(toggle("Coordinates",()->ClientCore.CONFIG.showCoords,v->ClientCore.CONFIG.showCoords=v,x,y+54));
  addDrawableChild(toggle("Biome",()->ClientCore.CONFIG.showBiome,v->ClientCore.CONFIG.showBiome=v,x+155,y));
  addDrawableChild(toggle("Armor",()->ClientCore.CONFIG.showArmor,v->ClientCore.CONFIG.showArmor=v,x+155,y+27));
  addDrawableChild(ButtonWidget.builder(Text.literal("Waypoints ("+ClientCore.CONFIG.waypoints.size()+")"),b->client.setScreen(new WaypointScreen())).dimensions(x+155,y+54,135,20).build());
  addDrawableChild(ButtonWidget.builder(Text.literal("Inventory search"),b->client.setScreen(new InventoryScreen())).dimensions(x,y+81,290,20).build());
  addDrawableChild(ButtonWidget.builder(Text.literal("Close"),b->close()).dimensions(x,y+108,290,20).build());
 }
 private ButtonWidget toggle(String name,java.util.function.Supplier<Boolean> get,java.util.function.Consumer<Boolean> set,int x,int y){
  return ButtonWidget.builder(label(name,get.get()),b->{set.accept(!get.get());ClientCore.CONFIG.save();b.setMessage(label(name,get.get()));}).dimensions(x,y,135,20).build();
 }
 private Text label(String n,boolean v){return Text.literal(n+": "+(v?"ON":"OFF"));}
 @Override public void render(DrawContext ctx,int mx,int my,float d){
  renderBackground(ctx,mx,my,d);int x=width/2-158,y=height/2-108;
  ctx.fill(x,y,x+316,y+225,0xF20B1425);ctx.drawTextWithShadow(textRenderer,"CLIENTCORE",x+14,y+12,0xFF8CFFB2);
  ctx.drawTextWithShadow(textRenderer,"Control Center  /  local settings",x+14,y+27,0xFFB7C2D5);super.render(ctx,mx,my,d);
 }
 @Override public boolean shouldPause(){return false;}
}
