package dev.zunox.clientcore;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import java.util.LinkedHashMap;
import java.util.Map;

public final class InventoryScreen extends Screen {
 private TextFieldWidget search;private String query="";
 public InventoryScreen(){super(Text.literal("Inventory Search"));}
 @Override protected void init(){
  int x=width/2-140,y=height/2+65;search=new TextFieldWidget(textRenderer,x,y,280,20,Text.literal("Search items"));search.setPlaceholder(Text.literal("Filter by item name..."));search.setChangedListener(s->query=s.toLowerCase());addDrawableChild(search);
  addDrawableChild(ButtonWidget.builder(Text.literal("Back"),b->client.setScreen(new ControlScreen())).dimensions(x,y+27,280,20).build());
 }
 @Override public void render(DrawContext ctx,int mx,int my,float d){
  renderBackground(ctx,mx,my,d);int x=width/2-155,y=height/2-112;ctx.fill(x,y,x+310,y+224,0xF20B1425);ctx.drawTextWithShadow(textRenderer,"INVENTORY SEARCH",x+12,y+10,0xFF8CFFB2);super.render(ctx,mx,my,d);
  if(client==null||client.player==null)return;Map<String,Integer> items=new LinkedHashMap<>();
  for(ItemStack stack:client.player.getInventory().getMainStacks())if(!stack.isEmpty()){String n=stack.getName().getString();if(query.isBlank()||n.toLowerCase().contains(query))items.merge(n,stack.getCount(),Integer::sum);}
  int row=y+42,count=0;for(var e:items.entrySet()){if(count++==9)break;ctx.drawTextWithShadow(textRenderer,e.getKey()+"  x"+e.getValue(),x+12,row,0xFFE8EDF5);row+=14;}
  if(items.isEmpty())ctx.drawTextWithShadow(textRenderer,"No matching items in main inventory.",x+12,row,0xFFB7C2D5);
 }
 @Override public boolean shouldPause(){return false;}
}
