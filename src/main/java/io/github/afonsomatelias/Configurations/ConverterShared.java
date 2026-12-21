package io.github.afonsomatelias.Configurations;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.github.afonsomatelias.Callback.ICallbacks.I1Fn;
import io.github.afonsomatelias.Callback.ICallbacks.ITypeResolver;
import io.github.afonsomatelias.Options.MappingObjectActions;
import io.github.afonsomatelias.Options.MemberMapping.FieldMemberMapping;
import io.github.afonsomatelias.Options.MemberMapping.MethodMemberMapping;

public final class ConverterShared {
	public boolean SILENT_LOGS = false;
	public boolean USE_MAPPING_CONFIG = false;
	// public boolean USE_FIELD_FALLBACK_IN_IPROJECTION = false;
	
	/** Mapping configurations, by mapping name (source:destination) */
	public final Map<String, MappingConfig> configurations = new HashMap<>();
	public final Map<String, I1Fn<Object, Object>> tranformations = new HashMap<>();

	public final Map<String, Map<Field, FieldMemberMapping>> forMemberFieldMapping = new HashMap<>();
	public final Map<String, Map<Method, MethodMemberMapping>> forMemberMethodMapping = new HashMap<>();
	
	public final Map<String, MappingObjectActions<Object, Object>> globalActionOptions = new HashMap<>();

	public final Set<String> classTypesToIgnore = new HashSet<>();

	public final Map<Class<?>, ITypeResolver> typeResolvers = new HashMap<>();

	// Configurations where the source is an interface, e.g. Map.class or a projection
	private final List<MappingConfig> interfaceConfigurations = new ArrayList<>();

	private static String nameOf(Class<?> source, Class<?> destination) {
		return source.getName() + ":" + destination.getName();
	}

	/**
	 * Registers a mapping configuration
	 * 
	 * @param source the source type
	 * @param destination the destination type
	 */
	public void addMapping(Class<?> source, Class<?> destination) {
		MappingConfig config = new MappingConfig(source, destination);
		MappingConfig previous = configurations.put(nameOf(source, destination), config);

		if (previous == null && source.isInterface())
			interfaceConfigurations.add(config);
	}

	/**
	 * Gets the name used to register the options of a mapping. If the source type itself 
	 * is not configured, an interface implemented by it can be used.
	 * 
	 * @param source the source type
	 * @param destination the destination type
	 * @return the mapping name
	 */
	public String getMappingName(Class<?> source, Class<?> destination) {
		String name = nameOf(source, destination);

		if (interfaceConfigurations.isEmpty() || configurations.containsKey(name))
			return name;

		for (MappingConfig config : interfaceConfigurations)
			if (config.getDestination() == destination && config.getSource().isAssignableFrom(source))
				return nameOf(config.getSource(), destination);

		return name;
	}

	/**
	 * Checks if there is a configuration to map these types
	 */
	public boolean hasMapping(Class<?> source, Class<?> destination) {
		return configurations.containsKey(getMappingName(source, destination));
	}

	/**
	 * Checks if the type was registered to be ignored globally
	 */
	public boolean isSkipType(Class<?> type) {
		return !classTypesToIgnore.isEmpty() && (
			classTypesToIgnore.contains(type.getName()) || 
			classTypesToIgnore.contains(type.getSimpleName())
		);
	}
}
