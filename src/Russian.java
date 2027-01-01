import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/** Alpha renders the characters in its allowlist in 8x8 cells starting at index 32. */
public final class Russian {
    static final String LETTERS = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя";
    // Seven rows per letter. Each pair of hex digits is a five-pixel row.
    private static final String[] GLYPHS = {
        "0e11111f111111","1f10101e11111e","1e11111e11111e","1f101010101010",
        "07090909111f11","1f10101e10101f","0a001f101e101f","15150e040e1515",
        "1e01010e01011e","11111315191111","0a041113151911","11121418141211",
        "0f090909090911","111b1515111111","1111111f111111","0e11111111110e",
        "1f111111111111","1e11111e101010","0f10101010100f","1f040404040404",
        "1111110f01011e","040e1515150e04","11110a040a1111","12121212121f01",
        "1111110f010101","1515151515151f","15151515151f01","1810080e09090e",
        "1111111d15151d","1010101e11111e","1e01010f01011e","1215151d151512",
        "0f11110f050911",
        "00000e010f110f","030c101e11110e","00001e111e111e","00001f10101010",
        "00000e0a0a1f11","00000e111f100e","0a000e111f100e","000015150e1515",
        "00001e010e011e","00001113151911","0a041113151911","000011121c1211",
        "00000f09090911","0000111b151111","000011111f1111","00000e1111110e",
        "00001f11111111","00001e111e1010","00000f1010100f","00001f04040404",
        "000011110f010e","04040e15150e04","0000110a040a11","00001212121f01",
        "000011110f0101","0000151515151f","00001515151f01","000018080e090e",
        "000011111d151d","000010101e111e","00001e010f011e","000012151d1512",
        "00000f110f0911"
    };

    public static BufferedImage font(BufferedImage source, int start) {
        if (start + LETTERS.length() > 256 || GLYPHS.length != LETTERS.length())
            throw new IllegalStateException("Alpha font layout");
        BufferedImage image = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, 128, 128, source.getRGB(0, 0, 128, 128, null, 0, 128), 0, 128);
        for (int i = 0; i < GLYPHS.length; i++) {
            int tile = start + i;
            image.setRGB(tile % 16 * 8, tile / 16 * 8, 8, 8, new int[64], 0, 8);
            for (int y = 0; y < 7; y++) {
                int row = Integer.parseInt(GLYPHS[i].substring(y * 2, y * 2 + 2), 16);
                for (int x = 0; x < 5; x++)
                    if ((row & (16 >> x)) != 0) image.setRGB(tile % 16 * 8 + x, tile / 16 * 8 + y, -1);
            }
        }
        return image;
    }

    private static final String[] SPLASHES = {
        "Копай с умом!", "Береги кирку!", "Ещё один блок!", "Факелы наготове!",
        "Сначала сруби дерево!", "Пора на шашлыки!", "Здесь живут криперы!", "Дом там, где верстак!"
    };
    public static String splash() { return SPLASHES[ThreadLocalRandom.current().nextInt(SPLASHES.length)]; }

    private static final Map<String,String> WORDS = new HashMap<>();
    static {
        String[] pairs = {
            "Singleplayer","Одиночная игра", "Multiplayer","Сетевая игра", "Play tutorial level","Пройти обучение",
            "Options...","Настройки...", "Options","Настройки", "Controls...","Управление...", "Controls","Управление",
            "Done","Готово", "Cancel","Отмена", "Yes","Да", "No","Нет",
            "Happy new year!","С Новым годом!", "Merry X-mas!","С Рождеством!",
            "Happy birthday, ez!","С днём рождения, ez!", "Happy birthday, Notch!","С днём рождения, Notch!",
            "Copyright Mojang Specifications. Do not distribute.","Права у Mojang Specifications. Не распространять.",
            "Select world","Выбор мира", "World ","Мир ", "- empty -","- пусто -", " MB)"," МБ)",
            "Delete world...","Удалить мир...", "Delete world","Удаление мира",
            "Are you sure you want to delete this world?","Вы уверены, что хотите удалить этот мир?",
            "' will be lost forever!","' будет потерян навсегда!",
            "Generating level","Создание мира", "Loading level","Загрузка мира", "Building terrain","Создание ландшафта",
            "Simulating world for a bit","Подготовка мира", "Saving level","Сохранение мира", "Saving chunks","Сохранение чанков",
            "Saving level..","Сохранение мира...", "Game menu","Меню игры", "Back to game","Вернуться в игру",
            "Save and quit to title","Сохранить и выйти в меню", "Disconnect","Отключиться",
            "Game over!","Вы погибли!", "Respawning","Возрождение", "Respawn","Возродиться",
            "Title menu","Главное меню", "Score: &e","Счёт: §e", "Back to title screen","В главное меню",
            "Crafting","Крафт", "Inventory","Инвентарь", "Chest","Сундук", "Large chest","Большой сундук",
            "Furnace","Печь", "Edit sign message:","Текст таблички", "Minecart","Вагонетка",
            "Forward","Вперёд", "Left","Влево", "Right","Вправо", "Back","Назад", "Jump","Прыжок",
            "Drop","Бросить", "Chat","Чат", "Toggle fog","Дальность", "SPACE","Пробел", "RETURN","Ввод",
            "UP","Вверх", "DOWN","Вниз", "LEFT","Влево", "RIGHT","Вправо", "NONE","Нет",
            "Music: ","Музыка: ", "Sound: ","Звук: ", "ON","Вкл", "OFF","Выкл",
            "Invert mouse: ","Инверсия мыши: ", "Show FPS: ","Счётчик FPS: ", "Render distance: ","Дальность: ",
            "View bobbing: ","Качание камеры: ", "3d anaglyph: ","Анаглиф 3D: ", "Limit framerate: ","Лимит FPS: ",
            "Difficulty: ","Сложность: ", "Graphics: ","Графика: ", "FANCY","Детальная", "FAST","Быстрая",
            "FAR","Далеко", "NORMAL","Средне", "SHORT","Близко", "TINY","Минимум",
            "Peaceful","Мирная", "Easy","Лёгкая", "Normal","Обычная", "Hard","Сложная",
            "Play Multiplayer","Сетевая игра", "Connect","Подключиться",
            "Minecraft Multiplayer is currently not finished, but there","Сетевая игра ещё в разработке.",
            "is some buggy early testing going on.","Во время проверки возможны ошибки.",
            "Enter the IP of a server to connect to it:","Введите IP-адрес сервера:",
            "Connecting to the server...","Подключение к серверу...", "Logging in...","Вход в игру...",
            "Downloading terrain","Загрузка ландшафта", "Connection lost","Соединение потеряно",
            "Got kicked","Вы исключены", "Disconnected by server","Сервер разорвал соединение",
            "Failed to connect to the server","Не удалось подключиться к серверу", "Unknown host '","Неизвестный адрес '",
            "Failed to login: ","Не удалось войти: ", "Internal client error: ","Ошибка клиента: ",
            "End of stream","Соединение закрыто", "Timed out","Время ожидания истекло",
            "Internal exception: ","Внутренняя ошибка: ", "Send buffer overflow","Буфер отправки переполнен",
            "Level save conflict","Конфликт сохранений",
            "Minecraft detected a conflict in the level save data.","Обнаружен конфликт при сохранении мира.",
            "This could be caused by two copies of the game","Возможно, этот мир открыт",
            "accessing the same level.","сразу в двух окнах игры.",
            "To prevent level corruption, the current game has quit.","Игра остановлена для защиты сохранения.",
            "Used memory: ","Занято: ", "Allocated memory: ","Выделено: ", "Free memory: ","Свободно: ",
            "MB) of ","МБ) из ", "MB","МБ", "MB)","МБ)", "% of ","% из ", "Now playing: ","Играет: ",
            " fps, "," кадр/с, ", " chunk updates"," обновлений чанков"
        };
        for (int i = 0; i < pairs.length; i += 2) WORDS.put(pairs[i], pairs[i+1]);
    }
    public static String text(String key) { return WORDS.getOrDefault(key, key); }
}
