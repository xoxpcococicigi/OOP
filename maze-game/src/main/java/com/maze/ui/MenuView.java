package com.maze.ui;

import com.maze.core.Game;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/**
 * Экран главного меню.
 */
public class MenuView {
    private final Canvas canvas;
    private final GraphicsContext gc;
    private int selectedOption;
    private final String[] options;

    /**
     * Создает меню.
     * @param canvas холст
     */
    public MenuView(Canvas canvas) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.selectedOption = 0;
        this.options = new String[]{"New Game", "Continue", "High Scores", "Exit"};
    }

    /**
     * Отрисовывает меню.
     * @param game объект игры
     */
    public void render(Game game) {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.setFill(Color.WHITE);
        gc.setFont(new Font("Arial", 48));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("MAZE GAME", canvas.getWidth() / 2, 150);

        gc.setFont(new Font("Arial", 24));
        double startY = 250;
        double optionHeight = 50;

        for (int i = 0; i < options.length; i++) {
            // Скрываем Continue если нет сохранения
            if (options[i].equals("Continue") && !game.hasSaveFile()) {
                continue;
            }

            Color color = (i == selectedOption) ? Color.YELLOW : Color.WHITE;
            gc.setFill(color);
            
            String prefix = (i == selectedOption) ? "> " : "  ";
            gc.fillText(prefix + options[i], canvas.getWidth() / 2, startY + i * optionHeight);
        }

        gc.setFont(new Font("Arial", 14));
        gc.setFill(Color.GRAY);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("Use UP/DOWN to select, ENTER to confirm", canvas.getWidth() / 2, canvas.getHeight() - 30);
    }

    /**
     * Обрабатывает навигацию вверх.
     */
    public void moveUp() {
        selectedOption = (selectedOption - 1 + options.length) % options.length;
    }

    /**
     * Обрабатывает навигацию вниз.
     */
    public void moveDown() {
        selectedOption = (selectedOption + 1) % options.length;
    }

    /**
     * Возвращает выбранный индекс.
     * @return индекс опции
     */
    public int getSelectedOption() {
        return selectedOption;
    }

    /**
     * Возвращает название выбранной опции.
     * @return название
     */
    public String getSelectedText() {
        return options[selectedOption];
    }
}
