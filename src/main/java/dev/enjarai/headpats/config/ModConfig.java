package dev.enjarai.headpats.config;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import com.google.gson.*;
public class ModConfig {
 private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("headpats.json");
 private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
 public static final ModConfig INSTANCE=load();
 public float firstPersonSwayStrength=1f;
 public boolean pettedPlayersPurr=false;
 private static ModConfig load(){
  try{
   if(Files.exists(FILE)){
    var value=JSON.fromJson(Files.readString(FILE),ModConfig.class);
    if(value!=null)return value;
   }else{var config=new ModConfig();config.save();return config;}
  }catch(Exception e){dev.enjarai.headpats.Headpats.LOGGER.warn("Cannot load headpats.json",e);}
  return new ModConfig();
 }
 public void save(){
  try{Files.writeString(FILE,JSON.toJson(this));}
  catch(Exception e){dev.enjarai.headpats.Headpats.LOGGER.warn("Cannot save headpats.json",e);}
 }
}
