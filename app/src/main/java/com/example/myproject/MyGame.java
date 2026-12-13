package com.example.myproject;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

/**
 * libGDX Game 类实现,管理屏幕切换。
 */
public class MyGame extends Game {

    private static final String HIGH_SCORE_FILE = "highscore.txt";
    private int highScore = 0;

    @Override
    public void create() {
        setScreen(new GameScreen(this));
        loadHighScore();
    }

    /** 读取本地保存的最高分 */
    public int loadHighScore() {
        try {
            FileHandle file = Gdx.files.local(HIGH_SCORE_FILE);
            if (file.exists()) {
                String content = file.readString();
                highScore = Integer.parseInt(content.trim());
            }
        } catch (Exception e) {
            // 文件不存在或格式错误,使用默认值 0
        }
        return highScore;
    }

    /** 保存最高分到本地 */
    public void saveHighScore(int score) {
        try {
            FileHandle file = Gdx.files.local(HIGH_SCORE_FILE);
            file.writeString(String.valueOf(score), false);
            highScore = score;
        } catch (Exception e) {
            // 保存失败,不影响游戏运行
        }
    }

    /** 获取当前最高分 */
    public int getHighScore() {
        return highScore;
    }
}
