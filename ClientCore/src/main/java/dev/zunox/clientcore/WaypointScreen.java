package dev.zunox.clientcore;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class WaypointScreen extends Screen {
 public WaypointScreen(){super(Text.literal("Waypoints"));}
 @Override protected void init(){
  int x=width/2-135,y=height/2+42;
  addDrawableChild(ButtonWidget.builder(Text.literal("Save current position"),b->{var c=client;if(c!=null&&c.player!=null&&c.world!=null){ClientCore.CONFIG.waypoints.add(new ClientCore.Point("Waypoint "+(ClientCore.CONFIG.waypoints.size()+1),c.world.getRegistryKey().getValue().toString(),c.player.getX(),c.player.getY(),c.player.getZ()));ClientCore.CONFIG.save();clearAndInit();}}).dimensions(x,y,270,20).build());
  addDrawableChild(ButtonWidget.builder(Text.literal("Remove last"),b->{if(!ClientCore.CONFIG.waypoints.isEmpty()){ClientCore.CONFIG.waypoints.remove(ClientCore.CONFIG.waypoints.size()-1);ClientCore.CONFIG.save();clearAndInit();}}).dimensions(x,y+25,130,20).build());
  addDrawableChild(ButtonWidget.builder(Text.literal("Back"),b->client.setScreen(new ControlScreen())).dimensions(x+140,y+25,130,20).build());
 }
 @Override public void render(DrawContext ctx,int mx,int my,float d){
  renderBackground(ctx,mx,my,d);int x=width/2-150,y=height/2-105;ctx.fill(x,y,x+300,y+210,0xF20B1425);
  ctx.drawTextWithShadow(textRenderer,"WAYPOINTS",x+12,y+10,0xFF8CFFB2);int row=y+30;
  for(int i=0;i<Math.min(8,ClientCore.CONFIG.waypoints.size());i++){var p=ClientCore.CONFIG.waypoints.get(i);String s=p.name()+"  "+(int)p.x()+" "+(int)p.y()+" "+(int)p.z();if(client!=null&&client.player!=null&&client.world!=null&&p.dimension().equals(client.world.getRegistryKey().getValue().toString()))s+=String.format("  • %.0fm",p.distance(client.player.getX(),client.player.getY(),client.player.getZ()));ctx.drawTextWithShadow(textRenderer,s,x+12,row,0xFFE8EDF5);row+=14;}
  if(ClientCore.CONFIG.waypoints.isEmpty())ctx.drawTextWithShadow(textRenderer,"No saved waypoints yet. Press F9 in-game.",x+12,row,0xFFB7C2D5);super.render(ctx,mx,my,d);
 }
 @Override public boolean shouldPause(){return false;}
}
