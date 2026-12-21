package io.github.afonsomatelias.Core;


import static io.github.afonsomatelias.Helpers.Global.getListEnumType;
import static io.github.afonsomatelias.Helpers.Global.isAnInterface;
import static io.github.afonsomatelias.Helpers.Global.isArray;
import static io.github.afonsomatelias.Helpers.Global.toLower1Char;

import java.util.ArrayList;
import java.util.Map;

import io.github.afonsomatelias.Converter;
import io.github.afonsomatelias.Configurations.ConverterShared;
import io.github.afonsomatelias.Core.Base.BaseCore;
import io.github.afonsomatelias.Core.Base.MappedObjects;
import io.github.afonsomatelias.Core.Base.ProxyInterface;
import io.github.afonsomatelias.Core.Mappers.ComunMapper;
import io.github.afonsomatelias.Core.Mappers.HashMapToModelMapper;
import io.github.afonsomatelias.Core.Mappers.InterfaceToModelMapper;
import io.github.afonsomatelias.Core.Mappers.ModelToInterfaceMapper;
import io.github.afonsomatelias.Enums.CollectionTypeEnum;
import io.github.afonsomatelias.Helpers.$$;
import io.github.afonsomatelias.Options.MappingActions;

public abstract class Mapper<Entry> extends BaseCore<Entry> {	
	/**
	 * Default Constructor
	 * 
	 * @param shared the {@link ConverterShared} instance
	 * @param entry the {@link Entry} object
	 */
	public Mapper(
		Converter converter, 
		ConverterShared shared, 
		Entry entry, 
		MappingActions localActionOptions,
		MappedObjects mappedObject
	) {
		super(converter, shared, entry, localActionOptions, mappedObject);
	}

	@SuppressWarnings("unchecked")
	protected Object toDestination(Class<?> destinationClass) {
		Entry source = entry;

		if (source == null)
			return null;

		Class<?> sourceClass = null;

		// If it is an array
		if (isArray(source)) {
			// Get the first element
			Object firstItem = null;

			try {
				for (Object sourceItem : (Iterable<Object>) source)
					if ((firstItem = sourceItem) != null) break;
			} catch (Exception e) {}

			// If it is null, it means that it's empty
			if (firstItem == null) {
				return getListEnumType(source.getClass()) == CollectionTypeEnum.ARRAY 
					? new Object[0] 
					: new ArrayList<>();
			}

			sourceClass = firstItem != null ? firstItem.getClass() : source.getClass();
		} else {
			// Otherwise, get the default class 
			sourceClass = source.getClass();
		}

		// HashMapToModelClassMapper -> Project
		if (source instanceof Map<?, ?> && (destinationClass instanceof Object)) {
			return new HashMapToModelMapper<Entry>(this)
				.mapToDestination(destinationClass);
		}
		
		// InterfaceToModelMapper -> Project
		if (
			isAnInterface(sourceClass) && (destinationClass instanceof Object)
		) {
			return new InterfaceToModelMapper<Entry>(this)
				.mapToDestination(destinationClass);
		}
		
		// ModelToInterfaceMapper -> project
		if (source instanceof Object && isAnInterface(destinationClass)) {
			return new ModelToInterfaceMapper<Entry>(this)
				.mapToDestination(destinationClass);
		}

		// Map to Default
		return new ComunMapper<Entry>(this)
		.mapToDestination(destinationClass);
	}

	/**
	 * Checks if the type needs to be ignored, globally or in the current mapping
	 * 
	 * @param type the destination type
	 * @return true if it must not be mapped
	 */
	protected boolean isSkippedType(Class<?> type) {
		return shared.isSkipType(type) 
			|| localActionOptions.isSkipType(type) 
			|| localActionOptions.isSkipType(type.getSimpleName());
	}

	/**
	 * Checks if the member behind an accessor needs to be ignored in the current mapping. 
	 * Both the method name (getName) and the property name (name) are accepted.
	 * 
	 * @param methodName the getter or setter name
	 * @return true if it must not be mapped
	 */
	protected boolean isSkippedAccessor(String methodName) {
		if (localActionOptions.isSkipMember(methodName))
			return true;

		int prefix = methodName.startsWith("get") || methodName.startsWith("set") ? 3 
			: methodName.startsWith("is") ? 2 : 0;

		if (prefix == 0 || methodName.length() == prefix)
			return false;

		String property = methodName.substring(prefix);
		return localActionOptions.isSkipMember(property) 
			|| localActionOptions.isSkipMember(toLower1Char(property));
	}

	/**
	 * Checks if the mapping is allowed, when only configured mappings can be used
	 * 
	 * @param source the source type
	 * @param destination the destination type
	 * @return false, after reporting it, if there is no configuration for these types
	 */
	protected boolean isMappingAllowed(Class<?> source, Class<?> destination) {
		if (!shared.USE_MAPPING_CONFIG || source == destination || shared.hasMapping(source, destination))
			return true;

		$$.err("No mapping configuration found to map: " + source.getName() + " to " + destination.getName());
		return false;
	}

	/**
	 * Projects the source object to an interface
	 * 
	 * @param source the object to be projected
	 * @param interfaceClass the interface
	 * @return the projection, or null if the mapping is not allowed
	 */
	protected Object toProjection(Object source, Class<?> interfaceClass) {
		if (source == null || !isMappingAllowed(source.getClass(), interfaceClass))
			return null;

		return new ProxyInterface<>(
			converter, shared, source, interfaceClass, localActionOptions.onlySkips()
		).build();
	}

	protected Object fromDestination(Object $source) {
		return new ComunMapper<>(this)
					.mapFromDestination($source);
	}
}
