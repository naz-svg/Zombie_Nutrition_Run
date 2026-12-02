package com.example.zombienutritionrun;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;

import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Random;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
public class GameView extends View implements Runnable {

    private Thread thread;
    private boolean running = false;
    private boolean gameEnded = false;
    private boolean isPaused = false;
    private Rect pauseBtnRect = new Rect();
    private Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean pauseHandled = false;

    private Bitmap roadBitmap;
    private float roadOffset = 0;
    private final int UI_TOP = 130;
    private Bitmap player1, player2;
    private Bitmap zombie1, zombie2;
    private Bitmap broccoli, carrot, eggplant, salad, zucchini;
    private Bitmap grapes, orange, pear, lemon;

    private Bitmap butter, cheese, milk;
    private Bitmap chicken, eggMedium, steak, ham;
    private Bitmap breadLoaf, grainsRice, grainsPasta, grainsCereal;

    private Bitmap doughnut, cupcake, cookieChocolateChip, shake, iceCream;

    private Bitmap coffin, zombie_stand, garbage, toxic;

    private Player player = new Player();
    private GameManager gm = new GameManager();

    private ArrayList<FoodItem> foods = new ArrayList<>();
    private ArrayList<Obstacle> obstacles = new ArrayList<>();

    private Random r = new Random();

    private long lastSpawn = 0;
    private float touchX;

    private float touchY;

    private Canvas currentCanvas;

    private float gameSpeed = 8f;
    private long gameStartTime = System.currentTimeMillis();

    private int animFrame = 0;
    private long lastAnimTime = 0;



    private String[][] items = {
            {"Protein", "chicken"},
            {"Protein", "egg_medium"},
            {"Protein", "steak"},
            {"Protein", "ham"},

            {"Vegetables", "broccoli"},
            {"Vegetables", "carrot"},
            {"Vegetables", "eggplant"},
            {"Vegetables", "salad"},
            {"Vegetables", "zucchini"},

            {"Dairy", "butter"},
            {"Dairy", "cheese"},
            {"Dairy", "milk"},

            {"Fruits", "grapes"},
            {"Fruits", "orange"},
            {"Fruits", "pear"},
            {"Fruits", "lemon"},

            {"Grains", "bread_loaf"},
            {"Grains", "rice"},
            {"Grains", "grains_pasta"},
            {"Grains", "cereal"}
    };

    public GameView(Context c) {
        super(c);
        p.setTextAlign(Paint.Align.CENTER);

        SharedPreferences playerSP = c.getSharedPreferences("player", Context.MODE_PRIVATE);
        player.character = playerSP.getString("character", "adventurer");

        roadBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.road);

        if (player.character.equals("soldier")) {
            player1 = BitmapFactory.decodeResource(getResources(), R.drawable.soldier_walk1);
            player2 = BitmapFactory.decodeResource(getResources(), R.drawable.soldier_walk2);

        } else if (player.character.equals("female")) {
            player1 = BitmapFactory.decodeResource(getResources(), R.drawable.female_walk1);
            player2 = BitmapFactory.decodeResource(getResources(), R.drawable.female_walk2);

        } else if (player.character.equals("player")) {
            player1 = BitmapFactory.decodeResource(getResources(), R.drawable.player_walk1);
            player2 = BitmapFactory.decodeResource(getResources(), R.drawable.player_walk2);

        } else {
            player1 = BitmapFactory.decodeResource(getResources(), R.drawable.adventurer_walk1);
            player2 = BitmapFactory.decodeResource(getResources(), R.drawable.adventurer_walk2);
        }
        zombie1 = BitmapFactory.decodeResource(getResources(), R.drawable.zombie_walk1);
        zombie2 = BitmapFactory.decodeResource(getResources(), R.drawable.zombie_walk2);
        broccoli = BitmapFactory.decodeResource(getResources(), R.drawable.broccoli);
        carrot = BitmapFactory.decodeResource(getResources(), R.drawable.carrot);
        eggplant = BitmapFactory.decodeResource(getResources(), R.drawable.eggplant);
        salad = BitmapFactory.decodeResource(getResources(), R.drawable.salad);
        zucchini = BitmapFactory.decodeResource(getResources(), R.drawable.zucchini);

        grapes = BitmapFactory.decodeResource(getResources(), R.drawable.grapes);
        orange = BitmapFactory.decodeResource(getResources(), R.drawable.orange);
        pear = BitmapFactory.decodeResource(getResources(), R.drawable.pear);
        lemon = BitmapFactory.decodeResource(getResources(), R.drawable.lemon);

        chicken = BitmapFactory.decodeResource(getResources(), R.drawable.chicken);
        eggMedium = BitmapFactory.decodeResource(getResources(), R.drawable.egg_medium);
        steak = BitmapFactory.decodeResource(getResources(), R.drawable.steak);
        ham = BitmapFactory.decodeResource(getResources(), R.drawable.ham);

        breadLoaf = BitmapFactory.decodeResource(getResources(), R.drawable.bread_loaf);
        grainsRice = BitmapFactory.decodeResource(getResources(), R.drawable.rice);
        grainsPasta = BitmapFactory.decodeResource(getResources(), R.drawable.grains_pasta);
        grainsCereal = BitmapFactory.decodeResource(getResources(), R.drawable.cereal);

        doughnut = BitmapFactory.decodeResource(getResources(), R.drawable.doughnut);
        cupcake = BitmapFactory.decodeResource(getResources(), R.drawable.cupcake);
        cookieChocolateChip = BitmapFactory.decodeResource(getResources(), R.drawable.cookie_chocolate_chip);
        shake = BitmapFactory.decodeResource(getResources(), R.drawable.shake);
        iceCream = BitmapFactory.decodeResource(getResources(), R.drawable.ice_cream_bar_01);

        butter = BitmapFactory.decodeResource(getResources(), R.drawable.butter);
        cheese = BitmapFactory.decodeResource(getResources(), R.drawable.cheese);
        milk = BitmapFactory.decodeResource(getResources(), R.drawable.milk);

        coffin = BitmapFactory.decodeResource(getResources(), R.drawable.coffin);
        zombie_stand = BitmapFactory.decodeResource(getResources(), R.drawable.zombie_stand);
        garbage = BitmapFactory.decodeResource(getResources(), R.drawable.garbage);
        toxic = BitmapFactory.decodeResource(getResources(), R.drawable.toxic);


        resumeGame();
    }

    public void resumeGame() {
        if (running || gameEnded) return;
        running = true;
        thread = new Thread(this);
        thread.start();
    }

    public void pauseGame() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {

            postInvalidate();

            try {
                Thread.sleep(isPaused ? 120 : 30);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);

        currentCanvas = c;

        int w = getWidth();
        int h = getHeight();

        updateGameSpeed();

        // =====================
        // DRAW GAME WORLD
        // =====================
        drawBackground(c, w, h);

        if (!isPaused) {
            updateObjects(w, h);
            player.updateAction();
        }

        checkGameEnd();

        drawCharacters(c, w, h);

        // =====================
        // UI ALWAYS LAST (STABLE)
        // =====================
        drawUI(c, w, h);

        // =====================
        // PAUSE POPUP (ONLY VISUAL)
        // =====================
        if (isPaused) {
            drawPausePopup(c, w, h);
            drawUI(c, w, h);
            return;
        }
    }
    private Bitmap getFoodBitmap(String name) {
        switch (name) {
            case "broccoli": return broccoli;
            case "carrot": return carrot;
            case "eggplant": return eggplant;
            case "salad": return salad;
            case "zucchini": return zucchini;

            case "grapes": return grapes;
            case "orange": return orange;
            case "pear": return pear;
            case "lemon": return lemon;

            case "chicken": return chicken;
            case "egg_medium": return eggMedium;
            case "steak": return steak;
            case "ham": return ham;

            case "butter": return butter;
            case "cheese": return cheese;
            case "milk": return milk;

            case "bread_loaf": return breadLoaf;
            case "rice": return grainsRice;
            case "grains_pasta": return grainsPasta;
            case "cereal": return grainsCereal;

            case "doughnut": return doughnut;
            case "cupcake": return cupcake;
            case "cookie_chocolate_chip": return cookieChocolateChip;
            case "shake": return shake;
            case "ice_cream_bar_01": return iceCream;
        }
        return null;
    }

    private Bitmap getObstacleBitmap(String name) {
        switch (name) {
            case "coffin":
                return coffin;
            case "zombie_stand":
                return zombie_stand;
            case "toxic":
                return toxic;
            case "garbage":
                return garbage;
        }
        return null;
    }

    private void updateGameSpeed() {
        long elapsed = System.currentTimeMillis() - gameStartTime;

        gameSpeed = 10f + (elapsed / 4000f) * 1.5f;

        if (gameSpeed > 28f) {
            gameSpeed = 28f;
        }
    }

    private void drawBackground(Canvas c, int w, int h) {
        if (roadBitmap != null) {

            Bitmap scaledRoad = Bitmap.createScaledBitmap(roadBitmap, w, h, false);

            roadOffset += gameSpeed;

            if (roadOffset >= h) {
                roadOffset = 0;
            }

            c.drawBitmap(scaledRoad, 0, roadOffset - h, null);
            c.drawBitmap(scaledRoad, 0, roadOffset, null);
        }
    }

    private float getLaneX(int lane, int w, float y, int h) {
        float progress = y / h;
        float centerX = w / 2f;

        float topGap = w * 0.10f;
        float bottomGap = w * 0.27f;
        float gap = topGap + (bottomGap - topGap) * progress;

        if (lane == 0) return centerX - gap;
        if (lane == 2) return centerX + gap;
        return centerX;
    }

    private void drawUI(Canvas c, int w, int h) {

        int topOffset = 130;

        // 🔥 IMPORTANT: reset paint every frame (fix mission jitter)
        p.reset();
        p.setAntiAlias(true);
        p.setTextAlign(Paint.Align.CENTER);

        // =====================
        // MISSION BOX
        // =====================
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.rgb(20, 20, 25));

        c.drawRoundRect(25, topOffset, w - 25, topOffset + 90, 18, 18, p);

        p.setColor(Color.YELLOW);
        p.setTextSize(28);
        c.drawText(
                "MISSION: COLLECT " + gm.currentMission.toUpperCase(),
                w / 2f,
                topOffset + 33,
                p
        );

        p.setColor(Color.WHITE);
        p.setTextSize(24);
        c.drawText(
                "Score: " + gm.score + "   Coins: " + gm.coins,
                w / 2f,
                topOffset + 70,
                p
        );

        // =====================
        // SIDE BARS
        // =====================
        drawSideBar(c, 30, h / 2 - 130, 55, 330, gm.health,
                Color.rgb(80, 220, 70), "❤", "HEALTH");

        drawSideBar(c, w - 85, h / 2 - 130, 55, 330, gm.zombie,
                Color.rgb(230, 40, 40), "☠", "ZOMBIE");

        // =====================
        // PAUSE BUTTON
        // =====================
        int btnSize = 120;

        int left = w - btnSize - 40;
        int top = h - btnSize - 80;

        pauseBtnRect.set(left, top, left + btnSize, top + btnSize);

// background
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.argb(200, 30, 30, 30));
        c.drawRoundRect(left, top, left + btnSize, top + btnSize, 30, 30, p);

// border
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(4);
        p.setColor(Color.rgb(255, 140, 0));
        c.drawRoundRect(left, top, left + btnSize, top + btnSize, 30, 30, p);

// =====================
// FULL SIZE ICON (IMPORTANT PART)
// =====================
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.WHITE);
        p.setTextAlign(Paint.Align.CENTER);

// 🔥 BESARKAN FONT FULL BUTTON
        p.setTextSize(btnSize * 0.75f); // 👈 KEY FIX

        String text = isPaused ? "▶" : "⏸";

// center perfect
        Paint.FontMetrics fm = p.getFontMetrics();
        float textY = top + btnSize / 2f - (fm.ascent + fm.descent) / 2f;

        c.drawText(
                text,
                left + btnSize / 2f,
                textY,
                p
        );
    }

    private void drawPausePopup(Canvas c, int w, int h) {

        p.reset();
        p.setAntiAlias(true);
        p.setTextAlign(Paint.Align.CENTER);

        float boxW = w * 0.6f;
        float boxH = h * 0.15f;

        float boxLeft = (w - boxW) / 2f;
        float boxTop = (h - boxH) / 2f;

        // orange box
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.rgb(255, 140, 0));
        c.drawRoundRect(boxLeft, boxTop, boxLeft + boxW, boxTop + boxH, 40, 40, p);

        // white border
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(5);
        p.setColor(Color.WHITE);
        c.drawRoundRect(boxLeft, boxTop, boxLeft + boxW, boxTop + boxH, 40, 40, p);

        // text
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.WHITE);
        p.setTextSize(70);

        c.drawText(
                "PAUSED",
                w / 2f,
                boxTop + boxH / 2f + 25,
                p
        );
    }
    private void drawSideBar(Canvas c, int x, int y, int bw, int bh, int value, int color, String icon, String label) {
        p.setColor(Color.rgb(10, 10, 10));
        c.drawRoundRect(x - 8, y - 45, x + bw + 8, y + bh + 65, 28, 28, p);

        p.setColor(Color.rgb(25, 25, 25));
        c.drawCircle(x + bw / 2f, y - 18, 35, p);

        p.setColor(color);
        p.setTextSize(32);
        c.drawText(icon, x + bw / 2f, y - 7, p);

        p.setColor(Color.rgb(35, 35, 35));
        c.drawRoundRect(x, y, x + bw, y + bh, 25, 25, p);

        float fill = bh * Math.max(0, Math.min(value, 100)) / 100f;

        p.setColor(color);
        c.drawRoundRect(
                x + 7,
                y + bh - fill + 7,
                x + bw - 7,
                y + bh - 7,
                18,
                18,
                p
        );

        p.setColor(Color.WHITE);
        p.setTextSize(20);
        c.drawText(label, x + bw / 2f, y + bh + 28, p);

        p.setColor(color);
        p.setTextSize(22);
        c.drawText(value + "%", x + bw / 2f, y + bh + 55, p);
    }

    private void drawCharacters(Canvas c, int w, int h) {
        float playerY = h - 210 + player.jumpOffset;
        float playerX = getLaneX(player.lane, w, playerY, h);

        long now = System.currentTimeMillis();

        if (now - lastAnimTime > 200) {
            animFrame = 1 - animFrame;
            lastAnimTime = now;
        }

        Bitmap currentPlayer = animFrame == 0 ? player1 : player2;
        Bitmap currentZombie = animFrame == 0 ? zombie1 : zombie2;

        if (currentZombie != null && gm.zombie <= 80) {
            float zombieX = playerX;
            float zombieGap = 70 + (gm.zombie * 3.8f);
            float zombieY = playerY + zombieGap;

            int alpha;
            if (gm.zombie > 50) alpha = 80;
            else if (gm.zombie > 25) alpha = 160;
            else alpha = 255;

            Paint zombiePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            zombiePaint.setAlpha(alpha);

            int zombieSize = 180 + (50 - Math.min(gm.zombie, 50));

            Bitmap scaledZombie = Bitmap.createScaledBitmap(currentZombie, zombieSize, zombieSize, false);
            c.drawBitmap(scaledZombie, zombieX - zombieSize / 2f, zombieY - zombieSize / 2f, zombiePaint);
        }

        if (currentPlayer != null) {
            Bitmap scaledPlayer = Bitmap.createScaledBitmap(currentPlayer, 150, 200, false);
            c.drawBitmap(scaledPlayer, playerX - 75, playerY - 75, null);
        } else {
            p.setTextSize(80);
            c.drawText("🏃", playerX, playerY, p);
        }
    }

    private void updateObjects(int w, int h) {
        long now = System.currentTimeMillis();

        long spawnDelay = Math.max(800, (long) (1300 - gameSpeed * 8));

        if (now - lastSpawn > spawnDelay) {
            lastSpawn = now;

            int lane = r.nextInt(3);
            float spawnY = h * 0.18f;

            boolean spawnObstacle = r.nextInt(6) == 0;

            if (spawnObstacle) {
                String[] obstacleTypes = {
                        "coffin",
                        "zombie_stand",
                        "toxic",
                        "garbage"

                };

                obstacles.add(new Obstacle(
                        lane,
                        spawnY,
                        obstacleTypes[r.nextInt(obstacleTypes.length)]
                ));
            } else {
                String[] it = items[r.nextInt(items.length)];
                boolean junk = r.nextInt(5) == 0;

                String[] junkFoods = {
                        "doughnut",
                        "cupcake",
                        "cookie_chocolate_chip",
                        "shake",
                        "ice_cream_bar_01"
                };

                String icon = junk ? junkFoods[r.nextInt(junkFoods.length)] : it[1];

                foods.add(new FoodItem(
                        lane,
                        spawnY,
                        junk ? "Junk" : it[0],
                        icon,
                        junk
                ));
            }
        }

        float speed = gameSpeed;

        for (int i = foods.size() - 1; i >= 0; i--) {
            FoodItem f = foods.get(i);
            f.y += speed;

            float progress = f.y / h;
            float itemX = getLaneX(f.lane, w, f.y, h);

            int iconSize = (int) (22 + progress * 45);
            Bitmap bmp = getFoodBitmap(f.icon);

            if (bmp != null) {
                int size = (int) (60 + progress * 140);

                Bitmap scaled = Bitmap.createScaledBitmap(bmp, size, size, false);
                currentCanvas.drawBitmap(
                        scaled,
                        itemX - size / 2f,
                        f.y - size / 2f,
                        null
                );
            }

            if (!player.jumping && f.y > h - 210 && f.y < h - 120 && f.lane == player.lane) {
                if (f.junk) {

                    gm.wrong();

                } else if (f.category.equals(gm.currentMission)) {

                    gm.correct();

                    if (gm.healthy % 5 == 0) {
                        gm.generateNewMission();
                        vibrateMissionChange();
                    }

                } else {

                    gm.collectWrongHealthyFood();
                }

                foods.remove(i);
            } else if (f.y > h + 100) {
                foods.remove(i);
            }
        }

        for (int i = obstacles.size() - 1; i >= 0; i--) {
            Obstacle o = obstacles.get(i);
            o.y += speed;

            float progress = o.y / h;
            float x = getLaneX(o.lane, w, o.y, h);

            Bitmap bmp = getObstacleBitmap(o.type);

            if (bmp != null) {
                int size = (int) (70 + progress * 150);

                Bitmap scaled = Bitmap.createScaledBitmap(bmp, size, size, false);

                currentCanvas.drawBitmap(
                        scaled,
                        x - size / 2f,
                        o.y - size / 2f,
                        null
                );
            }

            if (!player.jumping && o.y > h - 210 && o.y < h - 120 && o.lane == player.lane)  {
                gm.hit();
                obstacles.remove(i);
            } else if (o.y > h + 100) {
                obstacles.remove(i);
            }
        }
    }

    private void cDrawText(String s, float x, float y) {
        if (currentCanvas != null) {
            currentCanvas.drawText(s, x, y, p);
        }
    }

    private void cDrawRect(float l, float t, float r, float b) {
        if (currentCanvas != null) {
            currentCanvas.drawRect(l, t, r, b, p);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {

        if (e.getAction() == MotionEvent.ACTION_DOWN) {

            float x = e.getX();
            float y = e.getY();

            // CHECK PAUSE BUTTON FIRST
            if (pauseBtnRect.contains((int) x, (int) y)) {

                isPaused = !isPaused;

                if (isPaused) {
                    ((GameActivity) getContext()).stopRunSound();
                } else {
                    ((GameActivity) getContext()).startRunSound();
                }

                return true;
            }

            touchX = x;
            touchY = y;
        }

        if (e.getAction() == MotionEvent.ACTION_UP) {
            if (e.getAction() == MotionEvent.ACTION_UP) {
                pauseHandled = false;
            }

            if (isPaused) return true; // ignore movement when paused

            float dx = e.getX() - touchX;
            float dy = e.getY() - touchY;

            if (dy < -80) {
                player.jump();
            } else if (dy > 80) {
                player.duck();
            } else if (dx < -40) {
                player.left();
            } else if (dx > 40) {
                player.right();
            }
        }


        return true;
    }
    private void vibrateMissionChange() {

        Vibrator vibrator =
                (Vibrator) getContext().getSystemService(Context.VIBRATOR_SERVICE);

        if (vibrator == null || !vibrator.hasVibrator()) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            vibrator.vibrate(
                    VibrationEffect.createOneShot(
                            300, // duration in milliseconds
                            VibrationEffect.DEFAULT_AMPLITUDE
                    )
            );

        } else {

            vibrator.vibrate(300);
        }
    }

    private void checkGameEnd() {
        if (gameEnded) return;



        if (gm.over()) {
            gameEnded = true;
            running = false;
            saveBestScore();

            android.content.SharedPreferences settings =
                    getContext().getSharedPreferences("settings", Context.MODE_PRIVATE);

            boolean soundOn = settings.getBoolean("sound", true);

            if (soundOn) {
                android.media.MediaPlayer attackSound =
                        android.media.MediaPlayer.create(getContext(), R.raw.zombie_attack);

                attackSound.setOnCompletionListener(mp -> {
                    mp.release();

                    Intent i = new Intent(getContext(), GameOverActivity.class);
                    i.putExtra("score", gm.score);
                    i.putExtra("healthy", gm.healthy);
                    i.putExtra("junk", gm.junk);
                    i.putExtra("accuracy", gm.accuracy());
                    getContext().startActivity(i);
                });

                attackSound.start();

            } else {
                Intent i = new Intent(getContext(), GameOverActivity.class);
                i.putExtra("score", gm.score);
                i.putExtra("healthy", gm.healthy);
                i.putExtra("junk", gm.junk);
                i.putExtra("accuracy", gm.accuracy());
                getContext().startActivity(i);
            }
        }
    }

    private void saveBestScore() {

        SharedPreferences playerSP =
                getContext().getSharedPreferences(
                        "player",
                        Context.MODE_PRIVATE
                );

        String playerId =
                playerSP.getString(
                        "currentPlayerId",
                        ""
                );

        if(playerId.isEmpty()){
            return;
        }

        FirebaseDatabase.getInstance()
                .getReference("players")
                .child(playerId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    PlayerProfile player =
                            snapshot.getValue(
                                    PlayerProfile.class
                            );

                    if(player == null){
                        return;
                    }

                    if(gm.score > player.highscore){

                        FirebaseDatabase.getInstance()
                                .getReference("players")
                                .child(playerId)
                                .child("highscore")
                                .setValue(gm.score);
                    }
                });
    }


}