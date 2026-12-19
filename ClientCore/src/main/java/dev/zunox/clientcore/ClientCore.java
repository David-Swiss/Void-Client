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
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ClientCore implements ClientModInitializer {
 public static final Logger LOG=LoggerFactory.getLogger("ClientCore");
 public static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
 public static final Path CONFIG_FILE=FabricLoader.getInstance().getConfigDir().resolve("clientcore.json");
 public static Config CONFIG;
 private static final KeyMapping.Category CATEGORY=KeyMapping.Category.register(Identifier.fromNamespaceAndPath("clientcore","main"));
 private KeyMapping menu, waypoint, hud;
 @Override public void onInitializeClient() {
  CONFIG=Config.load();
  menu=KeyMappingHelper.registerKeyMapping(new KeyMapping("key.clientcore.open_menu",InputConstants.Type.KEYBOARD,InputConstants.KEY_RSHIFT,CATEGORY));
  waypoint=KeyMappingHelper.registerKeyMapping(new KeyMapping("key.clientcore.add_waypoint",InputConstants.Type.KEYBOARD,InputConstants.KEY_F9,CATEGORY));
  hud=KeyMappingHelper.registerKeyMapping(new KeyMapping("key.clientcore.toggle_hud",InputConstants.Type.KEYBOARD,InputConstants.KEY_F8,CATEGORY));
  ClientTickEvents.END_CLIENT_TICK.register(client->{
   while(menu.consumeClick()) if(client.gui.screen()==null) client.gui.setScreen(new ControlScreen());
   while(waypoint.consumeClick()) saveWaypoint(client);
   while(hud.consumeClick()){CONFIG.hudEnabled=!CONFIG.hudEnabled;CONFIG.save();if(client.player!=null)client.player.displayClientMessage(Component.literal("ClientCore HUD "+(CONFIG.hudEnabled?"ON":"OFF")),true);}
  });
  HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,Identifier.fromNamespaceAndPath("clientcore","hud"),Hud::render);
  LOG.info("ClientCore ready");
 }
 private static void saveWaypoint(Minecraft c){
  if(c.player==null||c.level==null)return;
  CONFIG.waypoints.add(new Point("Waypoint "+(CONFIG.waypoints.size()+1),c.level.dimension().location().toString(),c.player.getX(),c.player.getY(),c.player.getZ()));
  CONFIG.save();c.player.displayClientMessage(Component.literal("ClientCore: waypoint saved"),true);
 }
 public static final class Config {
  public boolean hudEnabled=true,showFps=true,showCoords=true,showBiome=true,showArmor=true;
  public List<Point> waypoints=new ArrayList<>();
  static Config load(){try{if(Files.exists(CONFIG_FILE)){Config c=GSON.fromJson(Files.readString(CONFIG_FILE),Config.class);if(c!=null){if(c.waypoints==null)c.waypoints=new ArrayList<>();return c;}}}catch(Exception e){LOG.error("Config load failed; defaults used",e);}return new Config();}
  public void save(){try{Files.createDirectories(CONFIG_FILE.getParent());Files.writeString(CONFIG_FILE,GSON.toJson(this));}catch(Exception e){LOG.error("Config save failed",e);}}
 }
 public record Point(String name,String dimension,double x,double y,double z){
  double distance(double px,double py,double pz){return Math.sqrt((x-px)*(x-px)+(y-py)*(y-py)+(z-pz)*(z-pz));}
 }
}
