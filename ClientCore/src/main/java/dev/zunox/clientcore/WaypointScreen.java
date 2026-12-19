package dev.zunox.clientcore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class WaypointScreen extends Screen {
 public WaypointScreen(){super(Component.literal("Waypoints"));}
 @Override protected void init(){
  int x=width/2-135,y=height/2+48;
  addRenderableWidget(Button.builder(Component.literal("Save current position"),b->{
   var c=Minecraft.getInstance();
   if(c.player!=null&&c.level!=null){
    ClientCore.CONFIG.waypoints.add(new ClientCore.Point("Waypoint "+(ClientCore.CONFIG.waypoints.size()+1),c.level.dimension().toString(),c.player.getX(),c.player.getY(),c.player.getZ()));
    ClientCore.CONFIG.save();rebuild();
   }
  }).bounds(x,y,270,20).build());
  addRenderableWidget(Button.builder(Component.literal("Remove last"),b->{
   if(!ClientCore.CONFIG.waypoints.isEmpty()){
    ClientCore.CONFIG.waypoints.remove(ClientCore.CONFIG.waypoints.size()-1);
    ClientCore.CONFIG.save();rebuild();
   }
  }).bounds(x,y+25,130,20).build());
  addRenderableWidget(Button.builder(Component.literal("Back"),b->Minecraft.getInstance().gui.setScreen(new ControlScreen())).bounds(x+140,y+25,130,20).build());
 }
 private void rebuild(){clearWidgets();init();}
 @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta){
  int x=width/2-160,y=height/2-130;
  g.fill(x,y,x+320,y+230,0xF20B1425);
  g.fill(x+1,y+1,x+319,y+3,0xFF8CFFB2);
  g.text(font,"WAYPOINTS",x+12,y+10,0xFF8CFFB2,true);
  var c=Minecraft.getInstance();
  int total=ClientCore.CONFIG.waypoints.size(),shown=Math.min(7,total);
  for(int i=0;i<shown;i++){
   var p=ClientCore.CONFIG.waypoints.get(i);
   String s=p.name()+"  "+(int)p.x()+" "+(int)p.y()+" "+(int)p.z();
   if(c.player!=null&&c.level!=null&&p.dimension().equals(c.level.dimension().toString()))
    s+=String.format(java.util.Locale.ROOT,"  • %.0fm",p.distance(c.player.getX(),c.player.getY(),c.player.getZ()));
   g.text(font,s,x+12,y+34+i*14,0xFFE8EDF5,true);
  }
  if(total==0)g.text(font,"No saved waypoints yet.",x+12,y+36,0xFFB7C2D5,true);
  else if(total>shown)g.text(font,"+"+(total-shown)+" more saved",x+12,y+34+shown*14,0xFF9AA9BA,false);
  super.extractRenderState(g,mx,my,delta);
 }
 @Override public boolean isPauseScreen(){return false;}
}