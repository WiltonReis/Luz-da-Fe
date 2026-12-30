# Banco de dados

PostgreSQL + Flyway (ADR-005). Versão alvo: 18, sujeita ao provedor escolhido em D-008.

## Regras

- Schema muda **somente** por migration Flyway versionada. Nada de alteração manual em produção — nem "só um índice".
- Migration aplicada é imutável. Erro em migration → nova migration corretiva.
- Nome: `V{AAAAMMDDHHmm}__{descricao_em_ingles}.sql` (ex.: `V202611031200__create_users.sql`). Timestamp evita colisão entre branches/agentes paralelos. `outOfOrder=false` em produção.
- `spring.jpa.hibernate.ddl-auto=validate` em todos os perfis.
- Migrations SQL puras (sem Java migration), revisáveis no PR.
- Dados de **conteúdo** (versículos, Palavras do Dia, orações) não entram por migration de schema: entram por importação/admin API. Exceção: dados de referência estáveis (ex.: lista de livros da Bíblia) podem ser seed em migration.
- Toda migration destrutiva (drop/rename) segue expand → migrate → contract em releases separados, porque apps antigos e instância antiga podem estar rodando.

## Convenções

| Tema | Regra |
|---|---|
| Nomes | `snake_case`, tabelas no plural, inglês |
| PK | `id uuid` — UUIDv7 (ordenável; `uuidv7()` nativo no PG 18 ou gerado na aplicação) |
| Tempo | `timestamptz` para instantes (`created_at`, `updated_at`); `date` para datas de calendário (Palavra do Dia) |
| Texto | `text` + `CHECK` de tamanho quando houver limite de negócio |
| Enums | `text` + `CHECK (... IN (...))` — mais fácil de evoluir que `CREATE TYPE` |
| FKs | Sempre declaradas e indexadas |
| Exclusão | Hard delete por padrão. Soft delete só com motivo (e então a LGPD exige purga posterior) |

## Camadas de persistência

- JPA entities em `infrastructure`; não são DTO nem domínio (ver `.claude/rules/backend.md`).
- Leituras de conteúdo: projeções `record` (JPQL) ou `JdbcClient` para consultas específicas.
- Sem queries em controllers/serviços.

## Modelo inicial (proposta — será refinada por TDD)

```
-- implementado (V202612291200__create_identity.sql)
users                (id, display_name?, status, created_at, updated_at)
external_identities  (id, user_id→users, provider, subject, email, email_verified, created_at)
                     UNIQUE(provider, subject)
user_roles           (user_id→users, role)
refresh_tokens       (id, user_id→users, family_id, token_hash, expires_at, revoked_at?, replaced_by?, created_at)
login_nonces         (nonce_hash PK, expires_at, used_at?)
-- proposta

bible_translations   (id, code, name, language, license, attribution_text, source_url, source_version, imported_at)
bible_books          (code PK ex. 'PSA', canonical_order, name_pt)
bible_verses         (translation_id, book_code, chapter, verse, text)  PK composta

prayers              (id, title, body, category, source/author, published_at, created_at, updated_at)
daily_words          (id, publish_date UNIQUE, title, reflection,
                      book_code, chapter, verse_start, verse_end, translation_id,
                      prayer_id→prayers, status, created_at, updated_at)

favorites            (id, user_id→users, content_type, prayer_id?, daily_word_id?, created_at)
                     CHECK(exatamente um alvo preenchido conforme content_type), UNIQUE por usuário+alvo

playlists            (id, user_id→users, name ≤ 40, created_at, updated_at)
playlist_items       (playlist_id→playlists, prayer_id→prayers, position, added_at)  PK(playlist_id, prayer_id)

subscriptions        (id, user_id→users, store, product_id, base_plan_id, purchase_token_hash,
                      linked_purchase_token_hash, state, expiry_time, auto_renewing,
                      acknowledged, last_verified_at, created_at, updated_at)
subscription_events  (id, store, notification_type, purchase_token_hash, payload jsonb, received_at, processed_at)
```

Notas:
- `daily_words` guarda a **referência** do trecho, não cópia do texto: o texto vem de `bible_verses` da tradução, preservando atribuição e permitindo trocar tradução.
- Tokens (refresh, purchase) armazenados como hash quando não precisamos do valor original. **Exceção a validar:** a Play Developer API exige o `purchaseToken` original para consultas/acknowledge — então ele precisa ser guardado (criptografado em repouso ou em coluna protegida). Decidir ao implementar `subscription`.
- `favorites` com FKs tipadas + `CHECK` preserva integridade referencial (alternativa polimórfica `content_id` sem FK foi rejeitada).
- Futuro (ADR-010): `daily_word_audio (id, daily_word_id, status, storage_key, voice, duration_ms, generated_at, published_at)`. **Não criar agora.**

## Backups

- Backup diário automatizado + retenção (ex.: 7 diários, 4 semanais) + **teste de restauração** antes do lançamento. Detalhes por provedor em `deployment.md`.
- Backups contêm dados pessoais: criptografados e incluídos na política de retenção (`privacy.md`).
