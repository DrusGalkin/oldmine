package reifnsk.minimap;
import java.util.*;
public final class Russian{
    private static final Map<String,String> labels=new HashMap<>();
    private static void add(String en,String ru){
        String[] keys=en.split(" "),vals=ru.split("[|]");
        if(keys.length!=vals.length)throw new IllegalStateException(en);
        for(int i=0;i<keys.length;i++)labels.put(keys[i],vals[i]);
    }
    static{
        add("ENABLE DISABLE SURFACE CAVE BIOME TEMPERATURE HUMIDITY SQUARE ROUND DYNAMIC DAY_TIME NIGHT_TIME NEW_LIGHTING OLD_LIGHTING VERY_LOW LOW MIDDLE HIGH VERY_HIGH SUB_OPTION",
            "Вкл.|Выкл.|Поверхность|Пещеры|Биомы|Температура|Влажность|Квадрат|Круг|Авто|День|Ночь|Новое|Старое|Мин.|Низк.|Средн.|Выс.|Макс.|Открыть");
        add("UPPER_LEFT LOWER_LEFT UPPER_RIGHT LOWER_RIGHT TYPE1 TYPE2 TYPE3 TYPE4 TYPE5 AUTO SMALL NORMAL LARGE DEPTH STENCIL EAST NORTH",
            "Слева вверху|Слева внизу|Справа вверху|Справа внизу|Тип 1|Тип 2|Тип 3|Тип 4|Тип 5|Авто|Малый|Обычный|Большой|Глубина|Трафарет|Восток|Север");
        add("MENU_KEY TOGGLE_ENABLE TOGGLE_RENDER_TYPE TOGGLE_ZOOM TOGGLE_LARGE_MAP TOGGLE_WAYPOINTS SET_WAYPOINT WAYPOINT_LIST ZOOM_IN ZOOM_OUT",
            "Меню карты|Вкл./выкл. карту|Режим карты|Масштаб|Большая карта|Показать метки|Новая метка|Список меток|Приблизить|Отдалить");
        add("Overworld Nether Default","Обычный мир|Нижний мир|Стандартный");
    }
    public static int tooltipY(int y){return y<20?y+24:y;}
    public static String label(String s){if(s.startsWith("X")&&s.contains("_"))return s.toLowerCase().replace("_",".");if(s.equals("VERSION"))return "v2.6";if(s.equals("AUTHER"))return "ReiFNSK";return labels.getOrDefault(s,s);}
}
