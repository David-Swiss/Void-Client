package dev.zunox.clientcore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import java.util.LinkedHashMap;
import java.util.Map;

public final class InventoryScreen extends Screen {
 private int scroll;
 public InventoryScreen(){super(Component.literal("Inventory overview"));}
 @Override protected void init(){
  int x=width/2-140,y=height/2+65;
  addRenderableWidget(Button.builder(Component.literal("Back"),b->Minecraft.getInstance().gui.setScreen(new ControlScreen())).bounds(x,y,280,20).build());
 }
 @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta){
  int x=width/2-155,y=height/2-112;g.fill(x,y,x+310,y+224,0xF20B1425);g.fill(x+1,y+1,x+309,y+3,0xFF8CFFB2);
  g.text(font,"INVENTORY OVERVIEW",x+12,y+10,0xFF8CFFB2,true);
  Minecraft c=Minecraft.getInstance();if(c.player!=null){Map<String,Integer> items=new LinkedHashMap<>();
   for(int i=0;i<c.player.getInventory().getContainerSize();i++){ItemStack stack=c.player.getInventory().getItem(i);if(!stack.isEmpty())items.merge(stack.getHoverName().getString(),stack.getCount(),Integer::sum);}
   int row=y+36,index=0,shown=0;
   for(var e:items.entrySet()){
    if(index++<scroll)continue;
    if(shown++==10)break;
    g.text(font,e.getKey()+"  x"+e.getValue(),x+12,row,0xFFE8EDF5,true);row+=14;
   }
   if(items.isEmpty())g.text(font,"Your main inventory is empty.",x+12,row,0xFFB7C2D5,true);
   else if(items.size()>10)g.text(font,"Showing "+(scroll+1)+"-"+Math.min(items.size(),scroll+10)+" of "+items.size()+"  ·  scroll",x+12,y+203,0xFF9AA9BA,false);
  }
  super.extractRenderState(g,mx,my,delta);
 }
 @Override public boolean mouseScrolled(double mx,double my,double horizontal,double vertical){
  if(mx>=width/2-160&&mx<=width/2+160&&my>=height/2-115&&my<=height/2+105){
   Minecraft c=Minecraft.getInstance();
   if(c.player!=null){
    Map<String,Integer> items=new LinkedHashMap<>();
    for(int i=0;i<c.player.getInventory().getContainerSize();i++){
     ItemStack stack=c.player.getInventory().getItem(i);
     if(!stack.isEmpty())items.merge(stack.getHoverName().getString(),stack.getCount(),Integer::sum);
    }
    int max=Math.max(0,items.size()-10);
    scroll=Math.max(0,Math.min(max,scroll-(int)Math.round(vertical)));
   }
   return true;
  }
  return super.mouseScrolled(mx,my,horizontal,vertical);
 }
 @Override public boolean isPauseScreen(){return false;}
}
