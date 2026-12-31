package dev.enjarai.headpats.net;
import dev.enjarai.headpats.Headpats;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.networking.v1.PacketSender;

public final class PettingC2SPacket {
 public static final Identifier ID=Headpats.id("petting");
 public static boolean send(int id){
  if(!ClientPlayNetworking.canSend(ID))return false;
  var buf=PacketByteBufs.create(); buf.writeInt(id); ClientPlayNetworking.send(ID,buf);
  return true;
 }
 public static void handle(MinecraftServer server,ServerPlayerEntity player,ServerPlayNetworkHandler handler,PacketByteBuf buf,PacketSender sender){
  if(buf.readableBytes()!=4)return;
  int id=buf.readInt();
  server.execute(()->{
   if(server.getPlayerManager().getPlayer(player.getUuid())!=player)return;
   var state=Headpats.PETTING_COMPONENT.get(player);
   if(id==-1)state.stopPetting();
   else if(player.getWorld().getEntityById(id) instanceof PlayerEntity target)state.startPetting(target);
  });
 }
}

