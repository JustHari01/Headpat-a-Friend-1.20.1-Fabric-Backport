package dev.enjarai.headpats;

import dev.enjarai.headpats.config.ModConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import org.jetbrains.annotations.Nullable;
import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import dev.onyxstudios.cca.api.v3.component.tick.ClientTickingComponent;
import dev.onyxstudios.cca.api.v3.component.tick.ServerTickingComponent;

import java.util.UUID;

public class PettingComponent implements AutoSyncedComponent, ServerTickingComponent, ClientTickingComponent {
    // Non-persistent synced fields to keep track of states
    @Nullable
    private UUID petting;
    private java.lang.ref.WeakReference<PlayerEntity> activeTarget = new java.lang.ref.WeakReference<>(null);
    private int incomingPetters;

    // Client fields to keep track of animation
    public int prevPettingTicks;
    public int pettingTicks;
    public float prevPettingMultiplier;
    public float pettingMultiplier;
    public int prevPettedTicks;
    public int pettedTicks;
    public float prevPettedMultiplier;
    public float pettedMultiplier;

    private final PlayerEntity player;

    public PettingComponent(PlayerEntity player) {
        this.player = player;
    }

    @Override
    public void readFromNbt(NbtCompound tag) {
        // Nope!
    }

    @Override
    public void writeToNbt(NbtCompound tag) {
        // Don't need it :3
    }

    @Override
    public void applySyncPacket(PacketByteBuf buf) {
        if (buf.readBoolean()) {
            petting = buf.readUuid();
        } else {
            petting = null;
        }
        incomingPetters = buf.readInt();
    }

    @Override
    public void writeSyncPacket(PacketByteBuf buf, ServerPlayerEntity recipient) {
        buf.writeBoolean(petting != null);
        if (petting != null) {
            buf.writeUuid(petting);
        }
        buf.writeInt(incomingPetters);
    }



    @Override
    public boolean shouldSyncWith(ServerPlayerEntity recipient) {
        return net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(recipient, dev.enjarai.headpats.net.PettingC2SPacket.ID);
    }

    @Override
    public void serverTick() {
        if (petting != null && !canPet(activeTarget.get())) {
            stopPetting();
        }
    }

    @Override
    public void clientTick() {
        prevPettingTicks = pettingTicks;
        prevPettingMultiplier = pettingMultiplier;
        if (isPetting()) {
            pettingTicks++;
            pettingMultiplier += (1 - pettingMultiplier) * 0.3f;
        } else {
            pettingMultiplier -= pettingMultiplier * 0.3f;
            if (pettingMultiplier < 0.01f) {
                pettingMultiplier = 0;
                pettingTicks = 0;
            }
        }

        // Imagine clean code :clueless:
        prevPettedTicks = pettedTicks;
        prevPettedMultiplier = pettedMultiplier;
        if (isBeingPet()) {
            if (pettedTicks % 40 == 0 && ModConfig.INSTANCE.pettedPlayersPurr) {
                player.getWorld().playSound(player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_CAT_PURR,
                        SoundCategory.PLAYERS, 1f, player.getSoundPitch(), false);
            }

            pettedTicks++;
            pettedMultiplier += (1 - pettedMultiplier) * 0.3f;
        } else {
            pettedMultiplier -= pettedMultiplier * 0.3f;
            if (pettedMultiplier < 0.01f) {
                pettedMultiplier = 0;
                pettedTicks = 0;
            }
        }
    }

    private boolean canPet(PlayerEntity other) {
        return other != null && other != player && !other.isRemoved() && player.isAlive() && other.isAlive()
                && !player.isSpectator() && !other.isSpectator() && player.getWorld() == other.getWorld()
                && player.getMainHandStack().isEmpty() && player.squaredDistanceTo(other) < 2.25 && player.canSee(other);
    }

    public void startPetting(PlayerEntity other) {
        if (!canPet(other)) return;
        if (petting == null) {
            petting = other.getUuid();
            activeTarget = new java.lang.ref.WeakReference<>(other);
            Headpats.PETTING_COMPONENT.get(other).incomingPetters++;
            if (!player.getWorld().isClient) Headpats.PETTING_COMPONENT.sync(other);
            if (!player.getWorld().isClient) Headpats.PETTING_COMPONENT.sync(player);
        }
    }

    public void stopPetting() {
        if (petting != null) {
            PlayerEntity other = activeTarget.get();
            activeTarget.clear();
            if (other == null || !other.getUuid().equals(petting)) {
                other = player.getWorld().getPlayerByUuid(petting);
            }

            if (other != null) {
                var state = Headpats.PETTING_COMPONENT.get(other);
                state.incomingPetters = Math.max(0, state.incomingPetters - 1);
                if (!player.getWorld().isClient) Headpats.PETTING_COMPONENT.sync(other);
            }

            petting = null;
            if (!player.getWorld().isClient) Headpats.PETTING_COMPONENT.sync(player);
        }
    }

    public boolean isPetting() {
        return petting != null;
    }

    public boolean isBeingPet() {
        return incomingPetters > 0;
    }

    public boolean isPetting(@Nullable Entity player) {
        return petting != null && player != null && player.getUuid().equals(petting);
    }
}


