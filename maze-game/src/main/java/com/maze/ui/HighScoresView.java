package com.maze.ui;

import com.maze.model.HighScoreEntry;
import com.maze.service.HighScoreService;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.List;

/**
 * Экран таблицы рекордов.
 */
public class HighScoresView {
    private final Canvas canvas;
    private final GraphicsContext gc;
    private final HighScoreService highScoreService;

    /**
     * Создает экран рекордов.
     * @param canvas холст
     * @param highScoreService сервис рекордов
     */
    public HighScoresView(Canvas canvas, HighScoreService highScoreService) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.highScoreService = highScoreService;
    }

    /**
     * Отрисовывает таблицу рекордов.
     */
    public void render() {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.setFill(Color.YELLOW);
        gc.setFont(new Font("Arial", 36));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("HIGH SCORES", canvas.getWidth() / 2, 60);

        // Заголовки
        gc.setFill(Color.WHITE);
        gc.setFont(new Font("Arial", 18));
        gc.setTextAlign(TextAlignment.LEFT);
        double startX = canvas.getWidth() / 2 - 200;
        gc.fillText("#", startX, 110);
        gc.fillText("Name", startX + 40, 110);
        gc.fillText("Score", startX + 200, 110);
        gc.fillText("Time", startX + 280, 110);
        gc.fillText("Date", startX + 350, 110);

        // Список рекордов
        List<HighScoreEntry> scores = highScoreService.getTopScores();
        gc.setFont(new Font("Arial", 16));
        
        for (int i = 0; i < scores.size(); i++) {
            HighScoreEntry entry = scores.get(i);
            double y = 140 + i * 30;
            
            gc.setFill(i % 2 == 0 ? Color.web("#333333") : Color.web("#222222"));
            gc.fillRect(startX - 10, y - 20, 440, 25);
            
            gc.setFill(Color.WHITE);
            gc.fillText(String.valueOf(i + 1), startX, y);
            gc.setFill(entry.getName().isEmpty() ? Color.GRAY : Color.WHITE);
            gc.fillText(entry.getName().isEmpty() ? "Anonymous" : entry.getName(), startX + 40, y);
            gc.setFill(Color.YELLOW);
            gc.fillText(String.valueOf(entry.getScore()), startX + 200, y);
            gc.setFill(Color.WHITE);
            gc.fillText(entry.getFormattedTime(), startX + 280, y);
            gc.setFill(Color.GRAY);
            gc.fillText(entry.getFormattedDate(), startX + 350, y);
        }

        if (scores.isEmpty()) {
            gc.setFill(Color.GRAY);
            gc.setFont(new Font("Arial", 18));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText("No records yet. Be the first!", canvas.getWidth() / 2, 200);
        }

        gc.setFont(new Font("Arial", 14));
        gc.setFill(Color.GRAY);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("Press ESC to return to menu", canvas.getWidth() / 2, canvas.getHeight() - 30);
    }
}
