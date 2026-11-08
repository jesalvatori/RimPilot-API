# RimPilot

**AI-Powered Custom Wheel Sales Copilot** · Java 21 · Spring Boot · PostgreSQL · n8n · OpenAI API

> **Contexto real, dados fictícios.** Projeto criado para investigar uma necessidade de uma empresa de rodas personalizadas sediada nos Estados Unidos. A identidade comercial, clientes e planilhas confidenciais não são divulgados. Todos os exemplos de demonstração são fictícios ou anonimizados. O sistema é um **protótipo local em desenvolvimento**, não uma implantação comercial.

## O problema

Solicitações chegam por mensagens e formulários, muitas vezes sem diâmetro, construção, acabamento ou quantidade. O vendedor precisa organizar as informações, conferir fornecedores e preparar uma cotação sem inventar preços ou condições técnicas. O RimPilot procura encurtar esse fluxo e manter a aprovação comercial nas mãos do vendedor.

**Hipótese de valor:** menos trabalho manual de triagem e preparação de propostas. **Nenhuma economia de tempo foi medida ou alegada até agora.**

## Como funciona

```mermaid
flowchart TD
 A[Mensagem fictícia] --> B[n8n: extração por modelo de IA ou entrada de teste]
 B --> C[API Java: validação]
 C --> D[Registro no PostgreSQL]
 D --> E{Informações suficientes?}
 E -- Não --> F[Revisão de perguntas ao cliente]
 E -- Sim --> G[Busca exata de configurações no catálogo]
 G --> H[Revisão de preço e viabilidade pelo vendedor]
 H --> I[Impressão de proposta de demonstração]
 I --> J[Atualização manual do status]
```

A IA transforma texto livre em campos estruturados. O Java valida e persiste. O n8n orquestra os caminhos. **A IA não escolhe preços nem aprova compatibilidade de rodas.**

## Demonstração do portfólio

A branch `feature/quotes-workspace` oferece duas interfaces, com dados separados:

| Interface | Endereço local | Persistência |
| --- | --- | --- |
| Novo workspace responsivo | `http://localhost:8080/` | Dados fictícios em `localStorage`, sem chamadas à API |
| Workspace integrado existente | `http://localhost:8080/demo.html` | Endpoints Java e PostgreSQL, conforme os módulos disponíveis |

O novo workspace contém **Overview, Inquiries, Quotes, Customers e Catalog**, tema claro/escuro, cadastro de solicitações incompletas, histórico por cliente, moedas USD/EUR/BRL e cálculo por conjunto de quatro mais unidades restantes. Orçamentos mantêm snapshots de preços e dados do cliente. A impressão inclui somente informações comerciais; custos e margem ficam na visualização interna.

É possível abrir `src/main/resources/static/index.html` diretamente no navegador ou servir apenas os arquivos estáticos, sem iniciar Java/PostgreSQL:

```bash
python3 -m http.server 8081 --directory src/main/resources/static
```

Acesse `http://localhost:8081/`. Tailwind e Lucide são carregados por CDN e precisam de acesso à internet. A persistência depende de armazenamento disponível no navegador; nesse caso, prefira execução por HTTP para uma origem consistente. Não há sincronização dos dados demonstrativos com a API. A análise de mensagem e o envio são explicitamente simulados; a aprovação é registrada manualmente pelo vendedor.

Verificação da lógica da interface, sem dependências adicionais (Node.js 18+):

```bash
node scripts/test-workspace.cjs
```

Os 11 checks cobrem precificação por unidade/conjunto, validade, cadastro incompleto, reutilização de cliente por e-mail, vínculo do orçamento, snapshots, decisão manual, desconto, escape de HTML, arquivamento e persistência. Usam um adaptador mínimo de DOM e não validam layout, foco ou impressão em navegador real. A tentativa de validação visual neste ambiente foi bloqueada na inicialização do Chromium; verificar desktop, celular, teclado e PDF no navegador local antes de integrar à versão principal.

No workspace integrado existente:

**http://localhost:8080/demo.html**

Ela permite:

- Registrar uma mensagem e os campos estruturados extraídos por IA, ou usar exemplos manuais.
- Visualizar pedidos e informações faltantes.
- Consultar configurações exatas cadastradas por diâmetro, construção e acabamento.
- Revisar observações, informar preço fictício manualmente e registrar status.
- Abrir **Print → Save as PDF** para exportar uma proposta ilustrativa, sem custos internos.

O botão de impressão usa o navegador. **Ainda não há gerador de PDFs comerciais no servidor**, nem interface React. A interface atual usa HTML, CSS e JavaScript para acelerar a demonstração.

### Orquestração n8n

| Arquivo | Função |
| --- | --- |
| `automation/rimpilot-demo-mock.json` | Demonstração sem chamar LLM nem gastar créditos de IA |
| `automation/rimpilot-demo-openai.json` | Extração real com OpenAI, registro do lead, Switch e busca de catálogo |
| `automation/rimpilot-intake-starter.json` | Fluxo inicial utilizado para validar a primeira integração |

**Os workflows devem ser importados no n8n local.** O arquivo OpenAI não contém credenciais; selecione a credencial salva no n8n. A busca de catálogo retorna apenas configurações cadastradas, podendo devolver uma lista vazia. A aplicação não envia mensagens aos clientes.

Instruções completas: [docs/DEMO_RUNBOOK.md](docs/DEMO_RUNBOOK.md).

## Backend e banco

| Área | Implementação na branch de demonstração |
| --- | --- |
| Produtos e fornecedores | Endpoints REST iniciais e persistência |
| Preço por unidade/conjunto | Serviço Java inicial com testes unitários |
| Interpretação de solicitações | `POST /api/intake/analyze` |
| Leads e revisão | `GET /api/leads`, `POST /api/leads`, `PATCH /api/leads/{id}` |
| Busca exata de configurações | `GET /api/wheel-configurations/search` |
| SQL/Flyway | Migrações V1–V6 |
| Interface demonstrativa | `/demo.html` |

Os preços associados a um produto e fornecedor **ainda não demonstram disponibilidade nem preço válido de uma configuração específica**. A seleção de uma cotação final deve aguardar confirmação do fornecedor e regras adicionais de margem, frete e outros custos.

## Execução local

**Pré-requisitos:** Java 21, Maven Wrapper (incluído), PostgreSQL e Docker Desktop com n8n (para os fluxos).

```bash
# Em uma branch que contém o demo
export DB_USERNAME="$(whoami)"
export DB_PASSWORD=""
./mvnw test
./mvnw spring-boot:run
```

Esses valores de ambiente são apenas um exemplo de uma instalação local já configurada. Ajuste as credenciais de acordo com o seu PostgreSQL. A base atual é `quoteflow` por compatibilidade com o histórico de migrações; renomear o banco não é requisito para usar RimPilot.

**Abrir:** http://localhost:8080/demo.html

**n8n local:** http://localhost:5678

**Atenção:** a branch ainda precisa de testes locais/CI antes de ser mesclada. Os **14 testes previamente aprovados** correspondem à versão anterior que continha o catálogo V5, não validam automaticamente as mudanças V6 e da interface.

## Cenários de apresentação

1. **Pedido incompleto:** cadastrar mensagem ambígua → detectar faltas → sugerir resposta para revisão.
2. **Pedido completo:** extrair campos com OpenAI → registrar → seguir para consulta de configurações; não apresentar correspondência inexistente como sucesso.
3. **Revisão comercial:** informar um valor de demonstração explicitamente fictício → salvar a revisão → imprimir a proposta.
4. **Resultado da negociação:** vendedor marca manualmente como enviado, aceito ou recusado.
5. **Comparação de abordagem:** demonstrar o mesmo fluxo com dados mockados (sem custos de API) e, quando necessário, com um único teste real de modelo.

## Métricas para avaliar, não para inventar

Precisão da extração por campo, campos inventados, percentual de respostas JSON válidas, quantidade de revisões, tempo de trabalho ativo por solicitação e custo das chamadas de IA. Qualquer comparação manual versus automação dependerá de testes cronometrados com casos equivalentes.

## Restrições conhecidas

- **Local e não autenticado:** não disponibilizar a aplicação publicamente sem autenticação, autorização, proteção de endpoints, retenção e auditoria adequadas.
- **Sem integrações de produção** com Instagram, Shopify, WhatsApp ou caixa de e-mail.
- **Sem cálculo confiável de preço final por configuração**, verificação de encaixe, estoque, pagamento, fabricação ou frete.
- **Sem histórico completo de alterações e versões de proposta.** Registra-se o estado mais recente do atendimento.
- **Sem disparo automático de mensagens ou confirmação real de aceitação.**
- O fluxo n8n depende da API Java local; a chamada OpenAI tem cobrança própria.

## Tecnologias

Java 21, Spring Boot, Spring Data JPA, PostgreSQL, Flyway, Maven, JUnit/Mockito, n8n, HTTP APIs, OpenAI API, HTML/CSS/JavaScript.

## Licença

Ainda não definida. Sem uma licença expressa, o código não é automaticamente liberado para reutilização por terceiros.

