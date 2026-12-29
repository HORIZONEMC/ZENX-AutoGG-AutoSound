package dev.zenx.autogg;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

public final class ZenxConfig {
    public boolean autoGg = true;
    public boolean autoSound = true;
    public String ggMessage = "gg";
    public String endKeywords = "won the game,game over,victory,you win";
    public String matchStartKeywords = "starting in,game starts,match started,round started,prepare to fight";
    public float soundPitch = 1.6f;

    public List<String> keywords() {
        return Arrays.stream(endKeywords.split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).map(String::toLowerCase).toList();
    }

    public List<String> startKeywords() {
        return Arrays.stream(matchStartKeywords.split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).map(String::toLowerCase).toList();
    }

    public void load(Path path) {
        if (!Files.exists(path)) return;
        Properties p = new Properties();
        try (var in = Files.newInputStream(path)) {
            p.load(in);
            autoGg = Boolean.parseBoolean(p.getProperty("autoGg", "true"));
            autoSound = Boolean.parseBoolean(p.getProperty("autoSound", "true"));
            ggMessage = p.getProperty("ggMessage", "gg");
            endKeywords = p.getProperty("endKeywords", "won the game,game over,victory,you win");
            matchStartKeywords = p.getProperty("matchStartKeywords", "starting in,game starts,match started,round started,prepare to fight");
            soundPitch = Math.max(0.5f, Math.min(2.0f, Float.parseFloat(p.getProperty("soundPitch", "1.6"))));
        } catch (IOException | NumberFormatException e) {
            ZenxAutoClient.LOGGER.error("Could not load ZENX config", e);
        }
    }

    public void save(Path path) {
        Properties p = new Properties();
        p.setProperty("autoGg", Boolean.toString(autoGg));
        p.setProperty("autoSound", Boolean.toString(autoSound));
        p.setProperty("ggMessage", ggMessage);
        p.setProperty("endKeywords", endKeywords);
        p.setProperty("matchStartKeywords", matchStartKeywords);
        p.setProperty("soundPitch", Float.toString(soundPitch));
        try {
            Files.createDirectories(path.getParent());
            try (var out = Files.newOutputStream(path)) { p.store(out, "ZENX AutoGG + AutoSound"); }
        } catch (IOException e) {
            ZenxAutoClient.LOGGER.error("Could not save ZENX config", e);
        }
    }
}
