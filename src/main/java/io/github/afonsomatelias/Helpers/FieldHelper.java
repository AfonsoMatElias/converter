package io.github.afonsomatelias.Helpers;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FieldHelper {

    // Fields by class, already accessible
    private static final ClassValue<Map<String, Field>> FIELDS = new ClassValue<Map<String, Field>>() {
        @Override
        protected Map<String, Field> computeValue(Class<?> clazz) {
            return Collections.unmodifiableMap(toMappedFields(clazz, null));
        }
    };

    @FunctionalInterface
    public interface IFieldkeyValue<TKey, TValue> {
        void run(TKey key, TValue value, Class<?> type);
    }

    @FunctionalInterface
    public interface IFieldOptionCallback<TKey, TValue> {
        void run(TKey key, TValue value, Field field, Class<?> type);
    }

    public static Field[] toFields(Class<?> clazz) {
        if (clazz == null)
            return new Field[0];

        List<Field> fields = new ArrayList<>();
        fields.addAll(Arrays.asList(clazz.getDeclaredFields()));

        Class<?> superClass = clazz.getSuperclass();

        if (superClass == null || superClass.getName().equals("java.lang.Object"))
            return fields.toArray(new Field[fields.size()]);

        Field[] superClassFields = toFields(superClass);
        fields.addAll(Arrays.asList(superClassFields));

        return fields.toArray(new Field[fields.size()]);
    }

    /**
     * Gets the fields of a class by name. The result is cached and can not be modified.
     */
    public static Map<String, Field> toMappedFields(Class<?> clazz) {
        return FIELDS.get(clazz);
    }

    public static Map<String, Field> toMappedFields(Class<?> clazz, IFieldkeyValue<String, Field> forEachField) {
        return new HashMap<String, Field>() {{
            Field[] fields = toFields(clazz);
            for (Field field : fields) {
                field.setAccessible(true);
                put(field.getName(), field);

                if (forEachField != null)
                    forEachField.run(field.getName(), field, field.getType());
            }
        }};

    }

    public static Object getValue(Object obj, String fieldName) {
        try {
            if (obj == null)
                return null;
    
            Field field = obj.getClass().getField(fieldName);
    
            if (field == null)
                return null;
    
            field.setAccessible(true);
    
            return field.get(obj);
        } catch (Exception e) {
            return null;
        }
    }
    
    public static boolean setValue(Object obj, String fieldName, Object value) {
        try {
            if (obj == null)
                return false;
    
            Field field = obj.getClass().getField(fieldName);
    
            if (field == null)
                return false;
    
            field.setAccessible(true);
            field.set(obj, value);
    
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
