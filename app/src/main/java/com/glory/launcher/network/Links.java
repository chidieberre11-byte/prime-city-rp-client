package com.glory.launcher.network;

import com.glory.game.BuildConfig;
import com.google.gson.annotations.SerializedName;

public class Links {

    // Global Project URLs & Config
    public static final String MANIFEST_URL = "https://primecity.chidieberre11.workers.dev/launcher/manifest.json";
    public static final String TELEGRAM_CHANNEL = "https://primecity.chidieberre11.workers.dev";
    public static final String TELEGRAM_GROUP = "https://primecity.chidieberre11.workers.dev";
    public static final String TELEGRAM_SUPPORT = "https://primecity.chidieberre11.workers.dev";
    public static final String TELEGRAM_TUTORIAL = "https://primecity.chidieberre11.workers.dev";
    public static final String TELEGRAM_SHOP = "https://primecity.chidieberre11.workers.dev";
    public static final String APARAT = "https://primecity.chidieberre11.workers.dev";
    public static final String DISCORD = "https://discord.gg/UXfdpv5dE";
    public static final String IG = "https://primecity.chidieberre11.workers.dev";
    public static final String SITE = "https://primecity.chidieberre11.workers.dev";
    public static final String WEBSITE = SITE;
    public static final String FORUM = "https://primecity.chidieberre11.workers.dev";
    public static final String SERVER_IP = "188.127.241.74";
    public static final int SERVER_PORT = 2712;

    // Supabase Auth - we go put real project URL and anon key later
    public static final String SUPABASE_URL = "https://kgcshnmamggrckjidnbz.supabase.co";
    public static final String SUPABASE_ANON_KEY = "sb_publishable_YF3mclarKq20civ5Qj5EUQ_ROBqc0aP";

    @SerializedName("URL_CLIENT")
    private String URL_CLIENT;
    @SerializedName("URL_GAME_FILES")
    private String URL_GAME_FILES;
    @SerializedName("URL_GAME_FILES_UPD")
    private String URL_GAME_FILES_UPDATE;
    @SerializedName("URL_VK")
    private String URL_VK;
    @SerializedName("URL_DISCORD")
    private String URL_DISCORD;
    @SerializedName("URL_YOUTUBE")
    private String URL_YOUTUBE;
    @SerializedName("URL_FORUM")
    private String URL_FORUM;
    @SerializedName("URL_DONATE")
    private String URL_DONATE;
    @SerializedName("clientVersionCode")
    private Integer targetClientVersion = BuildConfig.VERSION_CODE;
    @SerializedName("gameFilesVersionCode")
    private Integer targetGameFilesVersion;

    public Links() { }

    public final Integer getTargetClientVersion() {
        return targetClientVersion;
    }

    public final Integer getTargetGameFilesVersion() {
        return targetGameFilesVersion;
    }

    public final String getUrlClient() {
        return URL_CLIENT;
    }
    public final String getUrlFiles() {
        return URL_GAME_FILES;
    }
    public final String getUrlFilesUpdate() {
        return URL_GAME_FILES_UPDATE;
    }
    public final String getUrlForum() {
        return URL_FORUM;
    }
    public final String getUrlDonate() {
        return URL_DONATE;
    }
    public final String getUrlVKontakte() {
        return URL_VK;
    }
    public final String getUrlDiscord() {
        return URL_DISCORD;
    }
    public final String getUrlYoutube() {
        return URL_YOUTUBE;
    }
}
