package com.example.lab6;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.Random;

public class SnakeGameView extends View {

    public interface GameListener {
        void onGameOver(int score);
        void onScoreUpdate(int score);
    }

    private GameListener gameListener;
    private final int GRID_SIZE = 45;
    private ArrayList<Point> snake = new ArrayList<>();
    private Point food;
    private int direction = 0;
    private boolean isPlaying = false;
    private Handler handler = new Handler();
    private Paint snakePaint, foodPaint, borderPaint;
    private float startX, startY;

    public SnakeGameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        snakePaint = new Paint(); snakePaint.setColor(Color.parseColor("#4CAF50"));
        foodPaint = new Paint(); foodPaint.setColor(Color.parseColor("#FF5252"));
        borderPaint = new Paint();
        borderPaint.setColor(Color.parseColor("#333333"));
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(10);
    }

    public void setGameListener(GameListener listener) { this.gameListener = listener; }

    public void initGame() {
        snake.clear();
        snake.add(new Point(5, 8));
        snake.add(new Point(4, 8));
        direction = 0;
        spawnFood();
        isPlaying = true;
        handler.removeCallbacks(gameRunner);
        handler.postDelayed(gameRunner, 180);
        if (gameListener != null) gameListener.onScoreUpdate(0);
    }

    private void spawnFood() {
        Random r = new Random();
        int maxX = getWidth() / GRID_SIZE - 2;
        int maxY = getHeight() / GRID_SIZE - 2;
        if (maxX > 0 && maxY > 0) {
            food = new Point(r.nextInt(maxX) + 1, r.nextInt(maxY) + 1);
        }
    }

    private final Runnable gameRunner = new Runnable() {
        @Override
        public void run() {
            if (isPlaying) {
                move();
                invalidate();
                handler.postDelayed(this, 180);
            }
        }
    };

    private void move() {
        if (snake.isEmpty()) return;
        Point head = snake.get(0);
        Point next = new Point(head.x, head.y);

        if (direction == 0) next.x++;
        else if (direction == 1) next.y++;
        else if (direction == 2) next.x--;
        else if (direction == 3) next.y--;

        int maxX = getWidth() / GRID_SIZE;
        int maxY = getHeight() / GRID_SIZE;

        if (next.x <= 0 || next.x >= maxX - 1 || next.y <= 0 || next.y >= maxY - 1 || snake.contains(next)) {
            isPlaying = false;
            if (gameListener != null) gameListener.onGameOver(snake.size() - 2);
            return;
        }

        if (next.equals(food)) {
            snake.add(0, next);
            spawnFood();
            if (gameListener != null) gameListener.onScoreUpdate(snake.size() - 2);
        } else {
            snake.add(0, next);
            snake.remove(snake.size() - 1);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!isPlaying || food == null || snake.isEmpty()) return;
        canvas.drawRect(GRID_SIZE, GRID_SIZE, getWidth() - GRID_SIZE, getHeight() - GRID_SIZE, borderPaint);
        canvas.drawCircle(food.x * GRID_SIZE + GRID_SIZE/2f, food.y * GRID_SIZE + GRID_SIZE/2f, GRID_SIZE/2f - 5, foodPaint);
        for (Point p : snake) {
            canvas.drawRect(p.x * GRID_SIZE + 2, p.y * GRID_SIZE + 2, (p.x + 1) * GRID_SIZE - 2, (p.y + 1) * GRID_SIZE - 2, snakePaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isPlaying) return false;
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            startX = event.getX(); startY = event.getY();
        } else if (event.getAction() == MotionEvent.ACTION_UP) {
            float dx = event.getX() - startX; float dy = event.getY() - startY;
            if (Math.abs(dx) > Math.abs(dy)) {
                if (Math.abs(dx) > 80) direction = (dx > 0 && direction != 2) ? 0 : (dx < 0 && direction != 0 ? 2 : direction);
            } else {
                if (Math.abs(dy) > 80) direction = (dy > 0 && direction != 3) ? 1 : (dy < 0 && direction != 1 ? 3 : direction);
            }
        }
        return true;
    }
}