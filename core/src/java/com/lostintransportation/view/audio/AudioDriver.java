package com.lostintransportation.view.audio;

import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.utils.Disposable;
import com.lostintransportation.config.ViewSettings;

public class AudioDriver implements Disposable
{
    private final MusicTrackList trackList;
    private float volume = ViewSettings.MUSIC_DEFAULT_VOLUME;

    public AudioDriver(String... trackPaths) {
        this.trackList = new MusicTrackList(trackPaths);
    }

    /** Starts sequential background music playback.
    */
    public void playBackgroundMusicSequentially() {
        if (trackList.isEmpty()) return;
        startTrack(trackList::advanceNext);
    }

    /** Starts playback from a random track, continuing randomly on completion. */
    public void playBackgroundMusicRandomly() {
        if (trackList.isEmpty()) return;
        trackList.advanceRandom();
        startTrack(trackList::advanceRandom);
    }

    public void pause() {
        Music current = trackList.getCurrent();
        if (current != null) current.pause();
    }

    public void resume() {
        Music current = trackList.getCurrent();
        if (current != null && !current.isPlaying()) current.play();
    }

    public void stop() {
        Music current = trackList.getCurrent();
        if (current != null) current.stop();
    }

    public void setVolume(float volume) {
        this.volume = Math.max(0f, Math.min(1f, volume));
        Music current = trackList.getCurrent();
        if (current != null) current.setVolume(this.volume);
    }

    public float getVolume() { return volume; }

    @Override
    public void dispose() {
        trackList.dispose();
    }

    private void startTrack(Runnable advanceMode) {
        Music track = trackList.getCurrent();
        if (track == null) return;

        track.setVolume(volume);
        track.setLooping(false);
        track.setOnCompletionListener(m -> {
            advanceMode.run();
            startTrack(advanceMode);
        });
        track.play();
    }
}
