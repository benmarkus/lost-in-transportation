package com.lostintransportation.view.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.utils.Disposable;

import java.util.Random;

/**
 * Stores and lazily loads a list of music tracks, serving {@link Music} objects
 * to {@link AudioDriver} on demand. Contains no playback logic.
 */
public class MusicTrackList implements Disposable
{
    private final String[] paths;
    private final Music[]  tracks;
    private final Random   rng = new Random();

    private int currentIndex = 0;

    public MusicTrackList(String... paths) {
        this.paths  = paths;
        this.tracks = new Music[paths.length];
    }

    /** Advances the index sequentially, wrapping back to 0 after the last track. */
    public void advanceNext() {
        if (isEmpty()) return;
        currentIndex = (currentIndex + 1) % paths.length;
    }

    /** Moves to a random index, never the same as the current one (unless size == 1). */
    public void advanceRandom() {
        if (paths.length <= 1) return;
        int next;
        do { next = rng.nextInt(paths.length); } while (next == currentIndex);
        currentIndex = next;
    }

    /**
     * Returns the {@link Music} object at the current index, loading it if needed.
     * Returns {@code null} if the file does not exist.
     */
    public Music getCurrent() {
        return load(currentIndex);
    }

    @Override
    public void dispose() {
        for (int i = 0; i < tracks.length; i++) {
            if (tracks[i] != null) {
                tracks[i].dispose();
                tracks[i] = null;
            }
        }
    }

    public int  currentIndex() { return currentIndex; }
    public int  size()         { return paths.length; }
    public boolean isEmpty()   { return paths.length == 0; }


    private Music load(int index) {
        if (tracks[index] == null) {
            String path = paths[index];
            if (!Gdx.files.internal(path).exists()) {
                Gdx.app.log("MusicTrackList", "File not found, skipping: " + path);
                return null;
            }
            tracks[index] = Gdx.audio.newMusic(Gdx.files.internal(path));
        }
        return tracks[index];
    }
}
