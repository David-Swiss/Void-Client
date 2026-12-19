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
   int row=y+36,count=0;for(var e:items.entrySet()){if(count++==10)break;g.text(font,e.getKey()+"  x"+e.getValue(),x+12,row,0xFFE8EDF5,true);row+=14;}
   if(items.isEmpty())g.text(font,"Your main inventory is empty.",x+12,row,0xFFB7C2D5,true);
  }
  super.extractRenderState(g,mx,my,delta);
 }
 @Override public boolean isPauseScreen(){return false;}
}
