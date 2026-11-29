package com.cubedrip;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

/**
 * Összekapcsolt Discord / Telegram névjegy. A játékos maga adja meg (nincs hivatalos
 * Discord/Telegram bejelentkezés), a többiek egy Discord / Telegram kinézetű kártyán látják.
 */
public record SocialProfile(Platform platform, String displayName, String username, String bio,
                            String link, String tag1, String tag2, int status, int banner,
                            int tag1Color, int tag2Color, boolean premium) {

    public enum Platform { NONE, DISCORD, TELEGRAM }

    /** Discord: online / tétlen / ne zavarj / offline. Telegram: online / nemrég / rég nem. */
    public static final int STATUS_COUNT = 4;

    public static final int MAX_NAME = 32, MAX_USER = 32, MAX_BIO = 190, MAX_LINK = 64, MAX_TAG = 20;

    public static final SocialProfile EMPTY = new SocialProfile(Platform.NONE, "", "", "", "", "", "",
            0, 0xFF5865F2, 0xFF9B59B6, 0xFFE91E63, false);

    public static final PacketCodec<ByteBuf, SocialProfile> PACKET_CODEC = PacketCodec.ofStatic(
            (buf, p) -> {
                buf.writeByte(p.platform.ordinal());
                PacketCodecs.STRING.encode(buf, p.displayName);
                PacketCodecs.STRING.encode(buf, p.username);
                PacketCodecs.STRING.encode(buf, p.bio);
                PacketCodecs.STRING.encode(buf, p.link);
                PacketCodecs.STRING.encode(buf, p.tag1);
                PacketCodecs.STRING.encode(buf, p.tag2);
                buf.writeByte(p.status);
                buf.writeInt(p.banner);
                buf.writeInt(p.tag1Color);
                buf.writeInt(p.tag2Color);
                buf.writeBoolean(p.premium);
            },
            buf -> {
                int pl = buf.readByte();
                String dn = PacketCodecs.STRING.decode(buf);
                String un = PacketCodecs.STRING.decode(buf);
                String bio = PacketCodecs.STRING.decode(buf);
                String link = PacketCodecs.STRING.decode(buf);
                String t1 = PacketCodecs.STRING.decode(buf);
                String t2 = PacketCodecs.STRING.decode(buf);
                int st = buf.readByte();
                int banner = buf.readInt();
                int c1 = buf.readInt();
                int c2 = buf.readInt();
                boolean prem = buf.readBoolean();
                Platform[] all = Platform.values();
                return new SocialProfile(all[Math.floorMod(pl, all.length)], dn, un, bio, link, t1, t2,
                        st, banner, c1, c2, prem);
            });

    public boolean linked() {
        return platform != Platform.NONE && !username.isBlank();
    }

    /** Hossz-korlátok, formázókódok és sortörések kiszűrése (szerver és kliens is futtatja). */
    public SocialProfile sanitized() {
        return new SocialProfile(platform == null ? Platform.NONE : platform,
                clean(displayName, MAX_NAME, false), clean(username, MAX_USER, false).replace(" ", ""),
                clean(bio, MAX_BIO, true), clean(link, MAX_LINK, false),
                clean(tag1, MAX_TAG, false), clean(tag2, MAX_TAG, false),
                Math.floorMod(status, STATUS_COUNT), banner | 0xFF000000,
                tag1Color | 0xFF000000, tag2Color | 0xFF000000, premium);
    }

    private static String clean(String s, int max, boolean allowNewline) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length() && b.length() < max; i++) {
            char c = s.charAt(i);
            if (c == '§') continue;
            if (c == '\n' && allowNewline) {
                b.append(c);
                continue;
            }
            if (Character.isISOControl(c)) continue;
            b.append(c);
        }
        return b.toString().strip();
    }

    public SocialProfile withPlatform(Platform p) {
        return new SocialProfile(p, displayName, username, bio, link, tag1, tag2, status, banner, tag1Color, tag2Color, premium);
    }

    public SocialProfile withDisplayName(String v) {
        return new SocialProfile(platform, v, username, bio, link, tag1, tag2, status, banner, tag1Color, tag2Color, premium);
    }

    public SocialProfile withUsername(String v) {
        return new SocialProfile(platform, displayName, v, bio, link, tag1, tag2, status, banner, tag1Color, tag2Color, premium);
    }

    public SocialProfile withBio(String v) {
        return new SocialProfile(platform, displayName, username, v, link, tag1, tag2, status, banner, tag1Color, tag2Color, premium);
    }

    public SocialProfile withLink(String v) {
        return new SocialProfile(platform, displayName, username, bio, v, tag1, tag2, status, banner, tag1Color, tag2Color, premium);
    }

    public SocialProfile withTag1(String v) {
        return new SocialProfile(platform, displayName, username, bio, link, v, tag2, status, banner, tag1Color, tag2Color, premium);
    }

    public SocialProfile withTag2(String v) {
        return new SocialProfile(platform, displayName, username, bio, link, tag1, v, status, banner, tag1Color, tag2Color, premium);
    }

    public SocialProfile withStatus(int v) {
        return new SocialProfile(platform, displayName, username, bio, link, tag1, tag2, v, banner, tag1Color, tag2Color, premium);
    }

    public SocialProfile withBanner(int v) {
        return new SocialProfile(platform, displayName, username, bio, link, tag1, tag2, status, v, tag1Color, tag2Color, premium);
    }

    public SocialProfile withTagColors(int c1, int c2) {
        return new SocialProfile(platform, displayName, username, bio, link, tag1, tag2, status, banner, c1, c2, premium);
    }

    public SocialProfile withPremium(boolean v) {
        return new SocialProfile(platform, displayName, username, bio, link, tag1, tag2, status, banner, tag1Color, tag2Color, v);
    }
}
