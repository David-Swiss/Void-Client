package dev.zunox.clientcore;

import net.minecraft.client.Minecraft;
import java.lang.reflect.Method;

/** Applies conservative client-side performance settings through Minecraft's option API. */
public final class PerformanceManager {
    private PerformanceManager() {}

    private static Object option(String methodName) {
        try {
            Object options = Minecraft.getInstance().options;
            Method method = options.getClass().getMethod(methodName);
            return method.invoke(options);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static Object get(String name) {
        Object option = option(name);
        if (option == null) return null;
        try { return option.getClass().getMethod("get").invoke(option); }
        catch (ReflectiveOperationException | RuntimeException e) { return null; }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static boolean set(String name, Object value) {
        Object option = option(name);
        if (option == null) return false;
        try {
            Method setter = option.getClass().getMethod("set", Object.class);
            setter.invoke(option, value);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            try {
                for (Method method : option.getClass().getMethods()) {
                    if (method.getName().equals("set") && method.getParameterCount() == 1
                            && method.getParameterTypes()[0].isInstance(value)) {
                        method.invoke(option, value);
                        return true;
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {}
            return false;
        }
    }

    public static int renderDistance() { Object v=get("renderDistance"); return v instanceof Number n?n.intValue():-1; }
    public static int simulationDistance() { Object v=get("simulationDistance"); return v instanceof Number n?n.intValue():-1; }
    public static double entityDistance() { Object v=get("entityDistanceScaling"); return v instanceof Number n?n.doubleValue():-1; }
    public static String particles() { Object v=get("particles"); return v==null?"Unavailable":v.toString(); }

    public static void cycleRenderDistance() {
        int current=renderDistance(); if(current<0)return;
        int next=current<=6?8:current<=8?10:current<=10?12:current<=12?16:current<=16?20:6;
        set("renderDistance",next);
    }
    public static void cycleSimulationDistance() {
        int current=simulationDistance(); if(current<0)return;
        int next=current<=4?5:current<=5?6:current<=6?8:current<=8?10:4;
        set("simulationDistance",next);
    }
    public static void cycleEntityDistance() {
        double current=entityDistance(); if(current<0)return;
        double next=current>0.95?0.5:current<0.6?0.75:1.0;
        set("entityDistanceScaling",next);
    }
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void cycleParticles() {
        Object current=get("particles");
        if(current==null || !current.getClass().isEnum())return;
        Object[] values=current.getClass().getEnumConstants();
        if(values==null || values.length==0)return;
        int next=(current instanceof Enum e?e.ordinal()+1:0)%values.length;
        set("particles",values[next]);
    }
    public static void applyPreset(int preset) {
        if(preset==0) {
            set("renderDistance",8); set("simulationDistance",5); set("entityDistanceScaling",0.5);
            setEnum("particles","MINIMAL");
        } else if(preset==1) {
            set("renderDistance",12); set("simulationDistance",6); set("entityDistanceScaling",0.75);
            setEnum("particles","DECREASED");
        } else {
            set("renderDistance",16); set("simulationDistance",8); set("entityDistanceScaling",1.0);
            setEnum("particles","ALL");
        }
    }
    private static void setEnum(String name,String constant) {
        Object current=get(name);
        if(current==null || !current.getClass().isEnum())return;
        try { set(name,Enum.valueOf((Class)current.getClass(),constant)); }
        catch(IllegalArgumentException ignored) {}
    }
}