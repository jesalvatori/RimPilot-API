# QuoteFlow AI

**Plataforma de orçamentos inteligentes para produtos configuráveis**

> **Status:** MVP em desenvolvimento · **Modalidade:** projeto de portfólio · **Idioma:** português  
> **Demonstração pública:** ainda indisponível · **Dados utilizados:** simulados

## Visão geral

O **QuoteFlow AI** é uma aplicação web em desenvolvimento para centralizar catálogos de produtos personalizáveis, custos de fornecedores e elaboração de orçamentos. A proposta é transformar pedidos recebidos em linguagem natural em informações estruturadas, calcular valores por regras comerciais verificáveis e organizar o acompanhamento das propostas.

O produto é concebido para ser **adaptável a diferentes empresas**, incluindo operações que trabalham com produtos sob encomenda, fabricação terceirizada ou envio direto. Nenhuma empresa específica, marca de terceiros, planilha privada ou custo comercial real faz parte da versão pública.

**Problema abordado:** processos de cotação baseados em mensagens e planilhas tendem a exigir consultas manuais, recálculos e conferências. O QuoteFlow AI explora como centralizar essas etapas e diminuir retrabalho. **Ainda não há redução de tempo comprovada ou uso em produção.**

### Objetivos do projeto

- Modelar catálogo, variações de produtos, fornecedores e preços por quantidade.
- Separar **custo de aquisição/fabricação**, **custos da operação** e **preço cobrado ao cliente**.
- Calcular orçamentos de forma auditável, preservando os valores aplicados em cada proposta.
- Empregar IA para **interpretar solicitações** e localizar informações ausentes — não para inventar preços.
- Automatizar tarefas administrativas mediante revisão e autorização humanas.
- Documentar decisões técnicas, testes, limitações e evolução do produto.

## Demonstração e estágio atual

| Componente | Situação | Evidência disponível |
| --- | --- | --- |
| Projeto Java 21 + Spring Boot + Maven | ✅ Implementado localmente | Aplicação inicializa na porta `8080` |
| `GET /api/health` | ✅ Testado localmente | Retorna mensagem de status |
| `POST /api/quotes` | ✅ Testado localmente | Recebe JSON e devolve a mensagem com `status: received` |
| Persistência PostgreSQL | ⏳ Planejada | Ainda sem tabelas ou dados persistidos |
| Cadastro e busca de produtos | ⏳ Planejado | Ainda não implementado |
| Cálculo de custos e orçamento | ⏳ Planejado | Ainda não implementado |
| Integração com modelo de IA | ⏳ Planejada | Ainda não implementada |
| Interface React, automações e dashboard | ⏳ Planejados | Ainda não implementados |

> **Importante:** o endpoint `POST /api/quotes` é, neste momento, um **teste de recebimento de dados**. Ele não gera um orçamento, não consulta catálogo, não chama IA e não salva informações. As funcionalidades abaixo descrevem o projeto planejado, não recursos já concluídos.

## Fluxo de uso planejado

```mermaid
flowchart TD
    A[Cliente ou equipe comercial envia pedido] --> B[Interface web]
    B --> C[API Spring Boot]
    C --> D[Interpretação do pedido por IA]
    D --> E{Dados suficientes e válidos?}
    E -- Não --> F[Solicitar informações ou revisão]
    F --> B
    E -- Sim --> G[Consultar catálogo e preços cadastrados]
    G --> H[Motor de precificação Java]
    H --> I[Orçamento preliminar]
    I --> J[Revisão e aprovação humana]
    J --> K[Registrar e preparar proposta]
```

A IA será responsável por **extrair e normalizar informações**. O backend validará regras de negócio, configurações, custos, totais e margens. Propostas não serão enviadas automaticamente sem revisão na primeira versão.

## Escopo funcional

### MVP — primeira versão demonstrável

1. **Catálogo configurável:** produtos, variantes, atributos e opcionais.
2. **Custos de fornecedores:** tabelas por configuração, quantidade, unidade de cobrança e moeda; preços específicos para conjuntos quando aplicável.
3. **Cadastro de orçamentos:** itens, quantidades, destinos, custos e situação da proposta.
4. **Motor de precificação:** composição de custos, despesas adicionais, preço de venda e margem estimada.
5. **Assistente de IA:** interpretação de pedidos em texto livre para JSON validado, com campos ausentes claramente sinalizados.
6. **Interface web simples:** formulário para pedido, revisão dos campos e visualização do orçamento.
7. **Demonstração com dados fictícios:** fluxo ponta a ponta reproduzível para portfólio.

### Evoluções posteriores

- Dashboard de volume de orçamentos, status, margens estimadas e tempo de preparação.
- Automação n8n para preparação de propostas e notificações com aprovação humana.
- Importação de catálogo a partir de CSV/Excel.
- Cotações de frete, câmbio e integrações externas, quando houver fontes confiáveis.
- Autenticação, perfis de acesso e configuração independente por empresa (multiempresa).
- Publicação e monitoramento do ambiente de demonstração.

**Fora do MVP:** pagamentos reais, precificação alfandegária definitiva, cálculo automático de compatibilidade técnica sem validação, configurador 3D e envio autônomo de propostas.

## Arquitetura técnica

```text
quote-flow-ai/                         # Estrutura pretendida do repositório
├── backend/                           # Java 21 + Spring Boot
│   ├── controller/                    # Endpoints REST
│   ├── dto/                           # Contratos de entrada/saída
│   ├── service/                       # Regras de negócio
│   ├── domain/                        # Entidades e modelo do domínio
│   ├── repository/                    # Persistência
│   └── resources/db/migration/        # Migrações Flyway
├── frontend/                          # React (planejado)
├── automation/                        # Fluxos n8n (planejados)
├── docs/                              # Diagramas e decisões técnicas
└── README.md
```

**Estado real hoje:** o código existente está na pasta `kix-wheels-api`, com pacote `com.kixwheels`. A migração para o nome neutro e para a estrutura acima **ainda será realizada**. O README descreve a identidade pública desejada, sem fingir que a renomeação já aconteceu.

| Camada | Tecnologia | Responsabilidade |
| --- | --- | --- |
| Backend | Java 21, Spring Boot, Maven | REST, validação e lógica comercial |
| Persistência | PostgreSQL, Spring Data JPA, Flyway | Dados, consultas e evolução do esquema |
| Frontend | React | Experiência do usuário |
| IA | API de modelo de linguagem (provedor a definir) | Extração estruturada de informações |
| Automação | n8n | Orquestração de tarefas e propostas |
| Qualidade | JUnit, testes de integração | Verificação de regras e endpoints |
| Entrega | Git, GitHub e hospedagem a definir | Histórico, documentação e demo |

As escolhas futuras poderão ser revistas conforme complexidade, custos e resultados de testes.

## Modelo de dados inicial (planejado)

| Entidade | Atributos ou responsabilidades principais |
| --- | --- |
| `ProductModel` | Identificador, nome, categoria, status |
| `ProductConfiguration` | Produto, atributos e opções escolhidas |
| `Supplier` | Dados de identificação do fornecedor |
| `SupplierPrice` | Fornecedor, configuração, moeda, quantidade, unidade/conjunto, custo e vigência |
| `Customer` | Identificação mínima e informações de contato/entrega |
| `Quote` | Cliente, moeda, status, datas, totais e premissas |
| `QuoteItem` | Configuração, quantidade, preços e custos registrados no momento do orçamento |

**Regras de modelagem:**

- Utilizar `BigDecimal` para dinheiro e registrar códigos de moeda (ex.: `USD`, `BRL`).
- Diferenciar custos **por peça**, **por conjunto** e **por lote**, sem assumir que um conjunto de quatro custa quatro vezes o valor unitário.
- Suportar diferentes configurações dentro de um mesmo conjunto.
- Registrar os valores efetivamente usados no orçamento (*snapshot*), para que uma atualização de preços não altere propostas anteriores.
- Diferenciar **markup** (acréscimo sobre o custo) de **margem** (resultado sobre a receita).
- Armazenar taxas cambiais usadas, quando houver conversão, e indicar a origem e o momento da cotação.
- Em uma futura versão multiempresa, isolar produtos, regras, clientes e dados por organização, com autorização testada no backend.

### Precificação — exemplo conceitual

```text
Custo operacional estimado = custo do fornecedor
                            + adicionais de fabricação
                            + logística
                            + taxas e demais despesas aplicáveis

Resultado estimado = preço de venda - custo operacional estimado

Margem estimada (%) = resultado estimado / preço de venda * 100
```

A margem só é calculada quando o preço de venda é maior que zero. Os campos exatos e o tratamento de impostos serão definidos e testados antes de qualquer uso comercial. Valores de demonstração são sempre **fictícios**.

## IA: comportamento esperado e avaliação

**Entrada ilustrativa:**

> I need a set of four 20-inch wheels with a brushed finish, delivered to Germany.

**Saída estruturada desejada (exemplo, ainda não implementado):**

```json
{
  "quantity": 4,
  "diameterInches": 20,
  "finish": "brushed",
  "destinationCountry": "Germany",
  "productModel": null,
  "missingFields": ["productModel"]
}
```

O modelo deverá preencher apenas dados sustentados pela mensagem, sinalizar incertezas e solicitar dados faltantes. Nenhum custo de fornecedor ou preço de venda será gerado pelo modelo. A saída será validada antes de consultar catálogo e precificação.

**Plano de avaliação:** montar um conjunto versionado de pedidos fictícios, com diferentes idiomas e graus de ambiguidade; comparar JSON produzido com respostas esperadas; medir acerto por campo, taxa de respostas inválidas, campos inventados e necessidade de correção humana. Testes devem incluir entradas maliciosas e tentativas de manipular instruções.

## API atual — como executar

**Pré-requisitos:** Java 21 e acesso às dependências Maven. Estes comandos partem da pasta atual do backend, `kix-wheels-api`.

```bash
./mvnw spring-boot:run
```

Com o servidor em execução, em outro terminal:

```bash
curl http://localhost:8080/api/health
```

```bash
curl -i -X POST http://localhost:8080/api/quotes \
  -H 'Content-Type: application/json' \
  -d '{"customerMessage":"I need four customized wheels"}'
```

**Resposta esperada do POST:**

```json
{
  "status": "received",
  "message": "I need four customized wheels"
}
```

A ordem dos campos JSON pode variar. A API atual utiliza `QuoteRequest` com validação para impedir mensagem vazia; isso **não** significa que já exista um motor de orçamentos.

## Plano de implementação e critérios de pronto

| Fase | Entrega | Critério mínimo de conclusão |
| --- | --- | --- |
| **0 · Ambiente** ✅ | Projeto Spring Boot e endpoints iniciais | `GET /api/health` e `POST /api/quotes` respondem localmente |
| **1 · Dados** ⬜ | PostgreSQL + Flyway + entidades | Banco sobe; migrações aplicam sem erro; dados fictícios consultáveis |
| **2 · Catálogo** ⬜ | CRUD de produtos e preços | Criar, listar, editar e validar produtos e custos via API |
| **3 · Precificação** ⬜ | Serviço de cálculo | Testes cobrem unidade/conjunto, adicionais, margem e erros |
| **4 · IA** ⬜ | Interpretação de pedidos | JSON validado; casos ambíguos detectados; avaliação registrada |
| **5 · Frontend** ⬜ | Interface React | Um pedido pode ser revisado e orçado pela interface |
| **6 · Automação** ⬜ | Fluxo n8n | Proposta preparada em fluxo de demonstração com aprovação humana |
| **7 · Portfólio** ⬜ | Demo, documentação e métricas | Link funcional, vídeo curto, testes e limitações documentados |

### Próximos passos imediatos

1. Renomear de forma controlada o projeto e os pacotes Java para **QuoteFlow AI**, atualizando configurações e imports e testando os endpoints novamente.
2. Adicionar **Spring Data JPA**, **PostgreSQL Driver** e **Flyway** ao Maven.
3. Criar a primeira migração e a entidade `ProductModel`.
4. Popular um catálogo mínimo com dados fictícios e disponibilizar `GET /api/products`.
5. Incluir testes automatizados antes de avançar para cálculos e integração com IA.

## Segurança, privacidade e limites

- Repositório público somente com **dados e preços fictícios**, sem informações privadas de terceiros.
- Chaves de API e senhas em variáveis de ambiente; nunca em código ou commits.
- Proteção de rotas administrativas com autenticação e autorização **antes** de qualquer uso real.
- Registro e acesso mínimo aos dados dos clientes; observância da legislação aplicável de proteção de dados.
- Validação de entradas, limites de uso de serviços externos e revisão humana de propostas.
- Controle de acesso entre empresas na futura arquitetura multiempresa.
- Nenhuma alegação de implantação comercial, precisão da IA ou economia de horas sem evidências.

## Métricas de sucesso propostas

| Indicador | Como será medido |
| --- | --- |
| Tempo de preparação | Comparar a mesma solicitação no fluxo manual e no protótipo |
| Precisão de extração | Campos corretos / campos avaliados em conjunto de testes |
| Taxa de correções | Pedidos que exigem ajuste manual / pedidos avaliados |
| Consistência de preços | Comparar cálculo do sistema com cenários esperados testados |
| Confiabilidade | Testes automatizados, tratamento de erros e validação de entradas |

**Os indicadores ainda não foram medidos.** Quando houver resultados, este README será atualizado com metodologia, amostra e limitações.

## Decisões e aprendizados técnicos

O desenvolvimento será incremental, com commits que documentem implementação, erros corrigidos e decisões de arquitetura. A intenção é demonstrar não apenas a utilização de ferramentas de IA, mas também **modelagem de domínio, engenharia de software, integração de APIs, testes e capacidade de avaliar soluções**.

## Licença e contribuições

**Licença ainda não definida.** Até que uma licença seja adicionada ao repositório, a publicação do código não concede automaticamente permissão de reutilização, modificação ou distribuição. A abertura para contribuições externas será avaliada em etapa posterior.
