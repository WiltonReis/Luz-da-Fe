package br.com.fatcatstudio.luzdafe.shared.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

/** Expected error of the API contract: stable {@code code} for the app, pt-BR texts as fallback. */
public class ApiException extends ErrorResponseException {

    public ApiException(HttpStatus status, String code, String title) {
        super(status, problem(status, code, title), null);
    }

    private static ProblemDetail problem(HttpStatus status, String code, String title) {
        var problem = ProblemDetail.forStatus(status);
        problem.setTitle(title);
        problem.setProperty("code", code);
        return problem;
    }
}
