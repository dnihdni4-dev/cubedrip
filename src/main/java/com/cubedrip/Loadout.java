package com.cubedrip;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

/** Amit egy játékos épp visel. "" = nincs semmi abban a slotban. */
public record Loadout(String hat, String sword, String back, String aura) {

    public static final Loadout EMPTY = new Loadout("", "", "", "");

    public static final PacketCodec<ByteBuf, Loadout> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, Loadout::hat,
            PacketCodecs.STRING, Loadout::sword,
            PacketCodecs.STRING, Loadout::back,
            PacketCodecs.STRING, Loadout::aura,
            Loadout::new
    );

    public String get(Cosmetics.Category cat) {
        return switch (cat) {
            case HAT -> hat;
            case SWORD -> sword;
            case BACK -> back;
            case AURA -> aura;
            case EMOTE -> "";
        };
    }

    public Loadout with(Cosmetics.Category cat, String id) {
        return switch (cat) {
            case HAT -> new Loadout(id, sword, back, aura);
            case SWORD -> new Loadout(hat, id, back, aura);
            case BACK -> new Loadout(hat, sword, id, aura);
            case AURA -> new Loadout(hat, sword, back, id);
            case EMOTE -> this;
        };
    }

    /** Ismeretlen / rossz id-k kiszűrése (pl. régi config vagy csaló kliens). */
    public Loadout sanitized() {
        return new Loadout(
                clean(hat, Cosmetics.Category.HAT),
                clean(sword, Cosmetics.Category.SWORD),
                clean(back, Cosmetics.Category.BACK),
                clean(aura, Cosmetics.Category.AURA));
    }

    private static String clean(String id, Cosmetics.Category cat) {
        return Cosmetics.isValid(id, cat) ? id : "";
    }
}
