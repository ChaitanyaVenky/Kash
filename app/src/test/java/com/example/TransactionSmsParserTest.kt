package com.example

import com.example.data.CommitmentKind
import com.example.data.TransactionCategory
import com.example.data.TransactionType
import com.example.parser.TransactionSmsParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionSmsParserTest {

    @Test
    fun `parses bank debit SMS with available balance and Food category`() {
        val parsed = TransactionSmsParser.parse(
            title = "VM-HDFCBK",
            body = "Rs.1,849.00 debited from HDFC Bank A/c XX4821 on 10-12-26 to SWIGGY INSTAMART. Avl Bal: INR 1,48,500.00"
        )
        assertNotNull(parsed)
        assertEquals(TransactionType.DEBIT, parsed!!.type)
        assertEquals(1849.0, parsed.amount, 0.01)
        assertEquals("4821", parsed.last4Digits)
        assertEquals(148500.0, parsed.availableBalance!!, 0.01)
        assertEquals(TransactionCategory.FOOD, parsed.category)
    }

    @Test
    fun `parses Entertainment transactions accurately`() {
        val bms = TransactionSmsParser.parse(
            title = "ICICIB",
            body = "INR 920.00 spent on ICICI Credit Card XX9012 at BOOKMYSHOW PVR on 10-Dec-26."
        )
        assertNotNull(bms)
        assertEquals(TransactionCategory.ENTERTAINMENT, bms!!.category)
        assertTrue(bms.isCardHint)

        val steam = TransactionSmsParser.parse(
            title = "HDFCBK",
            body = "Rs 1499.00 debited from A/c XX4821 towards STEAM GAMES."
        )
        assertNotNull(steam)
        assertEquals(TransactionCategory.ENTERTAINMENT, steam!!.category)
    }

    @Test
    fun `parses Subscription and EMI transactions with recurring hints`() {
        val netflix = TransactionSmsParser.parse(
            title = "SBIBNK",
            body = "Dear SBI User, your A/c XX3345 debited by Rs 649.00 on 10Dec26 towards NETFLIX.COM AUTOPAY."
        )
        assertNotNull(netflix)
        assertEquals(TransactionCategory.SUBSCRIPTION, netflix!!.category)
        assertEquals("Netflix", netflix.merchantOrPayee)
        assertTrue(netflix.hasRecurringKeyword)
        assertEquals(CommitmentKind.SUBSCRIPTION, netflix.suggestedCommitmentKind)

        val emi = TransactionSmsParser.parse(
            title = "HDFCBK",
            body = "INR 14,250.00 debited from A/c XX4821 on 10-12-2026. Info: ACH/EMI/HDFC HOME LOAN"
        )
        assertNotNull(emi)
        assertEquals(TransactionCategory.EMI, emi!!.category)
        assertTrue(emi.hasRecurringKeyword)
        assertEquals(CommitmentKind.EMI, emi.suggestedCommitmentKind)
    }

    @Test
    fun `parses Investment SIP transactions accurately`() {
        val sip = TransactionSmsParser.parse(
            title = "HDFCBK",
            body = "INR 10,000.00 debited from A/c XX4821 towards GROWW MUTUAL FUND."
        )
        assertNotNull(sip)
        assertEquals(TransactionCategory.INVESTMENT, sip!!.category)
    }

    @Test
    fun `parses sub-500 UPI notifications from GPay PhonePe Paytm without last4`() {
        val gpayFood = TransactionSmsParser.parse(
            title = "Google Pay",
            body = "Paid ₹120 to Chai Point"
        )
        assertNotNull(gpayFood)
        assertEquals(TransactionType.DEBIT, gpayFood!!.type)
        assertEquals(120.0, gpayFood.amount, 0.01)
        assertEquals(TransactionCategory.FOOD, gpayFood.category)

        val phonePe = TransactionSmsParser.parse(
            title = "PhonePe",
            body = "Payment of ₹180 to Zomato successful"
        )
        assertNotNull(phonePe)
        assertEquals(TransactionType.DEBIT, phonePe!!.type)
        assertEquals(180.0, phonePe.amount, 0.01)
        assertEquals(TransactionCategory.FOOD, phonePe.category)

        val unknownPersonUpi = TransactionSmsParser.parse(
            title = "Google Pay",
            body = "Paid ₹350 to Rajesh Kumar via UPI"
        )
        assertNotNull(unknownPersonUpi)
        assertEquals(TransactionType.DEBIT, unknownPersonUpi!!.type)
        assertEquals(350.0, unknownPersonUpi.amount, 0.01)
        // Untyped debit falls into OTHER so Dashboard prompts user to categorize it
        assertEquals(TransactionCategory.OTHER, unknownPersonUpi.category)
    }

    @Test
    fun `parses standalone Balance Enquiry SMS without creating a fake transaction`() {
        val title = "VM-HDFCBK"
        val body = "Available Balance in your HDFC Bank A/c XX4821 is INR 1,48,500.00 as on 10-12-26."

        // Must NOT parse as a transaction
        assertNull(TransactionSmsParser.parse(title, body))

        // Must parse as a BalanceSnapshot to auto-update bank balance
        val snapshot = TransactionSmsParser.parseBalanceSnapshot(title, body)
        assertNotNull(snapshot)
        assertEquals(148500.0, snapshot!!.balance, 0.01)
        assertEquals("4821", snapshot.last4Digits)
        assertEquals("HDFC Bank", snapshot.detectedBankName)
    }

    @Test
    fun `ignores OTPs failed alerts and promotional offers`() {
        assertNull(
            TransactionSmsParser.parse(
                title = "HDFCBK",
                body = "Your OTP for Rs. 5,000.00 transaction is 482910. Do not share with anyone."
            )
        )
        assertNull(
            TransactionSmsParser.parse(
                title = "ICICIB",
                body = "Transaction of INR 1,200.00 on Card XX9012 failed due to insufficient funds."
            )
        )
        assertNull(
            TransactionSmsParser.parse(
                title = "AXISBN",
                body = "You are pre-approved for a personal loan offer of Rs. 5,00,000! Apply now."
            )
        )
    }
}
