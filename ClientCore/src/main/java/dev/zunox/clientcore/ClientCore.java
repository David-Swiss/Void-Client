package dev.zunox.clientcore;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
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
 private KeyBinding menu, waypoint, hud;
 @Override public void onInitializeClient() {
  CONFIG=Config.load();
  menu=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.clientcore.open_menu",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_RIGHT_SHIFT,KeyBinding.Category.MISC));
  waypoint=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.clientcore.add_waypoint",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_F9,KeyBinding.Category.MISC));
  hud=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.clientcore.toggle_hud",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_F8,KeyBinding.Category.MISC));
  ClientTickEvents.END_CLIENT_TICK.register(client->{
   while(menu.wasPressed()) if(client.currentScreen==null) client.setScreen(new ControlScreen());
   while(waypoint.wasPressed()) saveWaypoint(client);
   while(hud.wasPressed()){CONFIG.hudEnabled=!CONFIG.hudEnabled;CONFIG.save();if(client.player!=null)client.player.sendMessage(Text.literal("ClientCore HUD "+(CONFIG.hudEnabled?"ON":"OFF")),true);}
  });
  HudRenderCallback.EVENT.register((ctx,tick)->Hud.render(ctx));
  LOG.info("ClientCore ready");
 }
 private static void saveWaypoint(MinecraftClient c){
  if(c.player==null||c.world==null)return;
  CONFIG.waypoints.add(new Point("Waypoint "+(CONFIG.waypoints.size()+1),c.world.getRegistryKey().getValue().toString(),c.player.getX(),c.player.getY(),c.player.getZ()));
  CONFIG.save();c.player.sendMessage(Text.literal("ClientCore: waypoint saved"),true);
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
