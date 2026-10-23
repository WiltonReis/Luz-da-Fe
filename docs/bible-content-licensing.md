# Licenciamento do conteúdo bíblico

> Nenhuma tradução bíblica entra no repositório, no banco ou em exemplos sem que a licença tenha sido verificada e registrada aqui. **Este levantamento não substitui análise jurídica.**

## Por que importa

As traduções mais populares no Brasil (ARA, ARC, NAA, NTLH, NVI, NVT, ACF etc.) são protegidas por direito autoral de suas editoras/sociedades bíblicas. Uso comercial em app, armazenamento em servidor e distribuição offline normalmente exigem **licença negociada** (e possivelmente paga). A Lei 9.610/98 protege obras por 70 anos após a morte do autor; traduções são obras protegidas por si.

## Critérios de avaliação

Para cada candidata: (1) licença e versão; (2) uso comercial permitido; (3) exigência de atribuição e forma; (4) armazenamento no backend; (5) distribuição offline no app; (6) cláusulas share-alike/derivadas; (7) restrições de modificação; (8) fonte confiável do texto digital; (9) qualidade/legibilidade do português.

## Candidatas (verificado em 2026-10-21 nas páginas de copyright do eBible.org)

| Tradução | Licença | Comercial | Observações |
|---|---|---|---|
| **Bíblia Livre (BLIVRE)** — © 2018 Diego Santos, Mario Sérgio, Marco Teles. Base: Almeida 1819 (Textus Receptus), atualizada | **CC BY 4.0 Brasil** | Sim, com atribuição | Bíblia completa. Exige crédito; alterações no texto devem ser indicadas. Sem share-alike. **Recomendada para o MVP** |
| Biblica® Open Nova Bíblia Viva (2007, 2010) | CC BY-SA 4.0 | Sim | Share-alike: texto modificado/derivado deve sair sob CC BY-SA. Distribuir sem modificar é ok. "Biblica" e "Nova Bíblia Viva" podem ser marcas — verificar uso do nome |
| Bíblia Livre Para Todos (2022) | CC BY-SA 4.0 | Sim | **Somente Novo Testamento** — insuficiente sozinha |
| Almeida antigas / Tradução Brasileira (1917) | provável domínio público | provável | O texto pode ser livre, mas a **edição digital** usada pode ter direitos próprios; ortografia arcaica. Exige confirmar a fonte |
| ARA, ARC, NAA, NTLH (SBB), NVI/NVT (Biblica/Mundo Cristão), ACF (SBTB) | proprietária | só com licença | **Não usar** sem contrato |

Fontes: <https://ebible.org/porbr2018/copyright.htm>, <https://ebible.org/poronbv/copyright.htm>, <https://ebible.org/porblt/copyright.htm>.

## Proposta (ADR-007, status Proposto)

1. MVP com **BLIVRE**.
2. Texto importado de fonte oficial (eBible.org ou site do projeto), registrando em `bible_translations`: `license`, `attribution_text`, `source_url`, `source_version`, data de importação e checksum do arquivo.
3. Sem modificação do texto. Se houver correção tipográfica, registrar e indicar "texto adaptado" conforme a licença.
4. Atribuição exibida: (a) tela "Sobre / Créditos" com texto completo; (b) sigla "BLIVRE" junto a cada trecho exibido e compartilhado.
5. Modelo de dados suporta múltiplas traduções → trocar ou adicionar tradução licenciada no futuro não exige mudança de schema.

## Orações tradicionais (D-022)

19 orações no protótipo: Sinal da Cruz, Pai Nosso, Ave-Maria, Glória ao Pai, Credo, Vinde Espírito Santo, Santo Anjo, Angelus, Rainha do Céu, Salve-Rainha, À vossa proteção, Lembrai-vos, Magnificat, Alma de Cristo, Ato de contrição, Oração de São Francisco, Oração a São Miguel, Bênção de Arão e "Pelos que já partiram" (Descanso eterno).

- **Textos da tradição** (domínio público na origem): usadas as **versões populares no Brasil**, conferidas em 2026-10-22 com o Compêndio do Catecismo da Igreja Católica, apêndice "Orações comuns" (vatican.va, em português de Portugal), e fontes brasileiras. As traduções litúrgicas oficiais (Libreria Editrice Vaticana, CNBB) podem ser protegidas e não foram copiadas; antes do lançamento, confirmar fonte e redação de cada texto.
- **Trechos bíblicos** (Magnificat, Lc 1,46-55; Bênção de Arão, Nm 6,24-26): texto da **Bíblia Livre (BLIVRE)**, CC BY 4.0, sem alteração — omitidas só as notas de rodapé da edição e a introdução narrativa de Lc 1,46; atribuição "Bíblia Livre (BLIVRE)" exibida na origem da oração.
- Autorias atribuídas são exibidas como tal: Oração de São Francisco (anônima, início do séc. XX), Lembrai-vos (atribuída a São Bernardo).
- Não incluída de propósito: **Oração da Serenidade** (autoria do séc. XX, situação de direitos incerta) e o **Te Deum**/hinos litúrgicos longos (tradução litúrgica protegida).

Cânon: a BLIVRE (protestante) não inclui os livros deuterocanônicos. Ver D-021 se o público for católico.

## Itens que não são problema de direito autoral

- Referências bíblicas (livro/capítulo/versículo) e a estrutura de capítulos/versículos.
- Conteúdo autoral do projeto (reflexões, orações) — mas ver D-006 sobre autoria e IA.

## Checklist antes de publicar

- [ ] D-002 decidido e ADR-007 aceito
- [ ] Texto da licença arquivado (cópia da página de copyright com data) em local do projeto — TODO: definir onde (fora do código, ex.: `docs/legal/`)
- [ ] Atribuição implementada e visível
- [ ] Revisão jurídica concluída (ou risco aceito explicitamente pelo dono)
- [ ] Narração futura (ADR-010): confirmar que a licença permite obra derivada em áudio (CC BY permite, com atribuição)
