package com.maze.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/**
 * Экран результата (победа/поражение).
 */
public class ResultView {
    private final Canvas canvas;
    private final GraphicsContext gc;
    private boolean isVictory;
    private int score;
    private double time;
    private String playerName;
    private boolean showNameInput;

    /**
     * Создает экран результата.
     * @param canvas холст
     */
    public ResultView(Canvas canvas) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.isVictory = true;
        this.score = 0;
        this.time = 0;
        this.playerName = "";
        this.showNameInput = false;
    }

    /**
     * Настраивает экран для отображения результата.
     * @param victory true если победа
     * @param score очки
     * @param time время
     * @param showNameInput показывать ввод имени
     */
    public void setResult(boolean victory, int score, double time, boolean showNameInput) {
        this.isVictory = victory;
        this.score = score;
        this.time = time;
        this.showNameInput = showNameInput;
    }

    /**
     * Отрисовывает экран результата.
     */
    public void render() {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        Color resultColor = isVictory ? Color.GREEN : Color.RED;
        String resultText = isVictory ? "VICTORY!" : "GAME OVER";

        gc.setFill(resultColor);
        gc.setFont(new Font("Arial", 48));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(resultText, canvas.getWidth() / 2, 150);

        gc.setFill(Color.WHITE);
        gc.setFont(new Font("Arial", 24));
        gc.fillText("Score: " + score, canvas.getWidth() / 2, 220);
        
        int minutes = (int) (time / 60);
        int seconds = (int) (time % 60);
        gc.fillText("Time: " + String.format("%02d:%02d", minutes, seconds), canvas.getWidth() / 2, 260);

        if (showNameInput && isVictory) {
            gc.setFill(Color.YELLOW);
            gc.setFont(new Font("Arial", 18));
            gc.fillText("Enter your name for highscore:", canvas.getWidth() / 2, 330);
            gc.setFill(Color.WHITE);
            gc.fillText("Name: " + playerName + "_", canvas.getWidth() / 2, 370);
        }

        gc.setFont(new Font("Arial", 16));
        gc.setFill(Color.GRAY);
        gc.fillText("Press ENTER to continue", canvas.getWidth() / 2, canvas.getHeight() - 50);
    }

    /**
     * Добавляет символ в имя игрока.
     * @param ch символ
     */
    public void addNameChar(char ch) {
        if (playerName.length() < 10) {
            playerName += ch;
        }
    }

    /**
     * Удаляет последний символ имени.
     */
    public void removeNameChar() {
        if (playerName.length() > 0) {
            playerName = playerName.substring(0, playerName.length() - 1);
        }
    }

    /**
     * Возвращает введенное имя.
     * @return имя
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * Сбрасывает состояние.
     */
    public void reset() {
        playerName = "";
        showNameInput = false;
    }
}
