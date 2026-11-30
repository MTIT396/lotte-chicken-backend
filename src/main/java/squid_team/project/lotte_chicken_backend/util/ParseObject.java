package squid_team.project.lotte_chicken_backend.util;

public class ParseObject {
    public static <T> T parse(Object object, Class<T> clazz) {
        return clazz.cast(object);
    }
}