package com.example.lab6;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private SnakeGameView snakeGameView;
    private View layoutStart, layoutGameOver;
    private TextView tvFinalScore, tvCurrentScore, tvBestScore;

    private SharedPreferences prefs;
    private int highScore = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ініціалізація сховища рекордів
        prefs = getSharedPreferences("SnakePrefs", Context.MODE_PRIVATE);
        highScore = prefs.getInt("high_score", 0);

        snakeGameView = findViewById(R.id.snakeGameView);
        layoutStart = findViewById(R.id.layoutStart);
        layoutGameOver = findViewById(R.id.layoutGameOver);
        tvFinalScore = findViewById(R.id.tvFinalScore);
        tvCurrentScore = findViewById(R.id.tvCurrentScore);
        tvBestScore = findViewById(R.id.tvBestScore);

        // Відображаємо збережений рекорд при запуску
        tvBestScore.setText("Рекорд: " + highScore);

        findViewById(R.id.btnStart).setOnClickListener(v -> {
            layoutStart.setVisibility(View.GONE);
            snakeGameView.initGame();
        });

        findViewById(R.id.btnRestart).setOnClickListener(v -> {
            layoutGameOver.setVisibility(View.GONE);
            snakeGameView.initGame();
        });

        snakeGameView.setGameListener(new SnakeGameView.GameListener() {
            @Override
            public void onGameOver(int score) {
                runOnUiThread(() -> {
                    checkHighScore(score);
                    tvFinalScore.setText("Результат: " + score);
                    layoutGameOver.setVisibility(View.VISIBLE);
                });
            }

            @Override
            public void onScoreUpdate(int score) {
                runOnUiThread(() -> {
                    tvCurrentScore.setText("Рахунок: " + score);
                    if (score > highScore) {
                        tvBestScore.setText("Рекорд: " + score);
                    }
                });
            }
        });
    }

    private void checkHighScore(int score) {
        if (score > highScore) {
            highScore = score;
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt("high_score", highScore);
            editor.apply();
            tvBestScore.setText("Рекорд: " + highScore);
        }
    }
}