package com.maze;

import com.maze.level.Level;
import com.maze.model.TileType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты парсера уровней.
 */
public class LevelParserTest {
    private Level level;

    @BeforeEach
    public void setUp() throws Exception {
        level = new Level();
        level.loadFromResource("level1.txt");
    }

    @Test
    public void testLevelLoadsSuccessfully() {
        assertNotNull(level);
        assertTrue(level.getWidth() > 0);
        assertTrue(level.getHeight() > 0);
    }

    @Test
    public void testLevelDimensions() {
        assertEquals(20, level.getWidth());
        assertEquals(17, level.getHeight());
    }

    @Test
    public void testStartTileFound() {
        // Стартовая позиция должна быть установлена
        assertTrue(level.getPlayerStartX() >= 0);
        assertTrue(level.getPlayerStartY() >= 0);
    }

    @Test
    public void testWallTileIsNotPassable() {
        var tile = level.getTile(0, 0);
        assertNotNull(tile);
        assertFalse(tile.isPassable());
        assertEquals(TileType.WALL, tile.getType());
    }

    @Test
    public void testFloorTileIsPassable() {
        var tile = level.getTile(1, 1);
        assertNotNull(tile);
        assertTrue(tile.isPassable());
    }

    @Test
    public void testOutOfBoundsReturnsNull() {
        assertNull(level.getTile(-1, 0));
        assertNull(level.getTile(0, -1));
        assertNull(level.getTile(100, 100));
    }
}
