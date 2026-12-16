package theforgotten.sound;

import theforgotten.model.Settings;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class Sound {

    public static final String MENU_MUSIC = "BackGroundMusic(ExceptFights)";
    public static final String FIGHT_MUSIC = "EnemyandBossBackgroundSound";
    public static final String SELECT_MUSIC = "CharacterSelectionBackgroundSound";
    public static final String CLICK = "ButtonClickSound";
    public static final String MAP_STEP = "MapNodeSelectingSound";
    public static final String HEAL = "HealthReplenishSound";
    public static final String ENEMY_ENTERS = "EnemyorBossEnteringSound";
    public static final String ENEMY_HITS = "EnemyorBossHitSound";
    public static final String SWORD = "KnightAndThiefAttackSound";
    public static final String SPELL = "SorcererAttackSound";
    public static final String BLOCK = "BlockSoundEffect";
    public static final String MANA = "ManaSound";
    public static final String DIED = "YouDiedSceneSound";
    public static final String WON = "YouWonSceneSound";

    private static final String[] EFFECTS = {
            CLICK, MAP_STEP, HEAL, ENEMY_ENTERS, ENEMY_HITS, SWORD, SPELL, BLOCK, MANA, DIED, WON
    };

    private final Settings settings;
    private final Map<String, AudioClip> clips = new HashMap<>();
    private MediaPlayer music;
    private String musicName = "";

    public Sound(Settings settings) {
        this.settings = settings;
        for (String name : EFFECTS) {
            String address = address(name);
            if (address == null) {
                continue;
            }
            try {
                clips.put(name, new AudioClip(address));
            } catch (MediaException e) {
                System.err.println("could not load the sound " + name + ": " + e.getMessage());
            }
        }
    }

    private String address(String name) {
        URL url = Sound.class.getResource("/sound/" + name + ".mp3");
        if (url == null) {
            System.err.println("missing sound " + name);
            return null;
        }
        return url.toExternalForm();
    }

    public void play(String name) {
        AudioClip clip = clips.get(name);
        if (clip != null) {
            clip.play(effectsVolume());
        }
    }

    public void playMusic(String name) {
        if (name.equals(musicName)) {
            return;
        }
        stopMusic();
        musicName = name;
        String address = address(name);
        if (address == null) {
            return;
        }
        try {
            music = new MediaPlayer(new Media(address));
            music.setCycleCount(MediaPlayer.INDEFINITE);
            music.setVolume(musicVolume());
            music.play();
        } catch (MediaException e) {
            System.err.println("could not play the music " + name + ": " + e.getMessage());
            music = null;
        }
    }

    public void stopMusic() {
        if (music != null) {
            music.stop();
            music.dispose();
            music = null;
        }
        musicName = "";
    }

    public void updateVolume() {
        if (music != null) {
            music.setVolume(musicVolume());
        }
    }

    private double musicVolume() {
        return settings.getVolume(Settings.SOUND) * settings.getVolume(Settings.MUSIC);
    }

    private double effectsVolume() {
        return settings.getVolume(Settings.SOUND) * settings.getVolume(Settings.EFFECTS);
    }
}
