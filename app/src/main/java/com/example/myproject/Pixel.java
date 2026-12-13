package com.example.myproject;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * 像素块绘制工具:用一个 1x1 白色像素 Texture,配合 batch.setColor()
 * 实现任意颜色、任意尺寸的方块绘制,无需美术资源。
 */
public final class Pixel {

    private static Texture pixel;

    private Pixel() {
    }

    public static void init() {
        if (pixel != null) return;
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        pixel = new Texture(pm);
        pm.dispose();
    }

    public static void dispose() {
        if (pixel != null) {
            pixel.dispose();
            pixel = null;
        }
    }

    public static void draw(SpriteBatch batch, float x, float y, float w, float h, Color color) {
        Color old = batch.getColor();
        batch.setColor(color);
        batch.draw(pixel, x, y, w, h);
        batch.setColor(old);
    }
}
