/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.ui;

import javax.sound.sampled.*;
import java.io.InputStream;
import java.io.ByteArrayInputStream;

/**
 * Manages background music playback, including play, pause, resume, stop,
 * volume control, and mute toggling.
 */
public class AudioManager {
    private Clip backgroundClip;
    private boolean isMuted = false;
    private float volume = 0.5f;
    private boolean wasPlayingBeforePause = false;

    /**
     * Constructs an AudioManager and loads the background music clip from the resource path.
     * Sets the clip to loop continuously and initializes volume.
     */
    public AudioManager() {
        try {
            InputStream audioStream = getClass().getResourceAsStream("/Sounds/music.wav");

            if (audioStream == null) {
                System.err.println("Music file not found!");
                return;
            }

            byte[] audioData = audioStream.readAllBytes();
            ByteArrayInputStream bais = new ByteArrayInputStream(audioData);

            AudioInputStream audioIn = AudioSystem.getAudioInputStream(bais);
            backgroundClip = AudioSystem.getClip();
            backgroundClip.open(audioIn);

            backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
            setVolume(volume);

        } catch (Exception e) {
            System.err.println("Error loading music: " + e.getMessage());
        }
    }

    /**
     * Starts playing the background music if not muted.
     */
    public void playBackgroundMusic() {
        if (backgroundClip != null && !isMuted) {
            backgroundClip.start();
        }
    }

    /**
     * Pauses the background music if it is currently playing.
     * Sets a flag to remember if music was playing before pause.
     */
    public void pauseBackgroundMusic() {
        if (backgroundClip != null && backgroundClip.isRunning()) {
            backgroundClip.stop();
            wasPlayingBeforePause = true;
        }
    }

    /**
     * Resumes playing the background music if it was playing before pause and not muted.
     */
    public void resumeBackgroundMusic() {
        if (backgroundClip != null && !isMuted && wasPlayingBeforePause) {
            backgroundClip.start();
            wasPlayingBeforePause = false;
        }
    }

    /**
     * Stops the background music and resets the clip position to the beginning.
     * Clears the flag for paused state.
     */
    public void stopBackgroundMusic() {
        if (backgroundClip != null) {
            backgroundClip.stop();
            backgroundClip.setFramePosition(0);
            wasPlayingBeforePause = false;
        }
    }

    /**
     * Sets the volume of the background music.
     *
     * @param volume the volume level (0.0 to 1.0)
     */
    public void setVolume(double volume) {
        float newVolume = (float) Math.max(0.0, Math.min(1.0, volume));
        this.volume = newVolume;

        if (backgroundClip != null && backgroundClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gainControl = (FloatControl) backgroundClip.getControl(FloatControl.Type.MASTER_GAIN);
            float dB = (float) (Math.log(newVolume) / Math.log(10.0) * 20.0);
            dB = Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), dB));
            gainControl.setValue(dB);
        }
    }

    /**
     * Toggles the mute state on or off.
     * Pauses the music when muting and resumes when unmuting.
     */
    public void toggleMute() {
        isMuted = !isMuted;
        if (isMuted) {
            pauseBackgroundMusic();
        } else {
            resumeBackgroundMusic();
        }
    }
}
