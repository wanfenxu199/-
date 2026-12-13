package com.example.myproject;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;

/**
 * 粒子系统：用于跳跃灰尘、碰撞火花等效果。
 */
public class ParticleSystem {

    public static class Particle {
        float x, y;
        float vx, vy;
        float size;
        float lifetime;
        float maxLifetime;
        Color color;

        public Particle(float x, float y, float vx, float vy, float size, Color color, float lifetime) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.size = size;
            this.color = color;
            this.lifetime = lifetime;
            this.maxLifetime = lifetime;
        }

        public boolean update(float delta) {
            x += vx * delta;
            y += vy * delta;
            vy += 500f * delta; // 重力
            lifetime -= delta;
            return lifetime > 0;
        }

        public void draw(SpriteBatch batch) {
            float alpha = lifetime / maxLifetime;
            Color c = new Color(color.r, color.g, color.b, alpha);
            Pixel.draw(batch, x, y, size, size, c);
        }
    }

    private final Array<Particle> particles = new Array<>();

    public void addJumpDust(float x, float y) {
        // 跳跃时的灰尘效果
        for (int i = 0; i < 8; i++) {
            float angle = MathUtils.random(0, MathUtils.PI * 2);
            float speed = MathUtils.random(50, 150);
            float vx = (float) Math.cos(angle) * speed;
            float vy = (float) Math.sin(angle) * speed + 100f;
            particles.add(new Particle(
                x + MathUtils.random(-5, 5),
                y,
                vx, vy,
                MathUtils.random(3, 6),
                new Color(0.6f, 0.5f, 0.3f, 1f),
                0.3f + MathUtils.random() * 0.3f
            ));
        }
    }

    public void addHitEffect(float x, float y) {
        // 碰撞时的火花效果
        for (int i = 0; i < 12; i++) {
            float angle = MathUtils.random(0, MathUtils.PI * 2);
            float speed = MathUtils.random(100, 300);
            float vx = (float) Math.cos(angle) * speed;
            float vy = (float) Math.sin(angle) * speed;
            particles.add(new Particle(
                x, y,
                vx, vy,
                MathUtils.random(2, 5),
                new Color(1f, 0.3f + MathUtils.random() * 0.5f, 0f, 1f),
                0.2f + MathUtils.random() * 0.2f
            ));
        }
    }

    public void update(float delta) {
        for (int i = particles.size - 1; i >= 0; i--) {
            if (!particles.get(i).update(delta)) {
                particles.removeIndex(i);
            }
        }
    }

    public void draw(SpriteBatch batch) {
        for (Particle p : particles) {
            p.draw(batch);
        }
    }

    public void clear() {
        particles.clear();
    }
}