package br.com.fatcatstudio.luzdafe.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Base64;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class OpaqueTokenTest {

    @Test
    void generatesDistinctValuesWith256RandomBits() {
        var values = Stream.generate(OpaqueToken::generate).limit(100).map(OpaqueToken::value).toList();

        assertThat(values).doesNotHaveDuplicates()
                .allSatisfy(value -> assertThat(Base64.getUrlDecoder().decode(value)).hasSize(32));
    }

    @Test
    void hashIsSha256InHex() {
        // Known vector: SHA-256("abc").
        assertThat(new OpaqueToken("abc").hash())
                .isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
    }

    @Test
    void neverPrintsTheValue() {
        assertThat(new OpaqueToken("super-secret").toString()).doesNotContain("super-secret");
    }
}
