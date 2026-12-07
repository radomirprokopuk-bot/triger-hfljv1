package com.example.triggerbot;

public final class TriggerBotConfig {
    private TriggerBotConfig() {}

    public enum TargetMode { PLAYERS_ONLY, ALL_MOBS }

    /** PLAYERS_ONLY - тільки гравці, ALL_MOBS - усі живі мобі. */
    public static TargetMode targetMode = TargetMode.PLAYERS_ONLY;

    /** Мінімальна заповненість шкали перезарядки (0.95 = 95%). */
    public static float minCooldown = 0.95f;

    /** Не бити, поки гравець використовує предмет (щит, лук, їжа). */
    public static boolean pauseWhileUsingItem = true;

    /** Не бити гравців зі своєї команди. */
    public static boolean ignoreTeammates = true;
}
