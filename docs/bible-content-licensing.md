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

Pai Nosso, Ave-Maria, Glória, Credo (Símbolo dos Apóstolos), Salve-Rainha, Santo Anjo, Oração de São Francisco e Oração a São Miguel. Os textos-base são antigos (domínio público), mas **traduções litúrgicas oficiais** em português podem ser protegidas e diferem levemente das versões populares. O protótipo usa versões populares de uso comum. Antes do lançamento: confirmar a fonte de cada texto e revisar a redação. Nota: a Oração de São Francisco é de autoria anônima do início do século XX (atribuída ao santo) — exibida como "Atribuída a São Francisco de Assis".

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
