package br.com.fatcatstudio.luzdafe.identity;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.fatcatstudio.luzdafe.support.IntegrationTest;
import java.util.List;
import org.junit.jupiter.api.Test;

class AccountTest extends IntegrationTest {

    @Test
    void deletingTheAccountLeavesNoTraceInAnyTable() {
        var subject = newSubject();
        var session = signIn(subject);
        var other = signIn(newSubject());
        var id = session.body().path("user").path("id").asString();

        assertThat(delete("/api/v1/users/me", session.text("accessToken")).status()).isEqualTo(204);

        assertThat(rowsOf(id)).isZero();
        assertThat(get("/api/v1/users/me", session.text("accessToken")).status()).isEqualTo(401);
        assertThat(refresh(session.text("refreshToken")).status()).isEqualTo(401);
        assertThat(get("/api/v1/users/me", other.text("accessToken")).status()).isEqualTo(200);
    }

    @Test
    void signingInAfterDeletionStartsANewAccount() {
        var subject = newSubject();
        var first = signIn(subject);
        delete("/api/v1/users/me", first.text("accessToken"));

        assertThat(signIn(subject).body().path("user").path("id")).isNotEqualTo(first.body().path("user").path("id"));
    }

    @Test
    void blockedAccountLosesAccessBeforeTheTokenExpires() {
        var session = signIn(newSubject());
        var id = session.body().path("user").path("id").asString();
        jdbc.sql("update users set status = 'BLOCKED' where id = :id::uuid").param("id", id).update();

        assertThat(get("/api/v1/users/me", session.text("accessToken")).status()).isEqualTo(401);
        assertThat(refresh(session.text("refreshToken")).status()).isEqualTo(401);
    }

    @Test
    void blockedAccountCannotEscapeTheBlockByDeletingItself() {
        var subject = newSubject();
        var session = signIn(subject);
        var id = session.body().path("user").path("id").asString();
        jdbc.sql("update users set status = 'BLOCKED' where id = :id::uuid").param("id", id).update();

        assertThat(delete("/api/v1/users/me", session.text("accessToken")).status()).isEqualTo(401);
        assertThat(signIn(subject).text("code")).isEqualTo("ACCOUNT_BLOCKED");
    }

    /** Finds the columns by itself, so a future table that points to users is covered too. */
    private long rowsOf(String userId) {
        List<String> tables = jdbc.sql("""
                select table_name from information_schema.columns
                where table_schema = 'public' and column_name = 'user_id'""").query(String.class).list();
        assertThat(tables).contains("external_identities", "user_roles", "refresh_tokens");
        var total = jdbc.sql("select count(*) from users where id = :id::uuid").param("id", userId).query(Long.class).single();
        for (var table : tables) {
            total += jdbc.sql("select count(*) from " + table + " where user_id = :id::uuid").param("id", userId)
                    .query(Long.class).single();
        }
        return total;
    }
}
