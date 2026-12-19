package dev.zunox.clientcore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class Hud {
 private static final float TEXT_SCALE=0.76f;
 private static final int[] FRAME_ROWS=new int[4];
 private static String cachedBiome="unknown";
 private static long biomeRefreshNanos;
 private static List<String> cachedEffectLines=List.of();
 private static long effectsRefreshNanos;
 private static final int[] FPS_HISTORY=new int[48];
 private static int fpsHistoryCount,fpsHistoryIndex;
 private static long fpsHistoryUpdated;
 private Hud(){}
 private static void smallText(GuiGraphicsExtractor g,net.minecraft.client.gui.Font font,String value,int x,int y,int color,boolean shadow){
  g.pose().pushMatrix();
  g.pose().translate(x,y);
  g.pose().scale(TEXT_SCALE,TEXT_SCALE);
  g.text(font,value,0,0,color,shadow);
  g.pose().popMatrix();
 }
 public static void render(GuiGraphicsExtractor g,net.minecraft.client.DeltaTracker delta){
  Minecraft c=Minecraft.getInstance();
  if(ClientCore.CONFIG==null||c.player==null||c.level==null||c.gui.hud.isHidden())return;
  var cfg=ClientCore.CONFIG;
  if(cfg.hudEnabled){
   int[] rows=FRAME_ROWS;
  rows[0]=rows[1]=rows[2]=rows[3]=0;
   if(cfg.showFps)textAt(g,c,"fps","FPS "+c.getFps(),cfg.fpsPos,rows,0xFF9BFF45);
   if(cfg.showFpsGraph)fpsGraph(g,c,cfg.fpsPos,rows);
   if(cfg.showCoords)textAt(g,c,"coords","XYZ "+Math.round(c.player.getX())+" "+Math.round(c.player.getY())+" "+Math.round(c.player.getZ()),cfg.coordsPos,rows,0xFFE8EDF5);
   if(cfg.showBiome)textAt(g,c,"biome","BIO "+biomeName(c),cfg.biomePos,rows,0xFFE8EDF5);
   if(cfg.showArmor)textAt(g,c,"armor","ARM "+c.player.getArmorValue(),cfg.armorPos,rows,0xFFE8EDF5);
   if(cfg.showDirection)textAt(g,c,"direction","DIR "+c.player.getDirection().getName().toUpperCase(Locale.ROOT),cfg.directionPos,rows,0xFFE8EDF5);
   if(cfg.showClock){long t=Math.floorMod(c.level.getGameTime()+6000L,24000L);textAt(g,c,"clock","TIME "+twoDigits((int)(t/1000))+":"+twoDigits((int)((t%1000)*60/1000)),cfg.clockPos,rows,0xFFE8EDF5);}
   if(cfg.showPing){
    var connection=c.getConnection();
    var info=connection==null?null:connection.getPlayerInfo(c.player.getUUID());
    String ping=c.getSingleplayerServer()!=null?"PING LOCAL":info==null||info.getLatency()<=1?"PING --":"PING "+info.getLatency()+" ms";
    textAt(g,c,"ping",ping,cfg.pingPos,rows,0xFFE8EDF5);
   }
   if(cfg.showDurability)textAt(g,c,"durability",durabilitySummary(c),cfg.durabilityPos,rows,0xFFE8EDF5);
   if(cfg.showEffects)effectsAt(g,c,cfg.effectsPos,rows);
   if(cfg.showSpeed){var velocity=c.player.getDeltaMovement();double speed=Math.sqrt(velocity.x*velocity.x+velocity.z*velocity.z)*20.0;textAt(g,c,"speed","SPEED "+twoDigits((int)(speed*100)/100)+"."+twoDigits((int)(speed*100)%100)+" b/s",cfg.speedPos,rows,0xFFE8EDF5);}
   if(cfg.showSprint)textAt(g,c,"sprint",c.player.isSprinting()?"SPRINT ON":"SPRINT OFF",cfg.sprintPos,rows,0xFFE8EDF5);
   if(cfg.showSneak)textAt(g,c,"sneak",c.player.isCrouching()?"SNEAK ON":"SNEAK OFF",cfg.sneakPos,rows,0xFFE8EDF5);
   if(cfg.showDimension){String dimension=c.level.dimension().identifier().getPath().replace('_',' ').toUpperCase(Locale.ROOT);textAt(g,c,"dimension","DIM "+dimension,cfg.dimensionPos,rows,0xFFE8EDF5);}
   if(cfg.showLight){int light=c.level.getMaxLocalRawBrightness(c.player.blockPosition());textAt(g,c,"light","LIGHT "+light+"/15",cfg.lightPos,rows,0xFFE8EDF5);}
   if(cfg.showMemory){Runtime r=Runtime.getRuntime();long used=(r.totalMemory()-r.freeMemory())/1_048_576L;long max=r.maxMemory()/1_048_576L;textAt(g,c,"memory",String.format(Locale.ROOT,"RAM %d / %d MB",used,max),cfg.memoryPos,rows,0xFFE8EDF5);}
   if(cfg.showSessionTime){long seconds=Math.max(0,(System.nanoTime()-ClientCore.SESSION_START_NANOS)/1_000_000_000L);textAt(g,c,"session","SESSION "+twoDigits((int)(seconds/3600))+":"+twoDigits((int)((seconds%3600)/60))+":"+twoDigits((int)(seconds%60)),cfg.sessionPos,rows,0xFFE8EDF5);}
   if(cfg.showKeystrokes)keysAt(g,c,cfg.keysPos,rows);
  }
  if(cfg.customCrosshair&&c.options.getCameraType().isFirstPerson()){
   int cx=c.getWindow().getGuiScaledWidth()/2,cy=c.getWindow().getGuiScaledHeight()/2;
   g.fill(cx-5,cy,cx-3,cy+1,0xFF9BFF45);g.fill(cx+3,cy,cx+5,cy+1,0xFF9BFF45);
   g.fill(cx,cy-5,cx+1,cy-3,0xFF9BFF45);g.fill(cx,cy+3,cx+1,cy+5,0xFF9BFF45);
  }
 }
 private static void textAt(GuiGraphicsExtractor g,Minecraft c,String id,String s,int pos,int[] rows,int color){
  int sw=c.getWindow().getGuiScaledWidth(),sh=c.getWindow().getGuiScaledHeight();
  s=fit(c,s,Math.max(24,sw-22));
  int p=Math.floorMod(pos,4),w=(int)Math.ceil(c.font.width(s)*TEXT_SCALE)+7,h=12;
  int x=(p==1||p==3)?sw-w-7:7;
  int y=(p>=2)?sh-7-h-(rows[p]*14):7+(rows[p]*14);
  if(ClientCore.CONFIG.hudX.containsKey(id)&&ClientCore.CONFIG.hudY.containsKey(id)){x=(int)(ClientCore.CONFIG.hudX.get(id)*sw);y=(int)(ClientCore.CONFIG.hudY.get(id)*sh);}
  x=Math.max(4,Math.min(Math.max(4,sw-w-4),x));y=Math.max(4,Math.min(Math.max(4,sh-h-4),y));
  g.fill(x,y,x+w,y+h,0xC90A1020);
  g.fill(x,y,x+2,y+h,0xFF9BFF45);
  smallText(g,c.font,s,x+5,y+2,color,true);
  rows[p]++;
 }
 private static void keysAt(GuiGraphicsExtractor g,Minecraft c,int pos,int[] rows){
  int p=Math.floorMod(pos,4),sw=c.getWindow().getGuiScaledWidth(),sh=c.getWindow().getGuiScaledHeight();
  int w=108,h=50;
  int x=(p==1)?(sw-w)/2:(p==3?sw-w-7:7);
  int y=(p>=2)?sh-h-7-rows[p]*44:7+rows[p]*44;
  if(ClientCore.CONFIG.hudX.containsKey("keys")&&ClientCore.CONFIG.hudY.containsKey("keys")){x=(int)(ClientCore.CONFIG.hudX.get("keys")*sw);y=(int)(ClientCore.CONFIG.hudY.get("keys")*sh);}
  x=Math.max(4,Math.min(Math.max(4,sw-w-4),x));y=Math.max(4,Math.min(Math.max(4,sh-h-4),y));
  g.fill(x,y,x+w,y+h,0xB80A1020);
  g.fill(x,y,x+w,y+2,0xFF9BFF45);
  var o=c.options;
  key(g,c,x+15,y+4,14,11,keyLabel(o.keyUp),o.keyUp.isDown());
  key(g,c,x,y+16,14,11,keyLabel(o.keyLeft),o.keyLeft.isDown());
  key(g,c,x+15,y+16,14,11,keyLabel(o.keyDown),o.keyDown.isDown());
  key(g,c,x+30,y+16,14,11,keyLabel(o.keyRight),o.keyRight.isDown());
  key(g,c,x,y+29,44,7,"SPACE",o.keyJump.isDown());
  key(g,c,x+49,y+4,25,11,"LMB",c.mouseHandler.isLeftPressed());
  key(g,c,x+78,y+4,25,11,"RMB",c.mouseHandler.isRightPressed());
  if(ClientCore.CONFIG.showCps){
   String cps="LMB "+ClientCore.leftCps+" CPS   RMB "+ClientCore.rightCps+" CPS";
   smallText(g,c.font,cps,x+7,y+38,0xFFE8EDF5,true);
  }
  rows[p]++;
 }
 private static void fpsGraph(GuiGraphicsExtractor g,Minecraft c,int position,int[] rows){
  long now=System.nanoTime();
  if(now-fpsHistoryUpdated>=250_000_000L){
   FPS_HISTORY[fpsHistoryIndex]=Math.max(0,c.getFps());
   fpsHistoryIndex=(fpsHistoryIndex+1)%FPS_HISTORY.length;
   fpsHistoryCount=Math.min(FPS_HISTORY.length,fpsHistoryCount+1);
   fpsHistoryUpdated=now;
  }
  int sw=c.getWindow().getGuiScaledWidth(),sh=c.getWindow().getGuiScaledHeight();
  int p=Math.floorMod(position,4),w=124,h=30;
  int x=(p==1||p==3)?sw-w-7:7;
  int y=(p>=2)?sh-h-7-rows[p]*14:7+rows[p]*14;
  Double customX=ClientCore.CONFIG.hudX.get("fpsGraph"),customY=ClientCore.CONFIG.hudY.get("fpsGraph");
  if(customX!=null&&customY!=null){x=(int)(customX*sw);y=(int)(customY*sh);}
  x=Math.max(4,Math.min(Math.max(4,sw-w-4),x));
  y=Math.max(4,Math.min(Math.max(4,sh-h-4),y));
  g.fill(x,y,x+w,y+h,0xC90A1020);
  g.fill(x,y,x+2,y+h,0xFF9BFF45);
  g.fill(x+7,y+5,x+w-5,y+h-5,0xFF172635);
  int count=Math.max(1,fpsHistoryCount),barW=Math.max(1,(w-16)/FPS_HISTORY.length);
  for(int i=0;i<count;i++){
   int index=Math.floorMod(fpsHistoryIndex-count+i,FPS_HISTORY.length);
   int value=Math.min(240,FPS_HISTORY[index]);
   int barH=Math.max(1,(value*18)/240);
   int bx=x+8+i*barW;
   g.fill(bx,y+24-barH,bx+Math.max(1,barW-1),y+24,0xFF9BFF45);
  }
  rows[p]+=2;
 }
 private static String durabilitySummary(Minecraft c){
  var player=c.player;
  return "DUR H "+durability(player.getItemBySlot(EquipmentSlot.HEAD))
   +" C "+durability(player.getItemBySlot(EquipmentSlot.CHEST))
   +" L "+durability(player.getItemBySlot(EquipmentSlot.LEGS))
   +" B "+durability(player.getItemBySlot(EquipmentSlot.FEET))
   +" M "+durability(player.getMainHandItem());
 }
 private static String durability(ItemStack stack){
  if(stack.isEmpty())return "--";
  if(!stack.isDamageableItem())return "N/A";
  int max=stack.getMaxDamage();
  if(max<=0)return "N/A";
  int remaining=Math.max(0,max-stack.getDamageValue());
  return (remaining*100/max)+"%";
 }
 private static void effectsAt(GuiGraphicsExtractor g,Minecraft c,int position,int[] rows){
  long now=System.nanoTime();
  if(now>=effectsRefreshNanos){
   List<MobEffectInstance> effects=new ArrayList<>(c.player.getActiveEffects());
   effects.sort(Comparator.comparing(MobEffectInstance::isInfiniteDuration).thenComparingInt(MobEffectInstance::getDuration));
   List<String> lines=new ArrayList<>();
   int shown=Math.min(5,effects.size());
   for(int i=0;i<shown;i++){
    MobEffectInstance effect=effects.get(i);
    String name=effect.getEffect().value().getDisplayName().getString();
    if(effect.getAmplifier()>0)name+=" "+(effect.getAmplifier()+1);
    int ticks=effect.getDuration();
    String time=effect.isInfiniteDuration()?"∞":(ticks/1200)+":"+String.format(Locale.ROOT,"%02d",(ticks/20)%60);
    lines.add(name+"  "+time);
   }
   if(effects.size()>shown)lines.add("+"+(effects.size()-shown)+" more");
   if(lines.isEmpty())lines.add("No active effects");
   cachedEffectLines=List.copyOf(lines);
   effectsRefreshNanos=now+250_000_000L;
  }
  List<String> lines=cachedEffectLines;
  int screenW=c.getWindow().getGuiScaledWidth(),screenH=c.getWindow().getGuiScaledHeight();
  int p=Math.floorMod(position,4),lineHeight=10,pad=5;
  int maxLineWidth=(int)Math.ceil(c.font.width("EFFECTS")*TEXT_SCALE);
  for(String line:lines)maxLineWidth=Math.max(maxLineWidth,(int)Math.ceil(c.font.width(line)*TEXT_SCALE));
  int width=Math.min(Math.max(82,maxLineWidth+pad*2),Math.max(82,screenW-8));
  int height=15+lines.size()*lineHeight;
  int x=(p==1||p==3)?screenW-width-7:7;
  int y=(p>=2)?screenH-height-7-rows[p]*20:7+rows[p]*20;
  Double customX=ClientCore.CONFIG.hudX.get("effects"),customY=ClientCore.CONFIG.hudY.get("effects");
  if(customX!=null&&customY!=null){x=(int)(customX*screenW);y=(int)(customY*screenH);}
  x=Math.max(4,Math.min(Math.max(4,screenW-width-4),x));
  y=Math.max(4,Math.min(Math.max(4,screenH-height-4),y));
  g.fill(x,y,x+width,y+height,0xB80A1020);
  g.fill(x,y,x+2,y+height,0xFF9BFF45);
  smallText(g,c.font,"EFFECTS",x+pad,y+3,0xFF9BFF45,true);
  for(int i=0;i<lines.size();i++){
   String line=fit(c,lines.get(i),width-pad*2-4);
   smallText(g,c.font,line,x+pad,y+15+i*lineHeight,0xFFE8EDF5,false);
  }
  rows[p]+=Math.max(1,(height+19)/20);
 }
 private static String twoDigits(int value){return value<10?"0"+Math.max(0,value):Integer.toString(value);}
 private static String fit(Minecraft c,String value,int maxWidth){
  String result=value;
  while(!result.isEmpty()&&c.font.width(result)*TEXT_SCALE>maxWidth)result=result.substring(0,result.length()-1);
  if(!result.equals(value)&&result.length()>1)result=result.substring(0,result.length()-1)+"…";
  return result;
 }
 private static void key(GuiGraphicsExtractor g,Minecraft c,int x,int y,int w,int h,String label,boolean down){
  g.fill(x,y,x+w,y+h,0xFF05090F);g.fill(x+1,y+1,x+w-1,y+h-1,down?0xFF9BFF45:0xFF263342);
  smallText(g,c.font,label,x+(w-(int)Math.ceil(c.font.width(label)*TEXT_SCALE))/2,y+(h-7)/2,down?0xFF07100A:0xFFF0F4F8,true);
 }
 private static String keyLabel(net.minecraft.client.KeyMapping key){return key.getTranslatedKeyMessage().getString().toUpperCase(Locale.ROOT);}
 private static String biomeName(Minecraft c){
  long now=System.nanoTime();
  if(now>=biomeRefreshNanos){
   cachedBiome=c.level.getBiome(c.player.blockPosition()).unwrapKey().map(k->{
    String s=k.toString();int i=s.lastIndexOf(" / ");if(i>=0)s=s.substring(i+3);
    if(s.endsWith("]"))s=s.substring(0,s.length()-1);int n=s.indexOf(':');
    if(n>=0)s=s.substring(n+1);return s.replace("_"," ");
   }).orElse("unknown");
   biomeRefreshNanos=now+1_000_000_000L;
  }
  return cachedBiome;
 }
}
