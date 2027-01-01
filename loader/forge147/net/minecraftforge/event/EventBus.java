package net.minecraftforge.event;

import java.lang.reflect.Method;
import java.util.*;

public final class EventBus {
    private final List<Object> listeners = new ArrayList<>();
    public void register(Object listener) { if (!listeners.contains(listener)) listeners.add(listener); }
    public void unregister(Object listener) { listeners.remove(listener); }
    public boolean post(Event event) {
        for (Object listener : new ArrayList<>(listeners)) for (Method method : listener.getClass().getMethods()) {
            ForgeSubscribe hook = method.getAnnotation(ForgeSubscribe.class);
            if (hook == null || event.isCanceled() && !hook.receiveCanceled()) continue;
            if (method.getParameterCount() != 1 || !method.getParameterTypes()[0].isInstance(event)) continue;
            try { method.invoke(listener,event); }
            catch (ReflectiveOperationException ex) { throw new IllegalStateException(method.toString(),ex); }
        }
        return event.isCanceled();
    }
}
