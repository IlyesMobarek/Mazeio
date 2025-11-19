package labyrinthe.modele;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;

/**
 * Gestionnaire audio simple pour jouer la musique de fond.
 */
public class AudioPlayer {

    private static MediaPlayer mediaPlayer;
    private static boolean isMuted = false;

    // Joue la musique en boucle
    public static void playTheme() {
        if (isMuted) return;

        try {
            if (mediaPlayer == null) {
                URL resource = AudioPlayer.class.getResource("/audio/MazeIoSong.mp3");
                if (resource == null) {
                    System.err.println("Audio introuvable : /audio/MazeIoSong.mp3");
                    return;
                }
                Media media = new Media(resource.toExternalForm());
                mediaPlayer = new MediaPlayer(media);
                mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE); // Boucle infinie
                mediaPlayer.setVolume(0.15); // Volume à 30%
            }

            if (mediaPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
                mediaPlayer.play();
            }

        } catch (Exception e) {
            System.err.println("Erreur lecture audio: " + e.getMessage());
        }
    }

    public static void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
    }

    public static void toggleMute() {
        isMuted = !isMuted;
        if (mediaPlayer != null) {
            mediaPlayer.setMute(isMuted);
        }
    }
}