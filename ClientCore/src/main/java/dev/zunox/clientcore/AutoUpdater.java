package dev.zunox.clientcore;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class AutoUpdater {
 private static final String RELEASE_API="https://api.github.com/repos/David-Swiss/Void-Client/releases?per_page=100";
 // GitHub release assets redirect to a CDN; without NORMAL redirects every JAR download fails with HTTP 302.
 private static final HttpClient HTTP=HttpClient.newBuilder()
  .connectTimeout(Duration.ofSeconds(12)).followRedirects(HttpClient.Redirect.NORMAL).build();
 private static final AtomicBoolean STARTED=new AtomicBoolean();
 private static final AtomicBoolean STAGED=new AtomicBoolean();
 private static final AtomicReference<String> MESSAGE=new AtomicReference<>();
 private static final Pattern BUILD=Pattern.compile("build-(\\d+)");
 private AutoUpdater(){}
 static void start(){
  if(!STARTED.compareAndSet(false,true))return;
  Thread worker=new Thread(()->{
   while(!Thread.currentThread().isInterrupted()){
    if(!STAGED.get())checkAndStage();
    try{Thread.sleep(Duration.ofMinutes(30).toMillis());}catch(InterruptedException e){Thread.currentThread().interrupt();return;}
   }
  },"CoreClient-Updater");
  worker.setDaemon(true);
  worker.start();
 }
 static void tick(Minecraft client){
  if(client.player==null)return;
  String message=MESSAGE.getAndSet(null);
  if(message!=null){
   ClientCore.LOG.info("[Core Client] {}",message);
   client.player.displayClientMessage(net.minecraft.network.chat.Component.literal("[Core Client] "+message),false);
  }
 }
 private static void checkAndStage(){
  try{
   HttpRequest request=HttpRequest.newBuilder(URI.create(RELEASE_API)).timeout(Duration.ofSeconds(20))
    .header("Accept","application/vnd.github+json").header("User-Agent","Core-Client-Updater").GET().build();
   HttpResponse<String> response=HTTP.send(request,HttpResponse.BodyHandlers.ofString());
   if(response.statusCode()!=200)throw new IOException("GitHub release API returned HTTP "+response.statusCode());
   JsonArray releases=JsonParser.parseString(response.body()).getAsJsonArray();
   JsonObject release=null;
   int latest=-1;
   for(var entry:releases){
    JsonObject candidate=entry.getAsJsonObject();
    if(candidate.has("draft")&&!candidate.get("draft").isJsonNull()&&candidate.get("draft").getAsBoolean())continue;
    if(candidate.has("prerelease")&&!candidate.get("prerelease").isJsonNull()&&candidate.get("prerelease").getAsBoolean())continue;
    if(!candidate.has("tag_name")||candidate.get("tag_name").isJsonNull())continue;
    Matcher candidateMatcher=BUILD.matcher(candidate.get("tag_name").getAsString());
    if(!candidateMatcher.matches())continue;
    int candidateBuild=Integer.parseInt(candidateMatcher.group(1));
    if(candidateBuild>latest){latest=candidateBuild;release=candidate;}
   }
   if(release==null)return;
   String tag=release.get("tag_name").getAsString();
   String installed=FabricLoader.getInstance().getModContainer("clientcore").orElseThrow().getMetadata().getVersion().getFriendlyString();
   int current=versionBuild(installed);
   if(latest<=current)return;
   if(!release.has("assets")||!release.get("assets").isJsonArray())throw new IOException("Release has no assets");
   JsonObject asset=null;
   for(var item:release.getAsJsonArray("assets")){
    JsonObject candidate=item.getAsJsonObject();
    if(candidate.has("name")&&candidate.get("name").getAsString().matches("core-client-\\d+\\.\\d+\\.\\d+\\.jar")){asset=candidate;break;}
   }
   if(asset==null)throw new IOException("Release JAR not found");
   String digest=asset.has("digest")&&!asset.get("digest").isJsonNull()?asset.get("digest").getAsString():"";
   if(!digest.startsWith("sha256:"))throw new IOException("Release has no SHA-256 checksum; update was not installed");
   String url=asset.get("browser_download_url").getAsString();
   if(!url.startsWith("https://github.com/David-Swiss/Void-Client/releases/download/"))throw new IOException("Unexpected update URL");
   Path target=Path.of(ClientCore.class.getProtectionDomain().getCodeSource().getLocation().toURI());
   if(!Files.isRegularFile(target)||!target.toString().toLowerCase().endsWith(".jar"))throw new IOException("Could not locate installed mod JAR");
   Path pending=target.resolveSibling(target.getFileName()+".pending");
   HttpRequest download=HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofMinutes(2))
    .header("User-Agent","Core-Client-Updater").GET().build();
   HttpResponse<byte[]> file=HTTP.send(download,HttpResponse.BodyHandlers.ofByteArray());
   if(file.statusCode()!=200)throw new IOException("JAR download returned HTTP "+file.statusCode());
   String actual="sha256:"+HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(file.body()));
   if(!MessageDigest.isEqual(actual.getBytes(java.nio.charset.StandardCharsets.US_ASCII),digest.getBytes(java.nio.charset.StandardCharsets.US_ASCII)))
    throw new IOException("SHA-256 verification failed");
   Files.write(pending,file.body());
   launchInstaller(target,pending);
   STAGED.set(true);
   MESSAGE.set("Update "+tag+" ist geladen und geprüft. Bitte Minecraft vollständig beenden; die Mod wird dann ersetzt.");
  }catch(Exception e){
   String reason=e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();
   MESSAGE.set("Update-Prüfung fehlgeschlagen: "+reason);
   ClientCore.LOG.warn("Core Client update check failed",e);
  }
 }
 private static int versionBuild(String version){
  String[] parts=version.split("[.+-]");
  try{return parts.length>=3?Integer.parseInt(parts[2]):0;}catch(NumberFormatException e){return 0;}
 }
 private static void launchInstaller(Path target,Path pending)throws IOException{
  long pid=ProcessHandle.current().pid();
  if(System.getProperty("os.name").toLowerCase().contains("win")){
   Path script=target.resolveSibling("core-client-update.ps1");
   String backup=ps(target.resolveSibling(target.getFileName()+".backup").toString());
   String body="$ErrorActionPreference = 'Stop'\n$gamePid = "+pid+"\n$pending = '"+ps(pending.toString())+"'\n$target = '"+ps(target.toString())+"'\n$backup = '"+backup+"'\n"+
    "while (Get-Process -Id $gamePid -ErrorAction SilentlyContinue) { Start-Sleep -Seconds 2 }\n"+
    "for ($attempt = 0; $attempt -lt 30; $attempt++) {\n"+
    "  try {\n"+
    "    if (Test-Path -LiteralPath $target) { Copy-Item -LiteralPath $target -Destination $backup -Force }\n"+
    "    Move-Item -LiteralPath $pending -Destination $target -Force\n"+
    "    if (Test-Path -LiteralPath $backup) { Remove-Item -LiteralPath $backup -Force }\n"+
    "    Remove-Item -LiteralPath $PSCommandPath -Force; exit 0\n"+
    "  } catch { Start-Sleep -Seconds 2 }\n"+
    "}\n"+
    "if ((Test-Path -LiteralPath $backup) -and -not (Test-Path -LiteralPath $target)) { Move-Item -LiteralPath $backup -Destination $target -Force }\n"+
    "exit 1\n";
   Files.writeString(script,body);
   new ProcessBuilder("powershell.exe","-NoProfile","-ExecutionPolicy","Bypass","-WindowStyle","Hidden","-File",script.toString())
    .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
  }else{
   String command="while kill -0 "+pid+" 2>/dev/null; do sleep 2; done; "+
    "backup=\"$2.backup\"; for attempt in $(seq 1 30); do "+
    "cp -f -- \"$2\" \"$backup\" 2>/dev/null || true; "+
    "if mv -f -- \"$1\" \"$2\"; then rm -f -- \"$backup\"; exit 0; fi; "+
    "sleep 2; done; "+
    "if [ ! -e \"$2\" ] && [ -e \"$backup\" ]; then mv -- \"$backup\" \"$2\"; fi; exit 1";
   new ProcessBuilder("sh","-c",command,"core-client-updater",pending.toString(),target.toString())
    .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
  }
 }
 private static String ps(String value){return value.replace("'","''");}
}
