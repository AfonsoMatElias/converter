package io.github.afonsomatelias.Helpers;

import static io.github.afonsomatelias.Helpers.Global.PRIMITIVES;

import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.TreeSet;
import java.util.UUID;

public class CollectionHelper {

	/**
	 * Gets the type of the elements of a collection type
	 * 
	 * @param type the generic type of the collection, e.g. List&lt;Product&gt;
	 * @return the type of the elements, or null if it is unknown
	 */
	public static Type getElementType(Type type) {
		if (!(type instanceof ParameterizedType))
			return null;

		Type[] arguments = ((ParameterizedType) type).getActualTypeArguments();
		return arguments.length == 1 ? arguments[0] : null;
	}

	/**
	 * Gets the class behind a generic type
	 * 
	 * @param type the generic type
	 * @return the class, or null if it is unknown
	 */
	public static Class<?> toClass(Type type) {
		if (type instanceof Class<?>)
			return (Class<?>) type;

		if (type instanceof ParameterizedType)
			return toClass(((ParameterizedType) type).getRawType());

		if (type instanceof WildcardType)
			return toClass(((WildcardType) type).getUpperBounds()[0]);

		if (type instanceof TypeVariable<?>)
			return toClass(((TypeVariable<?>) type).getBounds()[0]);

		return null;
	}

	/**
	 * Checks if the type is a simple value (number, text, date, enum...), having nothing to be mapped
	 */
	public static boolean isSimpleValue(Class<?> type) {
		return PRIMITIVES.contains(type) 
			|| Enum.class.isAssignableFrom(type)
			|| Number.class.isAssignableFrom(type)
			|| type.getName().startsWith("java.time.")
			|| type == UUID.class
			|| Date.class.isAssignableFrom(type);
	}

	/**
	 * Checks if the elements need to be mapped to be placed in the destination collection
	 * 
	 * @param source the type of the source elements, null if it is unknown
	 * @param destination the type of the destination elements, null if it is unknown
	 * @return true if they need to be mapped, false if the same elements can be used
	 */
	public static boolean needsMapping(Type source, Type destination) {
		Class<?> destinationClass = toClass(destination);

		if (destinationClass == null || destinationClass == Object.class || destination.equals(source))
			return false;

		Class<?> sourceClass = toClass(source);
		if (sourceClass == null)
			return true;

		// Collection of collections
		if (Collection.class.isAssignableFrom(sourceClass) && Collection.class.isAssignableFrom(destinationClass))
			return needsMapping(getElementType(source), getElementType(destination));

		return !destinationClass.isAssignableFrom(sourceClass) && !isSimpleValue(sourceClass);
	}

	/**
	 * Creates an empty collection that can be assigned to the provided type
	 * 
	 * @param type the collection type
	 * @return the collection, or null if the type is not supported
	 */
	@SuppressWarnings("unchecked")
	public static Collection<Object> create(Class<?> type) {
		if (type.isAssignableFrom(ArrayList.class))
			return new ArrayList<>();

		if (type.isAssignableFrom(LinkedHashSet.class))
			return new LinkedHashSet<>();

		if (type.isAssignableFrom(TreeSet.class))
			return new TreeSet<>();

		if (type.isAssignableFrom(ArrayDeque.class))
			return new ArrayDeque<>();

		if (type.isInterface() || Modifier.isAbstract(type.getModifiers()))
			return null;

		try {
			return (Collection<Object>) type.getConstructor().newInstance();
		} catch (Exception e) {
			return null;
		}
	}
}
