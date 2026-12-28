package com.rrpsystems.rrphone.core.sip

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswerTicketTest {
    private val tickets = AnswerTicket()

    @Test
    fun answersTheRingingCallOnlyOnce() {
        val ticket = tickets.issue()
        assertTrue(tickets.redeem(ticket))
        assertFalse(tickets.redeem(ticket))
    }

    @Test
    fun oldTicketNeverAnswersTheNextCall() {
        val old = tickets.issue()
        assertTrue(tickets.redeem(old))
        val next = tickets.issue()
        assertNotEquals(old, next)
        assertFalse(tickets.redeem(old))
        // A tentativa velha não estraga o botão da chamada atual.
        assertTrue(tickets.redeem(next))
    }

    @Test
    fun ticketDiesWhenTheCallStopsRinging() {
        val ticket = tickets.issue()
        tickets.revoke()
        assertNull(tickets.peek())
        assertFalse(tickets.redeem(ticket))
    }

    @Test
    fun missingTicketIsRefused() {
        assertFalse(tickets.redeem(null))
        tickets.issue()
        assertFalse(tickets.redeem(null))
        assertFalse(tickets.redeem(""))
    }

    /** Processo reiniciado: a senha guardada pelo Android é de outra execução. */
    @Test
    fun ticketFromAnotherProcessIsRefused() {
        val stored = AnswerTicket().issue()
        tickets.issue()
        assertFalse(tickets.redeem(stored))
    }
}
