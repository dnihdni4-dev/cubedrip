package com.cubedrip;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

/** Amit egy játékos épp visel. "" = nincs semmi abban a slotban. */
public record Loadout(String hat, String back, String aura, String clothes) {

    public static final Loadout EMPTY = new Loadout("", "", "", "");

    public static final PacketCodec<ByteBuf, Loadout> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, Loadout::hat,
            PacketCodecs.STRING, Loadout::back,
            PacketCodecs.STRING, Loadout::aura,
            PacketCodecs.STRING, Loadout::clothes,
            Loadout::new
    );

    public String get(Cosmetics.Category cat) {
        return switch (cat) {
            case HAT -> hat;
            case BACK -> back;
            case AURA -> aura;
            case CLOTHING -> clothes;
            case EMOTE -> "";
        };
    }

    public Loadout with(Cosmetics.Category cat, String id) {
        return switch (cat) {
            case HAT -> new Loadout(id, back, aura, clothes);
            case BACK -> new Loadout(hat, id, aura, clothes);
            case AURA -> new Loadout(hat, back, id, clothes);
            case CLOTHING -> new Loadout(hat, back, aura, id);
            case EMOTE -> this;
        };
    }

    public Loadout sanitized() {
        return new Loadout(
                clean(hat, Cosmetics.Category.HAT),
                clean(back, Cosmetics.Category.BACK),
                clean(aura, Cosmetics.Category.AURA),
                clean(clothes, Cosmetics.Category.CLOTHING));
    }

    private static String clean(String id, Cosmetics.Category cat) {
        return Cosmetics.isValid(id, cat) ? id : "";
    }
}
