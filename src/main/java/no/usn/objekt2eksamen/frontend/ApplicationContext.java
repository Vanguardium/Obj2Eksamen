package no.usn.objekt2eksamen.frontend;

import java.util.HashMap;
import java.util.Map;

public class ApplicationContext {
    private static ApplicationContext instance;
    private final Map<Class<?>, Object> services = new HashMap<>();

    public static ApplicationContext getInstance() {
        if (instance == null) {
            instance = new ApplicationContext();
        }
        return instance;
    }

    public <T> void registerService(Class<T> type, T service) {
        services.put(type, service);
    }

    @SuppressWarnings("unchecked")
    public <T> T getService(Class<T> type) {
        return (T) services.get(type);
    }
}
