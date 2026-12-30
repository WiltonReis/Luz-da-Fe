package br.com.fatcatstudio.luzdafe.identity.application;

import br.com.fatcatstudio.luzdafe.identity.domain.UserStatus;
import java.util.UUID;

public record Account(UUID id, String displayName, String email, UserStatus status) {}
