package com.example

import com.example.data.CommitmentKind
import com.example.data.TransactionCategory
import com.example.data.TransactionType
import com.example.parser.TransactionSmsParser
import com.example.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ExampleUnitTest {

    @Test
    fun `parses hdfc salary credit sms`() {
        val sms = "INR 85,000.00 credited to HDFC Bank A/c XX4821 on 26-11-26. Info: ACME TECH SALARY"
        val parsed = TransactionSmsParser.parse("", sms)
        assertNotNull(parsed)
        assertEquals(TransactionType.CREDIT, parsed!!.type)
        assertEquals(85000.0, parsed.amount, 0.01)
        assertEquals("4821", parsed.last4Digits)
        assertFalse(parsed.isCardHint)
        assertTrue(parsed.merchantOrPayee.contains("SALARY", ignoreCase = true))
    }

    @Test
    fun `parses icici credit card spend sms`() {
        val sms = "Rs.1,849.50 spent on ICICI Credit Card XX9012 at SWIGGY INSTAMART on 26-Nov-26."
        val parsed = TransactionSmsParser.parse("", sms)
        assertNotNull(parsed)
        assertEquals(TransactionType.DEBIT, parsed!!.type)
        assertEquals(1849.50, parsed.amount, 0.01)
        assertEquals("9012", parsed.last4Digits)
        assertTrue(parsed.isCardHint)
        assertTrue(parsed.merchantOrPayee.contains("SWIGGY", ignoreCase = true))
    }

    @Test
    fun `parses gpay upi payment and detects emi keyword`() {
        val sms = "INR 14,250.00 debited from A/c XX4821 on 26-11-2026. Info: ACH/EMI/HDFC HOME LOAN"
        val parsed = TransactionSmsParser.parse("GPay", sms)
        assertNotNull(parsed)
        assertEquals(TransactionType.DEBIT, parsed!!.type)
        assertEquals(14250.0, parsed.amount, 0.01)
        assertTrue(parsed.hasRecurringKeyword)
        assertEquals(CommitmentKind.EMI, parsed.suggestedCommitmentKind)
    }

    @Test
    fun `parses netflix autopay as subscription`() {
        val sms = "Dear SBI User, your A/c XX3345 debited by Rs 649.00 towards NETFLIX.COM AUTOPAY."
        val parsed = TransactionSmsParser.parse("", sms)
        assertNotNull(parsed)
        assertTrue(parsed!!.hasRecurringKeyword)
        assertEquals(CommitmentKind.SUBSCRIPTION, parsed.suggestedCommitmentKind)
    }

    @Test
    fun `ignores otp and failed transaction alerts`() {
        val otp = "Your OTP for HDFC Bank transaction of Rs. 5,000 is 482910. Do not share."
        val failed = "Transaction of Rs. 1,200 on card XX1234 failed due to insufficient balance."
        assertNull(TransactionSmsParser.parse("", otp))
        assertNull(TransactionSmsParser.parse("", failed))
    }

    @Test
    fun `salary window wraps across month boundary with 3 day tolerance`() {
        val nov23 = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 23, 10, 0) }.timeInMillis
        val dec7 = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 7, 10, 0) }.timeInMillis
        val dec15 = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 15, 10, 0) }.timeInMillis

        assertTrue(Formatters.isWithinSalaryWindow(nov23, 25, 5, toleranceDays = 3))
        assertTrue(Formatters.isWithinSalaryWindow(dec7, 25, 5, toleranceDays = 3))
        assertFalse(Formatters.isWithinSalaryWindow(dec15, 25, 5, toleranceDays = 3))
    }

    @Test
    fun `parses debit sms with promotional offer footer but ignores pure promos`() {
        val realDebitWithFooter =
            "Rs. 620.00 debited from HDFC A/c XX4821 at ZOMATO on 03-12-26. Check exclusive offer on app."
        val purePromo =
            "Congratulations! You are eligible for a pre-approved loan offer of Rs. 5,00,000. Apply now!"

        val parsedDebit = TransactionSmsParser.parse("", realDebitWithFooter)
        assertNotNull(parsedDebit)
        assertEquals(TransactionType.DEBIT, parsedDebit!!.type)
        assertEquals(620.0, parsedDebit.amount, 0.01)
        assertEquals("4821", parsedDebit.last4Digits)

        assertNull(TransactionSmsParser.parse("", purePromo))
    }

    @Test
    fun `formats card expiry and overdue labels cleanly`() {
        assertEquals("09/28", Formatters.formatExpiryInput("0928"))
        assertEquals("09/2", Formatters.formatExpiryInput("09/2"))
        assertEquals("OVERDUE 2D", Formatters.formatDueLabel(-2))
        assertEquals("DUE TODAY", Formatters.formatDueLabel(0))
        assertEquals("DUE TOMORROW", Formatters.formatDueLabel(1))
        assertEquals("IN 5D", Formatters.formatDueLabel(5))
    }

    @Test
    fun `extracts available balance, bank name, and salary cycle from local sms`() {
        val sms = "INR 92,000.00 credited to A/c XX4821 on 28-11-26. Info: ACME SALARY. Avl Bal: INR 1,48,500.50"
        val parsed = TransactionSmsParser.parse("VM-HDFCBK-S", sms)
        assertNotNull(parsed)
        assertEquals(92000.0, parsed!!.amount, 0.01)
        assertEquals(148500.50, parsed.availableBalance!!, 0.01)
        assertEquals("HDFC Bank", parsed.detectedBankName)
        assertTrue(parsed.isSalaryHint)

        val dec5 = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 5, 10, 0) }.timeInMillis
        val cycle = Formatters.computePayCycleWindow(28, dec5)
        assertEquals(28, cycle.cycleDay)
        assertTrue(cycle.label.contains("28 NOV"))
        assertTrue(cycle.label.contains("27 DEC"))
    }

    @Test
    fun `extracts clean subscription name and categorizes food travel emi shopping bills`() {
        val netflix = TransactionSmsParser.parse(
            "VM-SBIINB",
            "Your A/c XX3345 debited by Rs 649.00 towards NETFLIX.COM AUTOPAY SI."
        )!!
        assertEquals("Netflix", netflix.merchantOrPayee)
        assertEquals(TransactionCategory.SUBSCRIPTION, netflix.category)

        val uber = TransactionSmsParser.parse(
            "VM-HDFCBK",
            "Rs. 340.00 debited from A/c XX4821 at UBER INDIA SYSTEMS on 05-12-26."
        )!!
        assertEquals(TransactionCategory.TRAVEL, uber.category)

        val swiggy = TransactionSmsParser.parse(
            "VM-ICICIB",
            "Rs. 520.00 spent on ICICI Card XX9012 at SWIGGY FOOD on 05-12-26."
        )!!
        assertEquals(TransactionCategory.FOOD, swiggy.category)

        val emi = TransactionSmsParser.parse(
            "VM-HDFCBK",
            "INR 14,250.00 debited from A/c XX4821. Info: ACH/EMI/HDFC HOME LOAN"
        )!!
        assertEquals(TransactionCategory.EMI, emi.category)

        val airtel = TransactionSmsParser.parse(
            "VM-AXISBK",
            "Rs. 999.00 debited from A/c XX1122 towards AIRTEL BROADBAND BILL."
        )!!
        assertEquals(TransactionCategory.BILLS, airtel.category)
    }
}
