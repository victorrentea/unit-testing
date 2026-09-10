package victor.testing.mutation;

import lombok.NonNull;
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

  @Test
  void valid() {
    Customer aCustomer = aValidCustomer();
    validator.validate(aCustomer);
  }

  @Test
  void invalidName() {
    Customer aCustomer = aValidCustomer().setName(null);

    // NICIODATA LA BIROU nu folosi asssssertiile din org.junit.Assert:
    assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> validator.validate(aCustomer));

    // ci AssertJ
    assertThatThrownBy(() -> validator.validate(aCustomer))
            .isInstanceOf(IllegalArgumentException.class);
  }

}