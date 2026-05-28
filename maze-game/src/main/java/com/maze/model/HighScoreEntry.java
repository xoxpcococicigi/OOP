package com.maze.model;

/**
 * Запись в таблице рекордов.
 */
public class HighScoreEntry implements Comparable<HighScoreEntry> {
    private String name;
    private int score;
    private double time;
    private long date;

    /**
     * Конструктор по умолчанию для Gson.
     */
    public HighScoreEntry() {
    }

    /**
     * Создает запись рекорда.
     * @param name имя игрока
     * @param score очки
     * @param time время прохождения
     * @param date временная метка
     */
    public HighScoreEntry(String name, int score, double time, long date) {
        this.name = name;
        this.score = score;
        this.time = time;
        this.date = date;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public double getTime() {
        return time;
    }

    public void setTime(double time) {
        this.time = time;
    }

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        this.date = date;
    }

    /**
     * Сравнивает записи для сортировки (по очкам убывание, затем по времени возрастание).
     * @param other другая запись
     * @return результат сравнения
     */
    @Override
    public int compareTo(HighScoreEntry other) {
        if (this.score != other.score) {
            return Integer.compare(other.score, this.score); // Больше очков = выше
        }
        return Double.compare(this.time, other.time); // Меньше время = выше
    }

    /**
     * Возвращает отформатированную дату.
     * @return строка даты
     */
    public String getFormattedDate() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy");
        return sdf.format(new java.util.Date(date));
    }

    /**
     * Возвращает отформатированное время.
     * @return строка времени в формате MM:SS
     */
    public String getFormattedTime() {
        int minutes = (int) (time / 60);
        int seconds = (int) (time % 60);
        return String.format("%02d:%02d", minutes, seconds);
    }
}
