package io.github.afonsomatelias.Core.Base;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Stores the objects already mapped, to use the same instance if they are found again.
 * 
 * The sources are compared by reference, because the identity hash code by itself
 * is not unique and can not be used to tell two objects apart.
 */
public final class MappedObjects {
	// Only created when needed, not all the mappers use it
	private Map<Object, List<Object>> destinations = null;

	/**
	 * Gets the instance the source was already mapped to
	 * 
	 * @param source the source object
	 * @param type the type needed
	 * @return an instance compatible with the type, or null if there is none
	 */
	public Object find(Object source, Class<?> type) {
		if (destinations == null)
			return null;

		for (Object destination : destinations.getOrDefault(source, Collections.emptyList()))
			if (type.isInstance(destination))
				return destination;

		return null;
	}

	/**
	 * Registers the instance that the source is being mapped to
	 */
	public void add(Object source, Object destination) {
		if (destinations == null)
			destinations = new IdentityHashMap<>();

		List<Object> current = destinations.get(source);

		// Most of the objects are only mapped to one type
		if (current == null) {
			destinations.put(source, Collections.singletonList(destination));
			return;
		}

		List<Object> all = new ArrayList<>(current);
		all.add(destination);
		destinations.put(source, all);
	}
}
