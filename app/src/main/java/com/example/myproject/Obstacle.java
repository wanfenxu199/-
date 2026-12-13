package com.example.myproject;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

/**
 * 障碍物:从屏幕右侧出现,向左移动,玩家碰到即死。
 * 有两种:矮柱(地面)和高柱(需要跳过)。
 */
public class Obstacle {

    private float x;
    private float y;
    private final float width;
    private final float height;

    public Obstacle(float x, float groundY, float width, float height) {
        this.x = x;
        this.width = width;
        this.height = height;
        this.y = groundY; // 坐在地面
    }

    public void update(float delta, float scrollSpeed) {
        x -= scrollSpeed * delta;
    }

    public void draw(SpriteBatch batch) {
        // 障碍物主体（渐变效果）
        Color baseColor = Color.valueOf("8d99ae");
        Color topColor = Color.valueOf("adb5bd");
        Color sideColor = Color.valueOf("6c757d");
        
        // 主体（横向渐变）
        for (int i = 0; i < width; i += 4) {
            float factor = (float) i / width;
            Color c = new Color(
                baseColor.r + (topColor.r - baseColor.r) * factor,
                baseColor.g + (topColor.g - baseColor.g) * factor,
                baseColor.b + (topColor.b - baseColor.b) * factor,
                1f
            );
            Pixel.draw(batch, x + i, y, 4, height, c);
        }
        
        // 顶部高光
        Pixel.draw(batch, x, y + height - 4, width, 4, topColor);
        
        // 左侧暗边（增加立体感）
        Pixel.draw(batch, x, y, 4, height, sideColor);
        
        // 右侧高光
        Pixel.draw(batch, x + width - 4, y, 2, height, Color.WHITE);
        
        // 添加纹理细节
        if (height > 20) {
            // 垂直纹理线条
            for (int i = 8; i < width - 8; i += 12) {
                Pixel.draw(batch, x + i, y + 4, 2, height - 8, new Color(1f, 1f, 1f, 0.1f));
            }
        }
    }

    public Rectangle bounds() {
        return new Rectangle(x + 2, y + 2, width - 4, height - 4);
    }

    public boolean isOffScreenLeft() {
        return x + width < -50f;
    }

    public float getX() {
        return x;
    }

    public float getWidth() {
        return width;
    }
}
