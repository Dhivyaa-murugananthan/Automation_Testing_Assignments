
package com.parabank.tests.unit;

import java.math.BigDecimal;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.parabank.utils.CurrencyUtils;

public class CurrencyUtilsTest {

    // TC_CUR_001 - Valid currency formats
    @Test(dataProvider = "validCurrencyData")
    public void verifyValidCurrencyFormat(
            String currencyText) {

        Assert.assertTrue(
                CurrencyUtils.isValidCurrencyFormat(
                        currencyText
                ),
                "Valid currency was rejected: "
                        + currencyText
        );

        System.out.println(
                "TC_CUR_001 - Valid currency format: ["
                + currencyText + "] : PASSED"
        );
    }

    @DataProvider(name = "validCurrencyData")
    public Object[][] validCurrencyData() {

        return new Object[][] {

            {"$515.50"},
            {"$1,250.75"},
            {"$0.00"},
            {"-$100.50"},
            {"$-100.50"},
            {"$1,234,567.89"},
            {"$1000000.00"},
            {"  $515.50  "}
        };
    }

    // TC_CUR_002 - Invalid currency formats
    @Test(dataProvider = "invalidCurrencyData")
    public void verifyInvalidCurrencyFormat(
            String currencyText) {

        Assert.assertFalse(
                CurrencyUtils.isValidCurrencyFormat(
                        currencyText
                ),
                "Invalid currency was accepted: "
                        + currencyText
        );

        System.out.println(
                "TC_CUR_002 - Invalid currency format: ["
                + currencyText + "] : PASSED"
        );
    }

    @DataProvider(name = "invalidCurrencyData")
    public Object[][] invalidCurrencyData() {

        return new Object[][] {

            {null},
            {""},
            {"   "},
            {"515.50"},
            {"$515"},
            {"$515.5"},
            {"$515.500"},
            {"$12,34.50"},
            {"$ABC"},
            {"$$100.00"},
            {"--$100.00"},
            {"$100.00abc"},
            {"€100.00"}
        };
    }

    // TC_CUR_003 to TC_CUR_008 - Currency parsing
    @Test(dataProvider = "currencyParsingData")
    public void verifyCurrencyParsing(
            String testId,
            String scenario,
            String currencyText,
            String expectedValue) {

        BigDecimal expectedAmount =
                new BigDecimal(expectedValue);

        BigDecimal actualAmount =
                CurrencyUtils.parseCurrency(currencyText);

        Assert.assertEquals(
                actualAmount,
                expectedAmount,
                "Currency parsing failed for: "
                        + currencyText
        );

        System.out.println(
                testId + " - " + scenario
                + " : PASSED"
        );

        System.out.println(
                "Parsed amount: "
                + actualAmount.toPlainString()
        );
    }

    @DataProvider(name = "currencyParsingData")
    public Object[][] currencyParsingData() {

        return new Object[][] {

            {
                "TC_CUR_003",
                "Positive balance",
                "$515.50",
                "515.50"
            },

            {
                "TC_CUR_004",
                "Comma-separated balance",
                "$1,250.75",
                "1250.75"
            },

            {
                "TC_CUR_005",
                "Zero balance",
                "$0.00",
                "0.00"
            },

            {
                "TC_CUR_006",
                "Negative balance",
                "-$100.50",
                "-100.50"
            },

            {
                "TC_CUR_007",
                "Alternate negative format",
                "$-100.50",
                "-100.50"
            },

            {
                "TC_CUR_008",
                "Currency with whitespace",
                "  $515.50  ",
                "515.50"
            }
        };
    }

    // TC_CUR_009 - Invalid currency parsing
    @Test(dataProvider = "invalidCurrencyData")
    public void verifyInvalidCurrencyParsing(
            String currencyText) {

        Assert.expectThrows(
                IllegalArgumentException.class,
                () -> CurrencyUtils.parseCurrency(
                        currencyText
                )
        );

        System.out.println(
                "TC_CUR_009 - Invalid currency rejected: ["
                + currencyText + "] : PASSED"
        );
    }

    // TC_CUR_010 - Financial calculation precision
    @Test
    public void verifyFinancialAdditionPrecision() {

        BigDecimal amount1 =
                CurrencyUtils.parseCurrency("$0.10");

        BigDecimal amount2 =
                CurrencyUtils.parseCurrency("$0.20");

        BigDecimal actualTotal =
                amount1.add(amount2);

        BigDecimal expectedTotal =
                new BigDecimal("0.30");

        Assert.assertEquals(
                actualTotal,
                expectedTotal,
                "Financial addition precision is incorrect"
        );

        System.out.println(
                "TC_CUR_010 - Financial precision : PASSED"
        );

        System.out.println(
                "Calculated total: "
                + actualTotal.toPlainString()
        );
    }

    // TC_CUR_011 - Equal monetary amounts
    @Test
    public void verifyEqualAmounts() {

        BigDecimal expectedAmount =
                new BigDecimal("515.50");

        BigDecimal actualAmount =
                new BigDecimal("515.500");

        Assert.assertTrue(
                CurrencyUtils.areAmountsEqual(
                        expectedAmount,
                        actualAmount
                ),
                "Numerically equal amounts were rejected"
        );

        System.out.println(
                "TC_CUR_011 - Equal amounts : PASSED"
        );
    }

    // TC_CUR_012 - Unequal monetary amounts
    @Test
    public void verifyUnequalAmounts() {

        BigDecimal expectedAmount =
                new BigDecimal("515.50");

        BigDecimal actualAmount =
                new BigDecimal("515.51");

        Assert.assertFalse(
                CurrencyUtils.areAmountsEqual(
                        expectedAmount,
                        actualAmount
                ),
                "Different monetary amounts were treated as equal"
        );

        System.out.println(
                "TC_CUR_012 - Unequal amounts : PASSED"
        );
    }

    // TC_CUR_013 - Null amount comparison
    @Test(dataProvider = "nullAmountData")
    public void verifyNullAmountComparison(
            BigDecimal expectedAmount,
            BigDecimal actualAmount) {

        Assert.expectThrows(
                IllegalArgumentException.class,
                () -> CurrencyUtils.areAmountsEqual(
                        expectedAmount,
                        actualAmount
                )
        );

        System.out.println(
                "TC_CUR_013 - Null amount rejected : PASSED"
        );
    }

    @DataProvider(name = "nullAmountData")
    public Object[][] nullAmountData() {

        return new Object[][] {

            {null, new BigDecimal("100.00")},
            {new BigDecimal("100.00"), null},
            {null, null}
        };
    }
}
