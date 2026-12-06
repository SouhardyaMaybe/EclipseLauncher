package dev.obsidianreborn.android.ui.launcher;

import kotlin.TuplesKt;
import kotlin.enums.EnumEntries;

/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX WARN: Unknown enum class pattern. Please report as an issue! */
/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
public final class Player3DAnimation {
    private static final /* synthetic */ EnumEntries $ENTRIES;
    private static final /* synthetic */ Player3DAnimation[] $VALUES;
    private final String displayName;
    public static final Player3DAnimation IDLE = new Player3DAnimation("IDLE", 0, "Reposo");
    public static final Player3DAnimation WAVE = new Player3DAnimation("WAVE", 1, "Saludar");
    public static final Player3DAnimation CLAP = new Player3DAnimation("CLAP", 2, "Aplaudir");
    public static final Player3DAnimation CHEER = new Player3DAnimation("CHEER", 3, "Celebrar");
    public static final Player3DAnimation DANCE = new Player3DAnimation("DANCE", 4, "Bailar");
    public static final Player3DAnimation ZOMBIE = new Player3DAnimation("ZOMBIE", 5, "Zombi");
    public static final Player3DAnimation SNEAK = new Player3DAnimation("SNEAK", 6, "Agacharse");
    public static final Player3DAnimation WALK = new Player3DAnimation("WALK", 7, "Caminar");

    private static final /* synthetic */ Player3DAnimation[] $values() {
        return new Player3DAnimation[]{IDLE, WAVE, CLAP, CHEER, DANCE, ZOMBIE, SNEAK, WALK};
    }

    static {
        Player3DAnimation[] player3DAnimationArr$values = $values();
        $VALUES = player3DAnimationArr$values;
        $ENTRIES = TuplesKt.enumEntries(player3DAnimationArr$values);
    }

    private Player3DAnimation(String str, int i, String str2) {
        this.displayName = str2;
    }

    public static EnumEntries getEntries() {
        return $ENTRIES;
    }

    public static Player3DAnimation valueOf(String str) {
        return (Player3DAnimation) Enum.valueOf(Player3DAnimation.class, str);
    }

    public static Player3DAnimation[] values() {
        return (Player3DAnimation[]) $VALUES.clone();
    }

    public final String getDisplayName() {
        return this.displayName;
    }
}
