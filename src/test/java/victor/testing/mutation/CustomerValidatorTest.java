package victor.testing.mutation;

import lombok.NonNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatExceptionOfType;

class CustomerValidatorTest {
  CustomerValidator validator = new CustomerValidator();

  Customer aValidCustomer() {
    return new Customer()
            .setName("::name::")
            .setEmail("::email::")
            .setAddress(new Address()
                    .setCity("::city::"));
  }
  Customer customer = aValidCustomer();
  // morala: Nu te jena să lași pe câmpuri gunoi, datele. Că îți dă oricum recreere de instanță pentru testul următor.

  public CustomerValidatorTest() {
    System.out.println("pt fiecare @Test +1 instanta");
  }

  @Test
  void valid() {
    validator.validate(customer);
  }

  @Test
  void invalidName() {
    customer.setName(null);

    assertThatThrownBy(() -> validator.validate(customer))
            .isInstanceOf(IllegalArgumentException.class);
  }

    @Test
    void invalidEmail() {
        customer.setEmail(null);

        assertThatThrownBy(() -> validator.validate(customer))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void invalidCity() {
        customer.getAddress().setCity(null);

        assertThatThrownBy(() -> validator.validate(customer))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void invalidCityTooShort() {
        customer.getAddress().setCity("ab");

        assertThatThrownBy(() -> validator.validate(customer))
                .isInstanceOf(IllegalArgumentException.class);
    }

}