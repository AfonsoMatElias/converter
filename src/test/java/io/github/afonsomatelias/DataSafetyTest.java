package io.github.afonsomatelias;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

import io.github.afonsomatelias.Configurations.ConverterConfiguration;

/**
 * Tests to make sure that the mapping does not mix or expose data.
 */
public class DataSafetyTest {
    public enum Role { ADMIN, GUEST }

    public static class Address {
        private String street = "Street";
        private String secret = "secret";

        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }
        public String getSecret() { return secret; }
    }

    public static class AddressDto {
        private String street;

        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }
    }

    public static class AddressSummary {
        private String street;

        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }
    }

    public interface AddressProjection { String getStreet(); }

    public static class Person {
        List<Address> list;
        Set<Address> set;
        List<List<Address>> nested;
        List<Address> projections;
        List<Role> roles;
        List<String> tags;
        List<Person> friends;

        public void setTags(List<String> tags) { this.tags = tags; }
    }

    public static class PersonDto {
        List<AddressDto> list;
        Set<AddressDto> set;
        List<List<AddressDto>> nested;
        List<AddressProjection> projections;
        List<String> roles;
        List<String> tags;
        List<PersonDto> friends;

        public void setTags(List<String> tags) { this.tags = tags; }
    }

    public static class Order {
        Address billing;
        Address shipping;

        public void setBilling(Address billing) { this.billing = billing; }
    }

    public static class OrderDto {
        AddressDto billing;
        AddressSummary shipping;

        public void setBilling(AddressDto billing) { this.billing = billing; }
    }

    public static class Row {
        int id;

        public Row(int id) { this.id = id; }
        public void setId(int id) { this.id = id; }
    }

    public static class RowDto {
        int id;

        public void setId(int id) { this.id = id; }
    }

    public static class Account {
        String name = "name";
        String password = "password";
        int level = 7;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public Integer getLevel() { return level; }
    }

    public interface AccountProjection {
        String getName();
        String getPassword();
        Integer getLevel();
    }

    /** Only has getters, so it is handled as a projection */
    public static class AccountView implements AccountProjection {
        public String getName() { return "name"; }
        public String getPassword() { return "password"; }
        public Integer getLevel() { return 7; }
    }

    private static Map<String, Object> accountMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "name");
        map.put("password", "password");
        return map;
    }

    // Already mapped objects

    @Test
    public void shouldNotMixObjectsHavingTheSameIdentityHashCode() {
        List<Row> rows = new ArrayList<>();
        // Enough objects to have repeated identity hash codes
        for (int i = 0; i < 400000; i++) rows.add(new Row(i));

        List<RowDto> dtos = new ConverterConfiguration().map(rows).to(RowDto.class);

        assertEquals(rows.size(), dtos.size());
        for (int i = 0; i < dtos.size(); i++) assertEquals(i, dtos.get(i).id);
    }

    @Test
    public void shouldMapTheSameObjectToDifferentTypes() {
        Order order = new Order();
        order.billing = order.shipping = new Address();

        OrderDto dto = new ConverterConfiguration().map(order).to(OrderDto.class);

        assertEquals("Street", dto.billing.street);
        assertEquals("Street", dto.shipping.street);
    }

    public static class DetailedPersonDto extends PersonDto {
        String details;

        public void setDetails(String details) { this.details = details; }
    }

    @Test
    public void shouldUseTheSameInstanceIfItIsCompatibleWithTheType() {
        Person person = new Person();
        person.friends = Arrays.asList(person);

        DetailedPersonDto dto = new ConverterConfiguration().map(person).to(DetailedPersonDto.class);

        assertSame(dto, dto.friends.get(0));
    }

    // Collections

    @Test
    public void shouldMapTheItemsOfCollectionFields() {
        Person person = new Person();
        person.list = Arrays.asList(new Address(), null);
        person.set = new LinkedHashSet<>(Arrays.asList(new Address()));
        person.nested = Arrays.asList(Arrays.asList(new Address()));
        person.projections = Arrays.asList(new Address());

        PersonDto dto = new ConverterConfiguration().map(person).to(PersonDto.class);

        assertEquals(2, dto.list.size());
        assertEquals(AddressDto.class, ((Object) dto.list.get(0)).getClass());
        assertEquals("Street", dto.list.get(0).street);
        assertNull(dto.list.get(1));
        assertEquals(AddressDto.class, ((Object) dto.set.iterator().next()).getClass());
        assertEquals(AddressDto.class, ((Object) dto.nested.get(0).get(0)).getClass());
        assertFalse((Object) dto.projections.get(0) instanceof Address);
        assertEquals("Street", dto.projections.get(0).getStreet());
    }

    @Test
    public void shouldKeepCollectionsWithNothingToMap() {
        Person person = new Person();
        person.tags = Arrays.asList("a", null);
        person.roles = Arrays.asList(Role.ADMIN);

        PersonDto dto = new ConverterConfiguration().map(person).to(PersonDto.class);

        assertSame(person.tags, dto.tags);
        assertEquals(1, dto.roles.size());
    }

    @Test
    public void shouldMapCyclicCollections() {
        Person person = new Person();
        person.friends = Arrays.asList(person);

        PersonDto dto = new ConverterConfiguration().map(person).to(PersonDto.class);

        assertSame(dto, dto.friends.get(0));
    }

    // Skipping

    @Test
    public void shouldSkipGlobalTypesFromMapAndProjections() {
        ConverterConfiguration converter = new ConverterConfiguration(c -> c.skipTypes(String.class));

        Map<String, Object> map = accountMap();
        map.put("password", "changed");
        assertEquals("password", converter.map(map).to(Account.class).password);
        assertNull(converter.map(new Account()).to(AccountProjection.class).getPassword());
        assertEquals(Integer.valueOf(7), converter.map(new Account()).to(AccountProjection.class).getLevel());
    }

    @Test
    public void shouldSkipMembersOnProjections() {
        ConverterConfiguration converter = new ConverterConfiguration();

        AccountProjection projection = converter.map(new Account())
            .to(AccountProjection.class, options -> options.skipMembers("password"));

        assertEquals("name", projection.getName());
        assertNull(projection.getPassword());
    }

    public static class Target {
        String name;
        String password;

        public void setName(String name) { this.name = name; }
        public void setPassword(String password) { this.password = password; }
    }

    @Test
    public void shouldSkipMembersFromInterfaceToModel() {
        ConverterConfiguration converter = new ConverterConfiguration();
        Target inline = converter.map(new AccountView())
            .to(Target.class, options -> options.skipMembers("password"));

        assertEquals("name", inline.name);
        assertNull(inline.password);

        // The same, but configured with the interface
        converter.createMap(AccountProjection.class, Target.class).skipMember("password");
        Target configured = converter.map(new AccountView()).to(Target.class);

        assertEquals("name", configured.name);
        assertNull(configured.password);
    }

    // Mapping configuration

    @Test
    public void shouldRequireConfigurationFromMapAndProjections() {
        ConverterConfiguration converter = new ConverterConfiguration(c -> c.setUseMapConfiguration(true));

        assertNull(converter.map(accountMap()).to(Target.class));
        assertNull(converter.map(new AccountView()).to(Target.class));
        assertNull(converter.map(new Account()).to(AccountProjection.class));

        converter.createMap(Map.class, Target.class).skipMember("password");
        converter.createMap(AccountProjection.class, Target.class);
        converter.createMap(Account.class, AccountProjection.class);

        Target fromMap = converter.map(accountMap()).to(Target.class);
        assertEquals("name", fromMap.name);
        assertNull(fromMap.password);
        assertEquals("name", converter.map(new AccountView()).to(Target.class).name);
        assertEquals("name", converter.map(new Account()).to(AccountProjection.class).getName());
    }

    @Test
    public void shouldAllowManyDestinationsForTheSameSource() {
        ConverterConfiguration converter = new ConverterConfiguration(c -> {
            c.setUseMapConfiguration(true);
            c.createMap(Address.class, AddressDto.class);
            c.createMap(Address.class, AddressSummary.class);
        });

        assertNotNull(converter.map(new Address()).to(AddressDto.class));
        assertNotNull(converter.map(new Address()).to(AddressSummary.class));
    }

    @Test
    public void shouldUseTheConfigurationOnNestedMap() {
        ConverterConfiguration converter = new ConverterConfiguration(c -> {
            c.addTransform(String.class, String.class, value -> "changed");
            c.createMap(Order.class, OrderDto.class)
                .forMember("billing", (src, mapper) -> mapper.map(src.billing).to(AddressDto.class));
        });
        Order order = new Order();
        order.billing = new Address();

        assertEquals("changed", converter.map(order).to(OrderDto.class).billing.street);
    }
}
