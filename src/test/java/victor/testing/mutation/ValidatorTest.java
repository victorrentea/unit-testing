package victor.testing.mutation;

import org.junit.jupiter.api.Test;

public class ValidatorTest {

    @Test
    void testValidator() {
        CustomerValidator validator = new CustomerValidator();
        Customer customer = new Customer()
                .setName("::name::")
                .setEmail("::email::")
                .setAddress(new Address()
                        .setCity("::city::"));
        validator.validate(customer);
    }
}
