package io.github.afonsomatelias;

import java.util.List;

import io.github.afonsomatelias.Configurations.ConverterShared;
import io.github.afonsomatelias.Core.ListMapper;
import io.github.afonsomatelias.Core.ObjectMapper;
import io.github.afonsomatelias.Core.Interfaces.IListMapper;
import io.github.afonsomatelias.Core.Interfaces.IObjectMapper;


public abstract class Converter implements IConverter {
	/**
	 * Default Converter
	 */
	public Converter() {
		this.shared = new ConverterShared();
	}

	/**
	 * Creates a Converter that uses the configuration of another one
	 * 
	 * @param shared the configuration to be used
	 */
	protected Converter(ConverterShared shared) {
		this.shared = shared;
	}

	// All the public properties that will e shared between inner instances
	protected final ConverterShared shared;

	/**
	 * Creates Mapping Processor for the {@link Entry} Object
	 * 
	 * @param <Entry>    	the {@link Entry} Type
	 * @param entry 		the {@link Entry} Object to be mapped
	 * @return the Processor the where having all the all the different methods to
	 *         perform
	 */
	@Override
	public <Entry> IObjectMapper<Entry> map(Entry entry) {
		return new ObjectMapper<>(this, shared, entry);
	}

	/**
	 * Creates Mapping Processor for the {@link Entry} Object
	 * 
	 * @param <Entry>    	the {@link Entry} Type
	 * @param entry 		the {@link Entry} Object to be mapped
	 * @return the Processor the where having all the all the different methods to
	 *         perform
	 */
	@Override
	public <Entry> IListMapper<Entry> map(List<Entry> entry) {
		return new ListMapper<>(this, shared, entry);
	}
}
