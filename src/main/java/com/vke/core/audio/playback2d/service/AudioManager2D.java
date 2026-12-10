package com.vke.core.audio.playback2d.service;

import com.vke.api.assets.AssetHandle;
import com.vke.api.audio.playback.PlayingAudio;
import com.vke.api.services2.Service;
import com.vke.core.Identifier;
import com.vke.core.audio.clip.AudioClip;

import java.io.IOException;

public interface AudioManager2D extends Service {
    PlayingAudio play(AudioClip audio) throws IOException;
    PlayingAudio play(AssetHandle<AudioClip> audio) throws IOException;
    PlayingAudio play(Identifier audio) throws IOException;
    PlayingAudio play(String audio) throws IOException;

    void setVolume(float volume);
    float getVolume();
}
