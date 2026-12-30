package br.com.fatcatstudio.luzdafe.core.session

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.sign_in_problem_blocked
import br.com.fatcatstudio.luzdafe.resources.sign_in_problem_failed
import br.com.fatcatstudio.luzdafe.resources.sign_in_problem_not_configured
import br.com.fatcatstudio.luzdafe.resources.sign_in_problem_offline
import org.jetbrains.compose.resources.stringResource

/** Mensagem de login que não deu certo, igual no Perfil e nos Planos. */
@Composable
fun SignInProblemText(problem: SignInOutcome) {
    Text(
        stringResource(
            when (problem) {
                SignInOutcome.OFFLINE -> Res.string.sign_in_problem_offline
                SignInOutcome.BLOCKED -> Res.string.sign_in_problem_blocked
                SignInOutcome.NOT_CONFIGURED -> Res.string.sign_in_problem_not_configured
                else -> Res.string.sign_in_problem_failed
            },
        ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
    )
}
