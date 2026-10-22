# ADR-007 — Conteúdo bíblico com licença aberta

- **Status:** Proposto (depende de D-002 e de revisão jurídica)
- **Data:** 2026-10-21
- **Relacionados:** `docs/bible-content-licensing.md`

## Contexto

O app exibe, armazena no backend, mantém em cache offline e permite compartilhar trechos bíblicos, num produto com fins lucrativos. As traduções mais populares em português são proprietárias. Levantamento de 2026-10-21 identificou a **Bíblia Livre (BLIVRE)**, completa, sob **CC BY 4.0 Brasil** (uso comercial permitido com atribuição; alterações devem ser indicadas).

## Decisão (proposta)

1. Usar **BLIVRE** no MVP, sem modificar o texto.
2. Importar de fonte oficial, registrando licença, texto de atribuição, URL de origem, versão e checksum em `bible_translations`.
3. Exibir atribuição na tela de créditos e a sigla junto a cada trecho exibido/compartilhado.
4. Modelo de dados multi-tradução: `daily_words` referencia passagem (livro/capítulo/versículos) + tradução, não cópia do texto.
5. Nenhuma tradução proprietária entra no projeto — nem como exemplo/fixture — sem licença documentada. Fixtures de teste usam trechos da tradução licenciada ou texto fictício.

## Alternativas consideradas

| Alternativa | Por que não (por ora) |
|---|---|
| Licenciar tradução popular (NVI, NAA, ARA…) | Custo e negociação; pode ser fase posterior se o produto validar |
| Biblica Open NBV (CC BY-SA 4.0) | Viável; share-alike exige cuidado com derivados (ex.: narração editada). Boa segunda opção |
| Almeida/Tradução Brasileira em domínio público | Ortografia arcaica; edição digital com procedência incerta |
| API de Bíblia de terceiros | Dependência de rede/fornecedor e termos próprios; offline mais difícil |

## Consequências

- Positivas: base legal clara para uso comercial, offline e compartilhamento; custo zero.
- Negativas: tradução menos conhecida do público que ARA/NVI — pode afetar percepção; mitigável licenciando outra no futuro graças ao modelo multi-tradução.

## Gatilhos para revisitar

- Parecer jurídico contrário; feedback de usuários sobre a tradução; receita que viabilize licenciar outra.
