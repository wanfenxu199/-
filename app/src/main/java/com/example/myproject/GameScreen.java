package com.example.myproject;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;

import java.util.Iterator;

/**
 * 游戏主屏幕:无尽跑酷。
 * - 玩家固定在左侧,只做纵向跳跃。
 * - 障碍物从右向左滚动,碰到即 Game Over。
 * - 按任意键/点屏幕跳跃;Game Over 后再点一次重新开始。
 * - 难度随分数提升:滚动变快、障碍间距变短。
 */
public class GameScreen implements Screen {

    private final MyGame game;
    private SpriteBatch batch;
    private BitmapFont font;

    // ===== 世界 =====
    private int viewW;
    private int viewH;
    private float groundY;     // 地面顶部 y

    private Player player;
    private final Array<Obstacle> obstacles = new Array<>();
    private final ParticleSystem particles = new ParticleSystem();
    private final SoundManager soundManager = new SoundManager();

    private float scrollSpeed = 280f;     // 当前滚动速度
    private float spawnTimer = 0f;
    private float nextSpawnInterval = 1.4f;

    private float distance = 0f;          // 跑过的距离(用于分数)
    private int score = 0;
    private int highScore = 0;

    private static final int STATE_RUNNING = 0;
    private static final int STATE_GAME_OVER = 1;
    private int state = STATE_RUNNING;

    // ===== 视觉 =====
    private float bgScroll = 0f;

    public GameScreen(MyGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        Pixel.init();
        batch = new SpriteBatch();
        font = new BitmapFont(); // 默认字体,够用

        viewW = Gdx.graphics.getWidth();
        viewH = Gdx.graphics.getHeight();
        groundY = viewH * 0.25f;

        player = new Player(viewW * 0.18f, groundY);
        highScore = game.loadHighScore();
        startGame();
    }

    private void startGame() {
        obstacles.clear();
        particles.clear();
        scrollSpeed = 280f;
        spawnTimer = 0f;
        nextSpawnInterval = 1.4f;
        distance = 0f;
        score = 0;
        state = STATE_RUNNING;
        player.reset();
        soundManager.playBackgroundMusic();
    }

    @Override
    public void render(float delta) {
        // 清屏(天空蓝)
        Gdx.gl.glClearColor(0.53f, 0.81f, 0.92f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        handleInput();

        if (state == STATE_RUNNING) {
            updateRunning(delta);
        } else {
            // Game Over 状态下世界保持静止
            player.update(delta);
        }

        draw();
    }

    private void handleInput() {
        boolean tapped = false;
        if (Gdx.input.justTouched()) {
            tapped = true;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                || Gdx.input.isKeyJustPressed(Input.Keys.UP)
                || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            tapped = true;
        }

        if (!tapped) return;

        // 音效开关（在游戏进行中按S键）
        if (Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            soundManager.setEnabled(!soundManager.isEnabled());
        }

        if (state == STATE_RUNNING) {
            if (player.jump()) {
                particles.addJumpDust(player.getX() + player.getWidth() / 2, player.getY());
                soundManager.playJump();
            }
        } else {
            // Game Over -> 重新开始
            startGame();
        }
    }

    private void updateRunning(float delta) {
        // 距离与分数
        distance += scrollSpeed * delta;
        int newScore = (int) (distance / 10f);
        if (newScore > score) {
            score = newScore;
        }

        // 难度递增:每 500 分提速
        scrollSpeed = 280f + Math.min(score / 8f, 260f); // 上限 540

        // 更新粒子系统
        particles.update(delta);

        // 玩家
        player.update(delta);

        // 背景滚动
        bgScroll -= scrollSpeed * delta;

        // 生成障碍
        spawnTimer += delta;
        if (spawnTimer >= nextSpawnInterval) {
            spawnTimer = 0f;
            spawnObstacle();
            // 间距随速度变短,但留出最小可通过时间
            float minGap = 0.8f;
            float maxGap = 1.6f;
            float t = (scrollSpeed - 280f) / 260f; // 0..1
            nextSpawnInterval = maxGap - (maxGap - minGap) * t;
            // 加一点随机
            nextSpawnInterval += (float) (Math.random() * 0.4 - 0.2);
            if (nextSpawnInterval < minGap) nextSpawnInterval = minGap;
        }

        // 更新障碍 + 碰撞
        Iterator<Obstacle> it = obstacles.iterator();
        while (it.hasNext()) {
            Obstacle o = it.next();
            o.update(delta, scrollSpeed);
            if (o.isOffScreenLeft()) {
                it.remove();
                continue;
            }
            if (player.bounds().overlaps(o.bounds())) {
                particles.addHitEffect(player.getX() + player.getWidth() / 2, player.getY() + player.getHeight() / 2);
                onPlayerDeath();
                break;
            }
        }
    }

    private void spawnObstacle() {
        // 随机生成矮柱或高柱
        float w = 24f + (float) (Math.random() * 16); // 24..40
        float h;
        double r = Math.random();
        if (r < 0.5) {
            h = 28f + (float) (Math.random() * 16); // 矮
        } else if (r < 0.85) {
            h = 48f + (float) (Math.random() * 16); // 中
        } else {
            h = 64f + (float) (Math.random() * 16); // 高
        }
        obstacles.add(new Obstacle(viewW + 40f, groundY, w, h));
    }

    private void onPlayerDeath() {
        player.kill();
        state = STATE_GAME_OVER;
        soundManager.playHit();
        soundManager.stopBackgroundMusic();
        if (score > highScore) {
            highScore = score;
            game.saveHighScore(highScore);
        }
    }

    private void draw() {
        batch.begin();

        // 远景云(随背景慢速移动)
        drawClouds();

        // 天空渐变
        for (int y = 0; y < groundY; y += 4) {
            float factor = (float) y / groundY;
            Color sky = new Color(
                0.53f + (0.8f - 0.53f) * factor,
                0.81f + (0.95f - 0.81f) * factor,
                0.92f + (1f - 0.92f) * factor,
                1f
            );
            Pixel.draw(batch, 0, y, viewW, 4, sky);
        }
        
        // 地面
        Pixel.draw(batch, 0, 0, viewW, groundY, Color.valueOf("6ab04c"));
        
        // 地面细节：草地纹理
        for (float x = 0; x < viewW; x += 8) {
            float grassHeight = 3f + (float) Math.sin(x * 0.1f + bgScroll * 0.01f) * 2f;
            Pixel.draw(batch, x, groundY - grassHeight, 2, grassHeight, Color.valueOf("90ee90"));
        }
        
        // 地面主体
        Pixel.draw(batch, 0, groundY + 6, viewW, groundY - 6, Color.valueOf("558b2f"));
        
        // 地面纹理（滚动效果）
        float stripe = 40f;
        float off = bgScroll % stripe;
        for (float x = off; x < viewW; x += stripe) {
            // 土壤纹理
            Pixel.draw(batch, x, groundY + 6, 3, groundY - 6, Color.valueOf("3e7c17"));
            // 石头
            if (Math.random() > 0.7f) {
                Pixel.draw(batch, x + 5, groundY + 8, 4, 4, Color.valueOf("8b7355"));
            }
        }

        // 粒子效果
        particles.draw(batch);

        // 玩家
        player.draw(batch);

        // 障碍
        for (Obstacle o : obstacles) {
            o.draw(batch);
        }

        // 分数
        font.setColor(Color.WHITE);
        font.getData().setScale(2f);
        font.draw(batch, "SCORE " + score, 20, viewH - 20);
        font.getData().setScale(1.5f);
        font.draw(batch, "HIGH " + highScore, 20, viewH - 70);
        
        // 音效开关提示
        if (score > 0 && score % 50 == 0) {
            font.getData().setScale(1f);
            font.setColor(Color.YELLOW);
            font.draw(batch, "SOUND: " + (soundManager.isEnabled() ? "ON" : "OFF"), viewW - 120, viewH - 20);
        }

        if (state == STATE_GAME_OVER) {
            // 半透明遮罩
            Pixel.draw(batch, 0, 0, viewW, viewH, new Color(0, 0, 0, 0.5f));
            font.getData().setScale(3f);
            String msg = "GAME OVER";
            float w = font.draw(batch, msg, 0, 0).width; // 仅用于测量会留痕,改用布局
            // 简单居中:用 GlyphLayout
            com.badlogic.gdx.graphics.g2d.GlyphLayout layout =
                    new com.badlogic.gdx.graphics.g2d.GlyphLayout(font, msg);
            font.draw(batch, msg, (viewW - layout.width) / 2f, viewH * 0.6f);

            font.getData().setScale(1.8f);
            com.badlogic.gdx.graphics.g2d.GlyphLayout hint =
                    new com.badlogic.gdx.graphics.g2d.GlyphLayout(font, "TAP TO RESTART");
            font.draw(batch, "TAP TO RESTART",
                    (viewW - hint.width) / 2f, viewH * 0.45f);
        }

        batch.end();
    }

    private void drawClouds() {
        // 多层云，不同速度营造景深
        drawCloudLayer(viewH * 0.75f, 320f, new Color(1f, 1f, 1f, 0.8f));
        drawCloudLayer(viewH * 0.8f, 280f, new Color(1f, 1f, 1f, 0.6f));
        drawCloudLayer(viewH * 0.85f, 240f, new Color(1f, 1f, 1f, 0.4f));
    }

    private void drawCloudLayer(float baseY, float speed, Color color) {
        float stripe = 300f;
        float off = (bgScroll * (speed / 280f)) % stripe;
        
        // 不同形状的云
        for (float x = off; x < viewW + stripe; x += stripe) {
            // 云朵1：大云
            Pixel.draw(batch, x, baseY, 100, 30, color);
            Pixel.draw(batch, x + 20, baseY + 10, 60, 25, color);
            Pixel.draw(batch, x + 40, baseY + 20, 40, 20, color);
            
            // 云朵2：小云
            if (x + stripe * 0.7f < viewW + stripe) {
                Pixel.draw(batch, x + stripe * 0.7f, baseY + 15, 70, 20, color);
                Pixel.draw(batch, x + stripe * 0.7f + 15, baseY + 25, 40, 15, color);
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        viewW = width;
        viewH = height;
        groundY = viewH * 0.25f;
        if (player != null) {
            player.reset();
            player = new Player(viewW * 0.18f, groundY);
        }
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (font != null) font.dispose();
        Pixel.dispose();
        particles.clear();
        soundManager.dispose();
    }
}
