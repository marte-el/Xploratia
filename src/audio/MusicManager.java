package audio;

import javax.sound.sampled.*;
import java.util.Objects;

public class MusicManager implements Runnable {

    public static Clip xploratia = loadMusic("Xploratia"); // 82 sec
    public Thread musicThread = setMusicThread();
    private static boolean hasToStopThread = false;


    public MusicManager() {

    }

    private static Clip loadMusic(String name) {
        Clip clip = null;
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(Objects.requireNonNull(MusicManager.class.getResource("/music/" + name + ".wav")));
            clip = AudioSystem.getClip();
            clip.open(audioStream);
            audioStream.close();
        } catch (Exception e) {
            System.err.println("Can't open audio: " + name + "\n" + e);
        }
        if (clip == null) System.err.println("Clip of audio " + name + " is null");
        return clip;
    }

    public static void setHasToStopThread() {
        MusicManager.hasToStopThread = true;
    }

    private Thread setMusicThread() {
        Thread t = new Thread(this);
        t.setDaemon(true);
        return t;
    }

    public void startThread() {
        musicThread.start();
    }

    private static void startMusic() {
        xploratia.setFramePosition(0);
        xploratia.start();
    }

    private static void stopMusic() {
        xploratia.setFramePosition(0);
        xploratia.stop();
    }

    @Override
    public void run() {
        boolean start = true;
        long lastTimeStarted = 0;
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        while (!hasToStopThread) {
            if ((start || System.currentTimeMillis() - lastTimeStarted > 90000) && !xploratia.isRunning()) {

                startMusic();
                lastTimeStarted = System.currentTimeMillis();

                start = false;
            }

            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
