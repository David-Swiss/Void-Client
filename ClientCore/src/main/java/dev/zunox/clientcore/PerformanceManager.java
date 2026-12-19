package dev.zunox.clientcore;

import net.minecraft.client.Minecraft;

import java.lang.reflect.Method;
import java.util.Locale;

/**
 * Applies lightweight client-side performance settings through Minecraft's
 * existing Options API. Reflection keeps this helper tolerant of minor
 * mapping/signature changes between supported game builds.
 */
public final class PerformanceManager {
    private static final int[] RENDER_STEPS = {6, 8, 10, 12, 14, 16, 20, 24, 32};
    private static final int[] SIMULATION_STEPS = {4, 5, 6, 8, 10, 12};
    private static final double[] ENTITY_STEPS = {0.5, 0.6, 0.75, 0.9, 1.0};

    private PerformanceManager() {}

    private static Object option(String methodName) {
        try {
            Object options = Minecraft.getInstance().options;
            Method getter = options.getClass().getMethod(methodName);
            return getter.invoke(options);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private static Object get(String name) {
        Object option = option(name);
        if (option == null) return null;
        try {
            return option.getClass().getMethod("get").invoke(option);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private static boolean set(String name, Object value) {
        Object option = option(name);
        if (option == null || value == null) return false;
        for (Method method : option.getClass().getMethods()) {
            if (!method.getName().equals("set") || method.getParameterCount() != 1) continue;
            Class<?> type = method.getParameterTypes()[0];
            Object converted = convert(value, type);
            if (converted == null && type.isPrimitive()) continue;
            if (converted != null && !type.isInstance(converted) && !type.isPrimitive()) continue;
            try {
                method.invoke(option, converted);
                return true;
            } catch (ReflectiveOperationException | IllegalArgumentException ignored) {
                // Try another public setter overload, if present.
            }
        }
        return false;
    }

    private static Object convert(Object value, Class<?> type) {
        if (type.isInstance(value)) return value;
        if (value instanceof Number n) {
            if (type == Integer.class || type == int.class) return n.intValue();
            if (type == Double.class || type == double.class) return n.doubleValue();
            if (type == Float.class || type == float.class) return n.floatValue();
            if (type == Long.class || type == long.class) return n.longValue();
        }
        if (type.isEnum() && value instanceof String s) {
            for (Object constant : type.getEnumConstants()) {
                if (((Enum<?>) constant).name().equalsIgnoreCase(s)) return constant;
            }
        }
        return null;
    }

    private static int number(String name, int fallback) {
        Object value = get(name);
        return value instanceof Number n ? n.intValue() : fallback;
    }

    public static int renderDistance() {
        return number("renderDistance", 12);
    }

    public static int simulationDistance() {
        return number("simulationDistance", 6);
    }

    public static double entityDistance() {
        Object value = get("entityDistanceScaling");
        return value instanceof Number n ? n.doubleValue() : 1.0;
    }

    public static String particles() {
        Object value = get("particles");
        return value instanceof Enum<?> e ? e.name() : "DEFAULT";
    }

    public static void cycleRenderDistance() {
        set("renderDistance", next(RENDER_STEPS, renderDistance()));
    }

    public static void cycleSimulationDistance() {
        set("simulationDistance", next(SIMULATION_STEPS, simulationDistance()));
    }

    public static void cycleEntityDistance() {
        double current = entityDistance();
        int index = 0;
        for (int i = 0; i < ENTITY_STEPS.length; i++) {
            if (Math.abs(ENTITY_STEPS[i] - current) < 0.025) { index = i; break; }
            if (ENTITY_STEPS[i] <= current) index = i;
        }
        set("entityDistanceScaling", ENTITY_STEPS[(index + 1) % ENTITY_STEPS.length]);
    }

    public static void cycleParticles() {
        Object current = get("particles");
        if (!(current instanceof Enum<?> e)) return;
        Object[] values = e.getDeclaringClass().getEnumConstants();
        if (values == null || values.length == 0) return;
        int index = 0;
        for (int i = 0; i < values.length; i++) if (values[i].equals(current)) index = i;
        set("particles", values[(index + 1) % values.length]);
    }

    public static void applyPreset(int preset) {
        switch (Math.floorMod(preset, 3)) {
            case 0 -> {
                set("renderDistance", 8);
                set("simulationDistance", 5);
                set("entityDistanceScaling", 0.5);
                setParticles("MINIMAL");
            }
            case 1 -> {
                set("renderDistance", 12);
                set("simulationDistance", 6);
                set("entityDistanceScaling", 0.75);
                setParticles("DECREASED");
            }
            default -> {
                set("renderDistance", 16);
                set("simulationDistance", 8);
                set("entityDistanceScaling", 1.0);
                setParticles("ALL");
            }
        }
    }

    private static void setParticles(String name) {
        Object current = get("particles");
        if (current instanceof Enum<?> e) set("particles", name.toUpperCase(Locale.ROOT));
    }

    private static int next(int[] values, int current) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == current) return values[(i + 1) % values.length];
        }
        for (int value : values) if (value > current) return value;
        return values[0];
    }
}
