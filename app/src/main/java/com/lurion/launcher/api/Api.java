package com.nexion.launcher.api;

public class Api {
    public static final String SERVER_NAME = "Brasil City Roleplay";
    public static final String SERVER_HOST = "190.102.40.7";
    public static final int SERVER_PORT = 7828;

    private static final String RAW_CONFIG_URL =
        "https://raw.githubusercontent.com/modslucas63-dev/Brasil-City-Roleplay/main/config/";

    /*
     * Pacote-base que já estava configurado no projeto original.
     * Ainda precisa ser validado/substituído pelo pacote oficial do Brasil City.
     */
    public static final String GAME_CACHE_ZIP =
        "https://github.com/modslucas63-dev/Brasil-City-Updates/releases/download/game-files-v1/brasilcity-game-files.zip";

    public static final String UPDATE_JSON = RAW_CONFIG_URL + "game_update.json";
    public static final String SERVERS_JSON = RAW_CONFIG_URL + "servers.json";

    /*
     * Diretório externo específico do aplicativo. Em Android 11+ ele pode ser
     * gravado sem READ/WRITE/MANAGE_EXTERNAL_STORAGE.
     */
    public static final String STORAGE_ROOT = "/storage/emulated/0/Android/data/com.nexion.online/files";
    public static final String GAME_CACHE_PATH = STORAGE_ROOT + "/";
    public static final String GAME_INSTALL_PATH = GAME_CACHE_PATH + "downloand/";
    public static final String GAME_TEXDB_PATH = GAME_CACHE_PATH + "texdb/";

    public static final String FTEAM_FILE = GAME_CACHE_PATH + "fteam.txt";
    public static final String VERSION_FILE = GAME_CACHE_PATH + "version.txt";

    public static final String DISCORD_URL = "https://discord.gg/jhjGy2g8q";

    // Link provisório: substituir pelo canal oficial do Brasil City quando informado.
    public static final String YOUTUBE_URL = "https://www.youtube.com/";

    public static final String CLIENT_LOCK_URL = RAW_CONFIG_URL + "lock.json";

    // Manifesto de atualização do próprio launcher.
    public static final String LAUNCHER_UPDATE_URL = RAW_CONFIG_URL + "launcher_update.json";

    public static String getUpdateUrl(String version) {
        return GAME_CACHE_ZIP;
    }

    public static String gameArchiveEntryPath(String name, boolean wrapped) {
        String path = name.replace('\\', '/');
        while (path.startsWith("./")) {
            path = path.substring(2);
        }
        if (wrapped && path.startsWith("files/")) {
            return path.substring("files/".length());
        }
        return path;
    }

    public static java.io.File findGameDataFile() {
        java.io.File root = new java.io.File(GAME_CACHE_PATH);
        java.io.File wrappedRoot = new java.io.File(root, "files");
        if (new java.io.File(wrappedRoot, "texdb").isDirectory()) {
            moveLegacyDirectoryContents(wrappedRoot, root);
        }

        java.io.File textureFolder = new java.io.File(root, "texdb/gta3");
        java.io.File nestedFolder = new java.io.File(textureFolder, "New Folder");
        if (nestedFolder.isDirectory() &&
                !hasGameData(new java.io.File(textureFolder, "gta3.etc.dat"))) {
            moveLegacyDirectoryContents(nestedFolder, textureFolder);
        }

        java.io.File image = new java.io.File(root, "texdb/gta3.img");
        boolean hasTextures = hasGameData(new java.io.File(textureFolder, "gta3.etc.dat")) ||
                hasGameData(new java.io.File(textureFolder, "gta3.dxt.dat")) ||
                hasGameData(new java.io.File(textureFolder, "gta3.pvr.dat")) ||
                hasGameData(new java.io.File(textureFolder, "gta3.unc.dat"));
        return hasGameData(image) && hasTextures ? image : null;
    }

    private static boolean hasGameData(java.io.File file) {
        return file.isFile() && file.length() > 0L;
    }

    private static void moveLegacyDirectoryContents(java.io.File source, java.io.File destination) {
        java.io.File[] children = source.listFiles();
        if (children == null) {
            return;
        }

        for (java.io.File child : children) {
            java.io.File target = new java.io.File(destination, child.getName());

            if (!target.exists() && child.renameTo(target)) {
                continue;
            }

            if (child.isDirectory()) {
                if (!target.exists()) {
                    target.mkdirs();
                }
                if (target.isDirectory()) {
                    moveLegacyDirectoryContents(child, target);
                }
            } else if (target.isFile() && target.length() == 0L && child.length() > 0L) {
                target.delete();
                child.renameTo(target);
            }
        }

        java.io.File[] remaining = source.listFiles();
        if (remaining != null && remaining.length == 0) {
            source.delete();
        }
    }

    public static boolean isStorageAvailable() {
        java.io.File gameDir = new java.io.File(GAME_CACHE_PATH);
        if (!gameDir.exists() && !gameDir.mkdirs()) {
            return false;
        }
        return gameDir.isDirectory() && gameDir.canWrite();
    }
}
