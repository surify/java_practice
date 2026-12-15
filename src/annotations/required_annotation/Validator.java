package annotations.required_annotation;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class Validator {

    public static List<String> validate(Object obj)
            throws IllegalAccessException {

        List<String> errors = new ArrayList<>();

        Class<?> clazz = obj.getClass();
        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            if (field.isAnnotationPresent(Required.class)) {
                field.setAccessible(true);

                Object value = field.get(obj);

                if (value == null
                        || (value instanceof String
                        && ((String) value).isEmpty())) {
                    errors.add(field.getName() + " is required");
                }
            }
        }

        return errors;
    }
}
