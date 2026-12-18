
package com.parabank.tests.unit;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.parabank.models.CustomerData;
import com.parabank.models.PayeeData;
import com.parabank.utils.TestDataGenerator;

@Test(groups = {"unit", "test-data", "regression"})
public class TestDataGeneratorTest {

    // ==========================================
    // CUSTOMER TEST DATA VALIDATION
    // ==========================================

    @Test
    public void verifyUniqueUsernameGeneration() {

        CustomerData customer1 =
                TestDataGenerator.generateValidCustomer();

        CustomerData customer2 =
                TestDataGenerator.generateValidCustomer();

        Assert.assertNotEquals(
                customer1.getUsername(),
                customer2.getUsername(),
                "Generated usernames must be different"
        );

        System.out.println(
                "Customer 1: " + customer1.getUsername());

        System.out.println(
                "Customer 2: " + customer2.getUsername());

        System.out.println(
                "TC_DATA_001 - Unique username generation: PASSED");
    }

    @Test
    public void verifyPasswordConfirmation() {

        CustomerData customer =
                TestDataGenerator.generateValidCustomer();

        Assert.assertNotNull(
                customer.getPassword(),
                "Generated password must not be null"
        );

        Assert.assertFalse(
                customer.getPassword().isBlank(),
                "Generated password must not be blank"
        );

        Assert.assertTrue(
                customer.getPassword()
                        .equals(customer.getConfirmPassword()),
                "Password and confirmation must match"
        );

        System.out.println(
                "TC_DATA_002 - Password confirmation validation: PASSED");
    }

    @Test
    public void verifyIndependentCustomerObjects() {

        CustomerData customer1 =
                TestDataGenerator.generateValidCustomer();

        CustomerData customer2 =
                TestDataGenerator.generateValidCustomer();

        Assert.assertNotSame(
                customer1,
                customer2,
                "Customer objects must be independent"
        );

        String originalFirstName =
                customer2.getFirstName();

        customer1.setFirstName("Modified");

        Assert.assertEquals(
                customer2.getFirstName(),
                originalFirstName,
                "Modifying one customer must not affect another"
        );

        System.out.println(
                "TC_DATA_003 - Customer object independence: PASSED");
    }

    @Test
    public void verifyEmptyCustomerGeneration() {

        CustomerData customer =
                TestDataGenerator.generateEmptyCustomer();

        Assert.assertEquals(customer.getFirstName(), "");
        Assert.assertEquals(customer.getLastName(), "");
        Assert.assertEquals(customer.getAddress(), "");
        Assert.assertEquals(customer.getCity(), "");
        Assert.assertEquals(customer.getState(), "");
        Assert.assertEquals(customer.getZipCode(), "");
        Assert.assertEquals(customer.getPhoneNumber(), "");
        Assert.assertEquals(customer.getSsn(), "");
        Assert.assertEquals(customer.getUsername(), "");

        Assert.assertTrue(
                "".equals(customer.getPassword()),
                "Password must be empty"
        );

        Assert.assertTrue(
                "".equals(customer.getConfirmPassword()),
                "Password confirmation must be empty"
        );

        System.out.println(
                "TC_DATA_004 - Empty customer generation: PASSED");
    }

    // ==========================================
    // PAYEE TEST DATA VALIDATION
    // ==========================================

    @Test
    public void verifyValidPayeeGeneration() {

        PayeeData payee =
                TestDataGenerator.generateValidPayee();

        Assert.assertNotNull(
                payee,
                "Generated payee must not be null"
        );

        assertNonBlank(payee.getName(), "Payee name");
        assertNonBlank(payee.getAddress(), "Address");
        assertNonBlank(payee.getCity(), "City");
        assertNonBlank(payee.getState(), "State");
        assertNonBlank(payee.getZipCode(), "Zip code");
        assertNonBlank(payee.getPhoneNumber(), "Phone number");
        assertNonBlank(payee.getAccountNumber(), "Account number");

        assertNonBlank(
                payee.getVerifyAccountNumber(),
                "Verify account number"
        );

        System.out.println(
                "TC_DATA_005 - Valid payee generation: PASSED");
    }

    @Test
    public void verifyPayeeAccountNumberFormat() {

        for (int i = 0; i < 100; i++) {

            String accountNumber =
                    TestDataGenerator.generatePayeeAccountNumber();

            Assert.assertNotNull(
                    accountNumber,
                    "Generated account number must not be null"
            );

            Assert.assertTrue(
                    accountNumber.matches("[1-9][0-9]{5}"),
                    "Expected a six-digit numeric account number: "
                            + accountNumber
            );
        }

        PayeeData payee =
                TestDataGenerator.generateValidPayee();

        Assert.assertTrue(
                payee.getAccountNumber()
                        .matches("[1-9][0-9]{5}"),
                "Generated payee account number format is invalid"
        );

        System.out.println(
                "100 generated account numbers validated");

        System.out.println(
                "TC_DATA_006 - Payee account number format: PASSED");
    }

    @Test
    public void verifyPayeeAccountConfirmation() {

        PayeeData payee =
                TestDataGenerator.generateValidPayee();

        assertNonBlank(
                payee.getAccountNumber(),
                "Account number"
        );

        Assert.assertEquals(
                payee.getVerifyAccountNumber(),
                payee.getAccountNumber(),
                "Account number and confirmation must match"
        );

        System.out.println(
                "Generated payee account: "
                        + payee.getAccountNumber());

        System.out.println(
                "TC_DATA_007 - Payee account confirmation: PASSED");
    }

    @Test
    public void verifyIndependentPayeeObjects() {

        PayeeData payee1 =
                TestDataGenerator.generateValidPayee();

        PayeeData payee2 =
                TestDataGenerator.generateValidPayee();

        Assert.assertNotSame(
                payee1,
                payee2,
                "Payee objects must be independent"
        );

        String originalName =
                payee2.getName();

        String originalAddress =
                payee2.getAddress();

        String originalAccountNumber =
                payee2.getAccountNumber();

        String originalVerifyAccountNumber =
                payee2.getVerifyAccountNumber();

        payee1.setName("");
        payee1.setAddress("Modified Address");
        payee1.setAccountNumber("ABC123");
        payee1.setVerifyAccountNumber("ABC456");

        Assert.assertEquals(
                payee2.getName(),
                originalName
        );

        Assert.assertEquals(
                payee2.getAddress(),
                originalAddress
        );

        Assert.assertEquals(
                payee2.getAccountNumber(),
                originalAccountNumber
        );

        Assert.assertEquals(
                payee2.getVerifyAccountNumber(),
                originalVerifyAccountNumber
        );

        System.out.println(
                "TC_DATA_008 - Payee object independence: PASSED");
    }

    @Test
    public void verifyEmptyPayeeGeneration() {

        PayeeData payee =
                TestDataGenerator.generateEmptyPayee();

        Assert.assertNotNull(
                payee,
                "Empty payee object must not be null"
        );

        Assert.assertEquals(payee.getName(), "");
        Assert.assertEquals(payee.getAddress(), "");
        Assert.assertEquals(payee.getCity(), "");
        Assert.assertEquals(payee.getState(), "");
        Assert.assertEquals(payee.getZipCode(), "");
        Assert.assertEquals(payee.getPhoneNumber(), "");
        Assert.assertEquals(payee.getAccountNumber(), "");
        Assert.assertEquals(payee.getVerifyAccountNumber(), "");

        System.out.println(
                "TC_DATA_009 - Empty payee generation: PASSED");
    }

    // ==========================================
    // COMMON ASSERTION HELPER
    // ==========================================

    private void assertNonBlank(
            String value,
            String fieldName) {

        Assert.assertNotNull(
                value,
                fieldName + " must not be null"
        );

        Assert.assertFalse(
                value.isBlank(),
                fieldName + " must not be blank"
        );
    }
}
