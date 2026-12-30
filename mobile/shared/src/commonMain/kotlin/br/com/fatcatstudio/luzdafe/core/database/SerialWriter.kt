package br.com.fatcatstudio.luzdafe.core.database

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

/**
 * Executa escritas no banco uma de cada vez, na ordem em que foram pedidas. Permite que os
 * repositórios tenham métodos síncronos para a UI (tocar no coração, arrastar) sem que duas
 * escritas rápidas cheguem ao banco fora de ordem.
 */
class SerialWriter(scope: CoroutineScope) {
    private val queue = Channel<suspend () -> Unit>(Channel.UNLIMITED)

    init {
        scope.launch {
            for (write in queue) {
                try {
                    write()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Falha de E/S perde só esta escrita; as próximas continuam. TODO: crash reporting (D-010).
                }
            }
        }
    }

    fun enqueue(write: suspend () -> Unit) {
        queue.trySend(write)
    }
}
