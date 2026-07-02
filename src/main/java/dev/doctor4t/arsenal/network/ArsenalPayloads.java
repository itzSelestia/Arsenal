package dev.doctor4t.arsenal.network;

import dev.doctor4t.arsenal.Arsenal;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public final class ArsenalPayloads {
    private ArsenalPayloads() {
    }

    public record HoldWeapon(boolean holding) implements CustomPayload {
        public static final Id<HoldWeapon> ID = new Id<>(Arsenal.id("hold_weapon"));
        public static final PacketCodec<RegistryByteBuf, HoldWeapon> CODEC = PacketCodec.tuple(
                PacketCodecs.BOOLEAN, HoldWeapon::holding, HoldWeapon::new);

        @Override
        public Id<HoldWeapon> getId() {
            return ID;
        }
    }

    public record SwapWeapon() implements CustomPayload {
        public static final SwapWeapon INSTANCE = new SwapWeapon();
        public static final Id<SwapWeapon> ID = new Id<>(Arsenal.id("swap_weapon"));
        public static final PacketCodec<RegistryByteBuf, SwapWeapon> CODEC = PacketCodec.unit(INSTANCE);

        @Override
        public Id<SwapWeapon> getId() {
            return ID;
        }
    }

    public record SwapInventory(int slotId) implements CustomPayload {
        public static final Id<SwapInventory> ID = new Id<>(Arsenal.id("swap_inventory"));
        public static final PacketCodec<RegistryByteBuf, SwapInventory> CODEC = PacketCodec.tuple(
                PacketCodecs.VAR_INT, SwapInventory::slotId, SwapInventory::new);

        @Override
        public Id<SwapInventory> getId() {
            return ID;
        }
    }

    public record Sweep(int color, int shadowColor, double x, double y, double z) implements CustomPayload {
        public static final Id<Sweep> ID = new Id<>(Arsenal.id("sweep"));
        public static final PacketCodec<RegistryByteBuf, Sweep> CODEC = PacketCodec.tuple(
                PacketCodecs.INTEGER, Sweep::color,
                PacketCodecs.INTEGER, Sweep::shadowColor,
                PacketCodecs.DOUBLE, Sweep::x,
                PacketCodecs.DOUBLE, Sweep::y,
                PacketCodecs.DOUBLE, Sweep::z,
                Sweep::new);

        @Override
        public Id<Sweep> getId() {
            return ID;
        }
    }
}
