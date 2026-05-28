package com.maze;

import com.maze.model.HighScoreEntry;
import com.maze.service.HighScoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * Тесты сервиса рекордов.
 */
public class HighScoreServiceTest {
    private HighScoreService service;

    @BeforeEach
    public void setUp() {
        service = new HighScoreService();
    }

    @Test
    public void testAddScore() {
        service.addScore("TestPlayer", 100, 30.5);
        List<HighScoreEntry> scores = service.getTopScores();
        assertFalse(scores.isEmpty());
        assertEquals("TestPlayer", scores.get(0).getName());
        assertEquals(100, scores.get(0).getScore());
    }

    @Test
    public void testScoreSorting() {
        service.addScore("Player1", 50, 60.0);
        service.addScore("Player2", 100, 30.0);
        service.addScore("Player3", 75, 45.0);

        List<HighScoreEntry> scores = service.getTopScores();
        assertEquals(100, scores.get(0).getScore());
        assertEquals(75, scores.get(1).getScore());
        assertEquals(50, scores.get(2).getScore());
    }

    @Test
    public void testSameScoreSortedByTime() {
        service.addScore("Player1", 100, 60.0);
        service.addScore("Player2", 100, 30.0);

        List<HighScoreEntry> scores = service.getTopScores();
        assertEquals(30.0, scores.get(0).getTime());
        assertEquals(60.0, scores.get(1).getTime());
    }

    @Test
    public void testMaxEntriesLimit() {
        for (int i = 0; i < 15; i++) {
            service.addScore("Player" + i, i * 10, 100 - i);
        }

        List<HighScoreEntry> scores = service.getTopScores();
        assertTrue(scores.size() <= 10);
    }

    @Test
    public void testIsHighScore() {
        for (int i = 0; i < 10; i++) {
            service.addScore("Player" + i, (10 - i) * 10, i * 10);
        }

        // Высокий результат должен попасть в топ
        assertTrue(service.isHighScore(100, 5.0));
        
        // Низкий результат не должен попасть
        assertFalse(service.isHighScore(5, 100.0));
    }
}
