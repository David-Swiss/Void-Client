package dev.zunox.clientcore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class WaypointScreen extends Screen {
 public WaypointScreen(){super(Component.literal("Waypoints"));}
 @Override protected void init(){
  int x=width/2-135,y=height/2+42;
  addRenderableWidget(Button.builder(Component.literal("Save current position"),b->{var c=Minecraft.getInstance();if(c.player!=null&&c.level!=null){ClientCore.CONFIG.waypoints.add(new ClientCore.Point("Waypoint "+(ClientCore.CONFIG.waypoints.size()+1),c.level.dimension().location().toString(),c.player.getX(),c.player.getY(),c.player.getZ()));ClientCore.CONFIG.save();clearWidgets();init(width,height);}}).bounds(x,y,270,20).build());
  addRenderableWidget(Button.builder(Component.literal("Remove last"),b->{if(!ClientCore.CONFIG.waypoints.isEmpty()){ClientCore.CONFIG.waypoints.remove(ClientCore.CONFIG.waypoints.size()-1);ClientCore.CONFIG.save();clearWidgets();init(width,height);}}).bounds(x,y+25,130,20).build());
  addRenderableWidget(Button.builder(Component.literal("Back"),b->Minecraft.getInstance().gui.setScreen(new ControlScreen())).bounds(x+140,y+25,130,20).build());
 }
 @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta){
  int x=width/2-150,y=height/2-105;g.fill(x,y,x+300,y+210,0xF20B1425);g.fill(x+1,y+1,x+299,y+3,0xFF8CFFB2);
  g.text(font,"WAYPOINTS",x+12,y+10,0xFF8CFFB2,true);
  var c=Minecraft.getInstance();int row=y+30;
  for(int i=0;i<Math.min(8,ClientCore.CONFIG.waypoints.size());i++){var p=ClientCore.CONFIG.waypoints.get(i);String s=p.name()+"  "+(int)p.x()+" "+(int)p.y()+" "+(int)p.z();if(c.player!=null&&c.level!=null&&p.dimension().equals(c.level.dimension().location().toString()))s+=String.format("  • %.0fm",p.distance(c.player.getX(),c.player.getY(),c.player.getZ()));g.text(font,s,x+12,row,0xFFE8EDF5,true);row+=14;}
  if(ClientCore.CONFIG.waypoints.isEmpty())g.text(font,"No saved waypoints yet. Press F9 in-game.",x+12,row,0xFFB7C2D5,true);
  super.extractRenderState(g,mx,my,delta);
 }
 @Override public boolean isPauseScreen(){return false;}
}
