package com.example.myproject;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

/**
 * 玩家角色:固定在屏幕左侧,只做纵向运动。
 * 点击屏幕或按空格 -> 起跳;落地后才能再次起跳。
 */
public class Player {

    // ===== 物理 =====
    private static final float GRAVITY = -2000f;      // 像素/秒^2
    private static final float JUMP_VELOCITY = 720f;   // 起跳速度
    private static final float RUN_SPEED = 320f;       // 仅用于动画,实际世界移动在 GameScreen 中体现

    // ===== 位置与尺寸 =====
    private float x;           // 屏幕坐标(左下角)
    private float y;
    private final float width = 32f;
    private final float height = 48f;

    // ===== 运动状态 =====
    private float velocityY = 0f;
    private boolean onGround = true;
    private boolean dead = false;

    // ===== 地面高度(世界坐标) =====
    private final float groundY;

    // ===== 动画 =====
    private float runTime = 0f;   // 用于摆腿动画

    public Player(float startX, float groundY) {
        this.x = startX;
        this.groundY = groundY;
        this.y = groundY;
    }

    public void update(float delta) {
        runTime += delta;

        // 重力
        velocityY += GRAVITY * delta;
        y += velocityY * delta;

        // 落地
        if (y <= groundY) {
            y = groundY;
            velocityY = 0f;
            onGround = true;
        } else {
            onGround = false;
        }
    }

    /** 跳跃(仅在地面时有效) 返回是否成功跳跃 */
    public boolean jump() {
        if (onGround && !dead) {
            velocityY = JUMP_VELOCITY;
            onGround = false;
            return true;
        }
        return false;
    }

    public void draw(SpriteBatch batch) {
        // 走路动画
        float walkCycle = (float) Math.sin(runTime * 8f) * 0.3f;
        float legOffset = 0f;
        float armOffset = 0f;
        
        if (onGround) {
            legOffset = walkCycle * 8f;
            armOffset = -walkCycle * 6f;
        } else {
            // 跳跃时收腿
            legOffset = -8f;
            armOffset = 6f;
        }

        // 阴影（仅在地面上）
        if (onGround && !dead) {
            float shadowScale = 1f - (y - groundY) / 100f;
            shadowScale = Math.max(0.5f, shadowScale);
            Pixel.draw(batch, x + 8, groundY + 2, 16, 4, new Color(0, 0, 0, 0.3f * shadowScale));
        }

        // 身体颜色（死亡变暗）
        Color bodyColor = dead ? Color.valueOf("cc0044") : Color.valueOf("ff006e");
        Color shirtColor = dead ? Color.valueOf("1a5490") : Color.valueOf("3a86ff");
        
        // 腿部动画
        Pixel.draw(batch, x + 8, y + 0 + legOffset, 8, 16, shirtColor);
        Pixel.draw(batch, x + 16, y + 0 - legOffset, 8, 16, shirtColor);
        
        // 脚（仅在地面时显示）
        if (onGround && !dead) {
            float footX1 = x + 8 + (walkCycle > 0 ? 2 : -2);
            float footX2 = x + 16 + (walkCycle < 0 ? 2 : -2);
            Pixel.draw(batch, footX1, y - 2, 6, 4, Color.valueOf("2d3436"));
            Pixel.draw(batch, footX2, y - 2, 6, 4, Color.valueOf("2d3436"));
        }
        
        // 身体
        Pixel.draw(batch, x + 8, y + 12, 16, 20, bodyColor);
        
        // 手臂（摆动）
        Pixel.draw(batch, x + 2, y + 16 + armOffset, 6, 12, shirtColor);
        Pixel.draw(batch, x + 24, y + 16 - armOffset, 6, 12, shirtColor);
        
        // 头部
        Pixel.draw(batch, x + 8, y + 28, 16, 16, Color.valueOf("ffeaa7"));
        
        // 眼睛（死亡时变X）
        if (!dead) {
            // 正常眼睛
            Pixel.draw(batch, x + 12, y + 34, 4, 4, Color.WHITE);
            Pixel.draw(batch, x + 16, y + 34, 4, 4, Color.WHITE);
            Pixel.draw(batch, x + 13, y + 35, 2, 2, Color.BLACK);
            Pixel.draw(batch, x + 17, y + 35, 2, 2, Color.BLACK);
        } else {
            // 死亡X眼睛
            Pixel.draw(batch, x + 12, y + 34, 6, 2, Color.RED);
            Pixel.draw(batch, x + 12, y + 36, 2, 6, Color.RED);
            Pixel.draw(batch, x + 16, y + 34, 6, 2, Color.RED);
            Pixel.draw(batch, x + 18, y + 36, 2, 6, Color.RED);
        }
        
        // 嘴巴（跳跃时张嘴）
        if (!onGround && !dead) {
            Pixel.draw(batch, x + 14, y + 40, 4, 2, Color.BLACK);
        } else if (!dead) {
            Pixel.draw(batch, x + 14, y + 40, 4, 1, Color.BLACK);
        }
    }

    /** 玩家的碰撞盒(略小于绘制尺寸,手感更好) */
    public Rectangle bounds() {
        return new Rectangle(x + 6, y + 2, width - 12, height - 4);
    }

    public void kill() {
        dead = true;
    }

    public void reset() {
        y = groundY;
        velocityY = 0f;
        onGround = true;
        dead = false;
    }

    public boolean isDead() {
        return dead;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }
}
