package com.maze.service;

import javafx.scene.image.Image;
import java.util.HashMap;
import java.util.Map;

/**
 * Менеджер ресурсов. Загружает и кэширует текстуры.
 */
public class ResourceManager {
    private static final String TEXTURE_PATH = "/textures/";
    private final Map<String, Image> imageCache;

    /**
     * Создает менеджер ресурсов.
     */
    public ResourceManager() {
        this.imageCache = new HashMap<>();
    }

    /**
     * Загружает изображение по имени файла.
     * @param fileName имя файла PNG
     * @return изображение или null если не найдено
     */
    public Image loadImage(String fileName) {
        if (imageCache.containsKey(fileName)) {
            return imageCache.get(fileName);
        }

        try {
            String path = TEXTURE_PATH + fileName;
            Image image = new Image(getClass().getResourceAsStream(path));
            if (!image.isError()) {
                imageCache.put(fileName, image);
                return image;
            } else {
                System.err.println("Failed to load image: " + path);
            }
        } catch (Exception e) {
            System.err.println("Error loading image " + fileName + ": " + e.getMessage());
        }

        // Возвращаем заглушку - создаем программно
        return createPlaceholderImage(fileName);
    }

    /**
     * Создает программную заглушку для отсутствующего изображения.
     * @param fileName имя файла для определения типа
     * @return изображение-заглушка
     */
    private Image createPlaceholderImage(String fileName) {
        // TODO: Реализовать создание placeholder изображений через Canvas
        // Для сейчас возвращаем null, графика будет использовать цвета
        return null;
    }

    /**
     * Получает цвет для тайла по умолчанию (если текстура не загружена).
     * @param type тип тайла
     * @return hex код цвета
     */
    public static String getDefaultColorForTile(String type) {
        return switch (type) {
            case "wall" -> "#444444";
            case "floor" -> "#888888";
            case "start" -> "#4CAF50";
            case "exit" -> "#FFD700";
            case "trap" -> "#F44336";
            case "key" -> "#FF9800";
            case "door" -> "#9C27B0";
            case "player" -> "#2196F3";
            case "enemy" -> "#E91E63";
            default -> "#FFFFFF";
        };
    }

    /**
     * Очищает кэш изображений.
     */
    public void clearCache() {
        imageCache.clear();
    }
}
