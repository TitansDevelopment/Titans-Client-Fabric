package dev.lvstrng.argon.utils;

import org.lwjgl.glfw.GLFW;
import java.lang.reflect.Field;

public class KeyboardUtils {
    public static int getKey(String keyName) {
        try {
            Field field = GLFW.class.getDeclaredField("GLFW_KEY_" + keyName.toUpperCase());
            return field.getInt(null);
        } catch (Exception e) {
            return -1;
        }
    }
}
