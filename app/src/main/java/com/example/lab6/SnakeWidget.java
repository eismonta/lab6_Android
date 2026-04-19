package com.example.lab6;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Point;
import android.widget.RemoteViews;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SnakeWidget extends AppWidgetProvider {
    private static final String ACTION_MOVE = "com.example.lab6.MOVE_SNAKE";
    private static final int GRID_SIZE = 10;

    private static List<Point> snake = new ArrayList<>();
    private static Point food = new Point(7, 7);
    private static int score = 0, highScore = 0;
    private static boolean isGameOver = false;

    static { resetGame(); }

    private static void resetGame() {
        snake.clear();
        snake.add(new Point(5, 5));
        snake.add(new Point(4, 5));
        score = 0;
        isGameOver = false;
        spawnFood();
    }

    private static void spawnFood() {
        Random r = new Random();
        while (true) {
            Point p = new Point(r.nextInt(GRID_SIZE), r.nextInt(GRID_SIZE));
            boolean onSnake = false;
            for (Point s : snake) { if (s.equals(p)) { onSnake = true; break; } }
            if (!onSnake) { food = p; break; }
            if (snake.size() >= GRID_SIZE * GRID_SIZE) break;
        }
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        SharedPreferences prefs = context.getSharedPreferences("SnakePrefs", Context.MODE_PRIVATE);
        highScore = prefs.getInt("widget_high_score", 0);
        for (int id : appWidgetIds) updateWidget(context, appWidgetManager, id);
    }

    static void updateWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.snake_widget);

        if (isGameOver) {
            views.setTextViewText(R.id.widget_screen, "ГРА ЗАКІНЧЕНА\nScore: " + score + "\nТицьни стрілку");
        } else {
            StringBuilder map = new StringBuilder();
            for (int i = 0; i < GRID_SIZE; i++) {
                for (int j = 0; j < GRID_SIZE; j++) {
                    boolean isSnake = false;
                    for (Point p : snake) { if (p.x == j && p.y == i) { isSnake = true; break; } }
                    if (isSnake) map.append("🟩");
                    else if (i == food.y && j == food.x) map.append("🍎");
                    else map.append("⬛");
                }
                map.append("\n");
            }
            views.setTextViewText(R.id.widget_screen, map.toString());
        }

        views.setTextViewText(R.id.widget_score, "Рахунок: " + score + " | Рекорд: " + highScore);

        views.setOnClickPendingIntent(R.id.btn_up, getPendingIntent(context, "UP"));
        views.setOnClickPendingIntent(R.id.btn_down, getPendingIntent(context, "DOWN"));
        views.setOnClickPendingIntent(R.id.btn_left, getPendingIntent(context, "LEFT"));
        views.setOnClickPendingIntent(R.id.btn_right, getPendingIntent(context, "RIGHT"));

        appWidgetManager.updateAppWidget(appWidgetId, views);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_MOVE.equals(intent.getAction())) {
            if (isGameOver) { resetGame(); }
            else {
                String dir = intent.getStringExtra("dir");
                Point head = snake.get(0);
                Point next = new Point(head.x, head.y);
                if ("UP".equals(dir)) next.y--;
                else if ("DOWN".equals(dir)) next.y++;
                else if ("LEFT".equals(dir)) next.x--;
                else if ("RIGHT".equals(dir)) next.x++;

                if (next.x < 0 || next.x >= GRID_SIZE || next.y < 0 || next.y >= GRID_SIZE || snake.contains(next)) {
                    isGameOver = true;
                    if (score > highScore) {
                        highScore = score;
                        context.getSharedPreferences("SnakePrefs", Context.MODE_PRIVATE).edit().putInt("widget_high_score", highScore).apply();
                    }
                } else {
                    snake.add(0, next);
                    if (next.equals(food)) { score++; spawnFood(); }
                    else { snake.remove(snake.size() - 1); }
                }
            }
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            onUpdate(context, mgr, mgr.getAppWidgetIds(new ComponentName(context, SnakeWidget.class)));
        }
    }

    private static PendingIntent getPendingIntent(Context context, String direction) {
        Intent i = new Intent(context, SnakeWidget.class);
        i.setAction(ACTION_MOVE);
        i.putExtra("dir", direction);
        return PendingIntent.getBroadcast(context, direction.hashCode(), i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}