package com.example.myproject;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;

/**
 * 音效管理器：处理游戏中的各种音效。
 */
public class SoundManager implements Disposable {

    private Sound jumpSound;
    private Sound hitSound;
    private Sound scoreSound;
    private Sound backgroundMusic;
    
    private boolean enabled = true;
    private float volume = 1.0f;

    public SoundManager() {
        loadSounds();
    }

    private void loadSounds() {
        // 使用程序生成的音效，无需外部文件
        jumpSound = GeneratedSounds.createJumpSound();
        hitSound = GeneratedSounds.createHitSound();
        scoreSound = GeneratedSounds.createScoreSound();
        backgroundMusic = GeneratedSounds.createBackgroundMusic();
    }

    public void playJump() {
        if (enabled && jumpSound != null) {
            jumpSound.play(volume);
        }
    }

    public void playHit() {
        if (enabled && hitSound != null) {
            hitSound.play(volume);
        }
    }

    public void playScore() {
        if (enabled && scoreSound != null) {
            scoreSound.play(volume);
        }
    }

    public void playBackgroundMusic() {
        if (enabled && backgroundMusic != null) {
            backgroundMusic.loop(volume);
        }
    }

    public void stopBackgroundMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
        }
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            stopBackgroundMusic();
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setVolume(float volume) {
        this.volume = Math.max(0, Math.min(1, volume));
    }

    @Override
    public void dispose() {
        if (jumpSound != null) jumpSound.dispose();
        if (hitSound != null) hitSound.dispose();
        if (scoreSound != null) scoreSound.dispose();
        if (backgroundMusic != null) backgroundMusic.dispose();
    }
}