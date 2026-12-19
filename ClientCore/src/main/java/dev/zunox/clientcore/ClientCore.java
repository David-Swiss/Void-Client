package dev.zunox.clientcore;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public final class ClientCore implements ClientModInitializer {
 public static final Logger LOG=LoggerFactory.getLogger("ClientCore");
 public static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
 public static final Path CONFIG_FILE=FabricLoader.getInstance().getConfigDir().resolve("clientcore.json");
 public static Config CONFIG;
 private static final KeyMapping.Category CATEGORY=KeyMapping.Category.register(Identifier.fromNamespaceAndPath("clientcore","main"));
 private static final Deque<Long> LEFT_CLICKS=new ArrayDeque<>(), RIGHT_CLICKS=new ArrayDeque<>();
 public static int leftCps,rightCps;
 public static final long SESSION_START_NANOS=System.nanoTime();
 public static KeyMapping menu,waypoint,hud,zoom,fullbright,crosshair,inventory;
 private boolean previousLeft,previousRight,zoomApplied,brightApplied;
 private double oldGamma;
 private int oldFov;

 @Override public void onInitializeClient() {
  CONFIG=Config.load();
  AutoUpdater.start();
  menu=register("key.clientcore.open_menu",CONFIG.menuKey);
  waypoint=register("key.clientcore.open_waypoints",CONFIG.waypointKey);
  hud=register("key.clientcore.toggle_hud",CONFIG.hudKey);
  zoom=register("key.clientcore.zoom",CONFIG.zoomKey);
  fullbright=register("key.clientcore.fullbright",CONFIG.fullbrightKey);
  crosshair=register("key.clientcore.crosshair",CONFIG.crosshairKey);
  inventory=register("key.clientcore.open_inventory",CONFIG.inventoryKey);
  ClientTickEvents.END_CLIENT_TICK.register(client->{
   AutoUpdater.tick(client);
   while(menu.consumeClick()) if(client.gui.screen()==null) client.gui.setScreen(new ControlScreen());
   while(waypoint.consumeClick()) if(client.gui.screen()==null) client.gui.setScreen(new WaypointScreen());
   while(inventory.consumeClick()) if(client.gui.screen()==null) client.gui.setScreen(new InventoryScreen());
   while(hud.consumeClick()){CONFIG.hudEnabled=!CONFIG.hudEnabled;CONFIG.save();}
   while(fullbright.consumeClick()){CONFIG.fullbright=!CONFIG.fullbright;CONFIG.save();}
   while(crosshair.consumeClick()){CONFIG.customCrosshair=!CONFIG.customCrosshair;CONFIG.save();}
   updateClicks(client);
   updateVisuals(client);
  });
  HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (graphics, tracker) -> {
   if(CONFIG==null || !CONFIG.customCrosshair) vanilla.extractRenderState(graphics,tracker);
  });
  HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,Identifier.fromNamespaceAndPath("clientcore","hud"),Hud::render);
  LOG.info("Core Client initialized");
 }
 private KeyMapping register(String name,int key){return KeyMappingHelper.registerKeyMapping(new KeyMapping(name,InputConstants.Type.KEYBOARD,key,CATEGORY));}
 public static void setBinding(String id,int key){
  KeyMapping mapping=switch(id){case "menu"->menu;case "waypoint"->waypoint;case "hud"->hud;case "zoom"->zoom;case "fullbright"->fullbright;case "crosshair"->crosshair;case "inventory"->inventory;default->null;};
  if(mapping==null)return;
  mapping.setKey(InputConstants.Type.KEYBOARD.getOrCreate(key));
  KeyMapping.resetMapping();
  switch(id){case "menu"->CONFIG.menuKey=key;case "waypoint"->CONFIG.waypointKey=key;case "hud"->CONFIG.hudKey=key;case "zoom"->CONFIG.zoomKey=key;case "fullbright"->CONFIG.fullbrightKey=key;case "crosshair"->CONFIG.crosshairKey=key;case "inventory"->CONFIG.inventoryKey=key;}
  CONFIG.save();
 }
 private void updateClicks(Minecraft c){
  if(c.getWindow()==null)return;
  boolean l=c.mouseHandler.isLeftPressed(),r=c.mouseHandler.isRightPressed();
  long now=System.nanoTime();
  if(l&&!previousLeft)LEFT_CLICKS.addLast(now);
  if(r&&!previousRight)RIGHT_CLICKS.addLast(now);
  previousLeft=l;previousRight=r;
  trim(LEFT_CLICKS,now);trim(RIGHT_CLICKS,now);
  leftCps=LEFT_CLICKS.size();rightCps=RIGHT_CLICKS.size();
 }
 private static void trim(Deque<Long> q,long now){while(!q.isEmpty()&&now-q.peekFirst()>1_000_000_000L)q.removeFirst();}
 private void updateVisuals(Minecraft c){
  if(c.options==null)return;
  if(CONFIG.fullbright){
   if(!brightApplied){oldGamma=c.options.gamma().get();brightApplied=true;}
   else if(Math.abs(c.options.gamma().get()-16.0)>0.01)oldGamma=c.options.gamma().get();
   c.options.gamma().set(16.0);
  }else if(brightApplied){
   if(Math.abs(c.options.gamma().get()-16.0)<0.01)c.options.gamma().set(oldGamma);
   brightApplied=false;
  }
  boolean active=CONFIG.zoomEnabled&&zoom.isDown();
  if(active){
   if(!zoomApplied){oldFov=c.options.fov().get();zoomApplied=true;}
   else if(c.options.fov().get()!=30)oldFov=c.options.fov().get();
   c.options.fov().set(30);
  }else if(zoomApplied){
   if(c.options.fov().get()==30)c.options.fov().set(oldFov);
   zoomApplied=false;
  }
 }
 public static final class Config {
  public boolean hudEnabled=true,showFps=true,showCoords=true,showBiome=true,showArmor=true;
  public boolean showCps=false,showKeystrokes=false,customCrosshair=false,zoomEnabled=false,fullbright=false;
  public boolean showDirection=true,showClock=false,showMemory=false,showSessionTime=false;
  public boolean showPing=true,showDurability=false,showEffects=false;
  public boolean showSpeed=false,showSprint=false,showSneak=false,showDimension=false,showLight=false,showFpsGraph=false;
  public int fpsPos=0,coordsPos=0,biomePos=0,armorPos=0,cpsPos=1,keysPos=1,directionPos=0,clockPos=0,memoryPos=1,sessionPos=1;
  public int pingPos=0,durabilityPos=3,effectsPos=3,speedPos=1,sprintPos=1,sneakPos=1,dimensionPos=1,lightPos=1;
  public int fullbrightKey=InputConstants.KEY_B,crosshairKey=InputConstants.KEY_H;
  public int menuKey=InputConstants.KEY_RSHIFT,waypointKey=InputConstants.KEY_F9,hudKey=InputConstants.KEY_F8,zoomKey=InputConstants.KEY_C,inventoryKey=InputConstants.KEY_I;
  public List<Point> waypoints=new ArrayList<>();
  public Map<String,Double> hudX=new HashMap<>(), hudY=new HashMap<>();
  static Config load(){
   try{
    if(Files.exists(CONFIG_FILE)){
     Config c=GSON.fromJson(Files.readString(CONFIG_FILE),Config.class);
     if(c!=null){
      if(c.waypoints==null)c.waypoints=new ArrayList<>();
      if(c.hudX==null)c.hudX=new HashMap<>();
      if(c.hudY==null)c.hudY=new HashMap<>();
      c.waypoints.removeIf(p->p==null||p.name()==null||p.name().isBlank()||p.dimension()==null||p.dimension().isBlank()
       ||!Double.isFinite(p.x())||!Double.isFinite(p.y())||!Double.isFinite(p.z()));
      if(c.waypoints.size()>100)c.waypoints=new ArrayList<>(c.waypoints.subList(0,100));
      c.hudX.entrySet().removeIf(e->e.getKey()==null||e.getValue()==null||!Double.isFinite(e.getValue()));
      c.hudY.entrySet().removeIf(e->e.getKey()==null||e.getValue()==null||!Double.isFinite(e.getValue()));
      c.hudX.replaceAll((k,v)->Math.max(0.0,Math.min(1.0,v)));
      c.hudY.replaceAll((k,v)->Math.max(0.0,Math.min(1.0,v)));
      c.fpsPos=Math.floorMod(c.fpsPos,4);c.coordsPos=Math.floorMod(c.coordsPos,4);
      c.biomePos=Math.floorMod(c.biomePos,4);c.armorPos=Math.floorMod(c.armorPos,4);
      c.cpsPos=Math.floorMod(c.cpsPos,4);c.keysPos=Math.floorMod(c.keysPos,4);
      c.directionPos=Math.floorMod(c.directionPos,4);c.clockPos=Math.floorMod(c.clockPos,4);
      c.memoryPos=Math.floorMod(c.memoryPos,4);c.sessionPos=Math.floorMod(c.sessionPos,4);
      c.pingPos=Math.floorMod(c.pingPos,4);c.durabilityPos=Math.floorMod(c.durabilityPos,4);c.effectsPos=Math.floorMod(c.effectsPos,4);
      c.speedPos=Math.floorMod(c.speedPos,4);c.sprintPos=Math.floorMod(c.sprintPos,4);c.sneakPos=Math.floorMod(c.sneakPos,4);c.dimensionPos=Math.floorMod(c.dimensionPos,4);c.lightPos=Math.floorMod(c.lightPos,4);
      if(c.menuKey<=0)c.menuKey=InputConstants.KEY_RSHIFT;
      if(c.waypointKey<=0)c.waypointKey=InputConstants.KEY_F9;
      if(c.hudKey<=0)c.hudKey=InputConstants.KEY_F8;
      if(c.zoomKey<=0)c.zoomKey=InputConstants.KEY_C;
      if(c.fullbrightKey<=0)c.fullbrightKey=InputConstants.KEY_B;
      if(c.crosshairKey<=0)c.crosshairKey=InputConstants.KEY_H;
      if(c.inventoryKey<=0)c.inventoryKey=InputConstants.KEY_I;
      return c;
     }
    }
   }catch(Exception e){LOG.error("Config load failed; defaults used",e);}
   return new Config();
  }
  public void save(){
   Path temporary=CONFIG_FILE.resolveSibling(CONFIG_FILE.getFileName()+".tmp");
   try{
    Files.createDirectories(CONFIG_FILE.getParent());
    Files.writeString(temporary,GSON.toJson(this));
    try{
     Files.move(temporary,CONFIG_FILE,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
    }catch(AtomicMoveNotSupportedException e){
     Files.move(temporary,CONFIG_FILE,StandardCopyOption.REPLACE_EXISTING);
    }
   }catch(Exception e){
    try{Files.deleteIfExists(temporary);}catch(Exception ignored){}
    LOG.error("Config save failed",e);
   }
  }
 }
 public record Point(String name,String dimension,double x,double y,double z){
  double distance(double px,double py,double pz){return Math.sqrt((x-px)*(x-px)+(y-py)*(y-py)+(z-pz)*(z-pz));}
 }
}