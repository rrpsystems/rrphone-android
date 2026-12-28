package com.rrpsystems.rrphone.core.sip

import java.util.UUID

/**
 * Senha do botão "Atender" da notificação: uma por chamada, usada uma vez só.
 *
 * O Android guarda o Intent que abriu a tela e o entrega de novo sempre que a
 * recria (celular girado, processo encerrado no repouso). Sem a senha, o
 * "atender" de uma chamada antiga atendia sozinho a próxima, com o microfone
 * aberto e sem ninguém tocar no aparelho (visto em 28/12/2026).
 */
class AnswerTicket {
    private var current: String? = null

    /** Chamada nova tocando; a senha anterior deixa de valer. */
    fun issue(): String = UUID.randomUUID().toString().also { current = it }

    /** A senha da chamada que toca agora, para pôr na notificação. */
    fun peek(): String? = current

    /** Verdadeiro só na primeira vez, e só para a chamada que toca agora. */
    fun redeem(ticket: String?): Boolean {
        if (ticket == null || ticket != current) return false
        current = null
        return true
    }

    /** Parou de tocar: atendida, recusada ou quem ligava desistiu. */
    fun revoke() {
        current = null
    }
}
