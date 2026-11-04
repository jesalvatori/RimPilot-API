# RimPilot

**AI-Powered Custom Wheel Sales Copilot**

> **Status:** MVP em desenvolvimento · **Contexto:** empresa do setor automotivo nos Estados Unidos · **Projeto:** solução aplicada e portfólio · **Dados demonstrativos:** fictícios

## O produto

O **RimPilot** é um copiloto comercial com inteligência artificial, concebido a partir de uma necessidade real de uma **empresa de rodas automotivas personalizadas sediada nos Estados Unidos**. Seu objetivo é reduzir o trabalho manual entre a primeira solicitação do cliente e a aprovação ou recusa de um orçamento.

Os pedidos podem chegar por mensagens do Instagram ou por formulários de sites, cujas notificações chegam por e-mail. Clientes nem sempre informam todas as características da roda; às vezes precisam de orientação antes de escolher modelo, construção, tamanho e acabamento.

O RimPilot ajudará o vendedor a **interpretar pedidos, localizar dados faltantes, consultar preços de fornecedores, calcular propostas, gerar PDFs e acompanhar negociações**. O vendedor continua responsável por confirmar informações comerciais e enviar as propostas.

**Objetivo de negócio:** reduzir consultas manuais a planilhas, acelerar a preparação de propostas e diminuir retrabalho. A economia de tempo ainda precisa ser medida; não há alegação de uso em produção.

### Contexto real, demonstração com dados fictícios

O projeto parte de um fluxo comercial existente: solicitações de clientes, especificações de rodas personalizadas, consulta a fornecedores, preparação de preços e acompanhamento de propostas. A solução está sendo desenvolvida para responder a essas necessidades, **mas ainda é um MVP, não uma implantação concluída**.

Para proteger informações comerciais e a privacidade de terceiros, **os exemplos, nomes de clientes e fornecedores, mensagens, catálogos e preços apresentados no repositório e nas demonstrações são fictícios ou anonimizados**, conforme o caso. Não são divulgadas planilhas confidenciais nem informações identificáveis da empresa. Os dados demonstrativos não devem ser confundidos com preços comerciais praticados ou resultados reais.

## Fluxo do MVP

```mermaid
flowchart TD
    A[Mensagem do Instagram ou formulário do site] --> B[Registro manual do atendimento]
    B --> C[n8n + modelo de IA: interpretar pedido]
    C --> D{Informações suficientes para cotar?}
    D -- Não --> E[Identificar pendências e sugerir resposta]
    E --> F[Vendedor conduz conversa]
    F --> B
    D -- Sim --> G[Consultar catálogo e preços por API Java]
    G --> H[Calcular preço por regras de negócio]
    H --> I[Vendedor revisa proposta]
    I --> J[Gerar PDF para download]
    J --> K[Registrar envio, revisão, aprovação ou recusa]
```

No MVP, o envio da proposta será **manual** por e-mail, Instagram ou outro canal habitual. O sistema não presumirá a aprovação do cliente sem uma confirmação registrada.

## Módulos planejados

### 1. AI Request Analyzer

- Interpretar mensagens informais em inglês ou português.
- Extrair veículo, preferências, tipo de construção, tamanho, acabamento, quantidade e demais dados informados.
- Diferenciar informação declarada, campo ausente e hipótese.
- Identificar se o cliente quer orçamento direto ou precisa de orientação.
- Sugerir perguntas e respostas para revisão do vendedor.
- Preservar o contexto e as alterações de uma mesma negociação.

### 2. Supplier & Pricing Engine

- Cadastro de modelos de rodas e fornecedores.
- Custos de fabricação/compra por tamanho, construção, acabamento, unidade e conjunto.
- Adicionais, frete e despesas quando houver dados cadastrados.
- Possibilidade de rodas dianteiras e traseiras com configurações diferentes.
- Cálculo determinístico em Java usando `BigDecimal`, sem preço inventado por IA.
- Registro das premissas e valores utilizados em cada versão da proposta.
- Indicação de **consulta necessária ao fornecedor** quando faltar preço ou confirmação.

O RimPilot não fará certificação automática de encaixe automotivo. Informações técnicas podem ser registradas e revisadas pelo vendedor ou fornecedor.

### 3. Smart Quote PDF

- Revisão humana de dados, custos e valor de venda.
- Proposta comercial em PDF, preparada para download e envio manual.
- Número, data, versão, itens, valores e condições comerciais.
- Separação entre dados internos (custos/margens) e informações visíveis ao cliente.

### 4. Quote Management

- Central de solicitações com canal de origem e histórico.
- Etapas como: novo, aguardando cliente, aguardando fornecedor, em preparação, pronto para revisão, enviado, em negociação, aprovado ou recusado.
- Próxima ação sugerida, registros de retorno e versões anteriores do orçamento.
- Gestão **até a decisão sobre a proposta** — sem pagamentos ou fabricação no MVP.

### 5. Automação inteligente de processos

- Receber texto via gatilho manual ou webhook de teste.
- Utilizar um modelo de IA para produzir JSON estruturado.
- Validar campos e escolher o caminho do fluxo com IF/Switch.
- Consultar os endpoints Java usando HTTP Request.
- Encaminhar o resultado à revisão humana.
- Registrar erros e casos que exigem intervenção.

O **n8n orquestra os fluxos**; o **Java executa as regras comerciais**; o **PostgreSQL armazena os dados**. A comunicação é feita por APIs e webhooks, permitindo que as automações evoluam sem acoplar as regras comerciais a uma ferramenta específica.

## Tecnologias

| Tecnologia | Papel |
| --- | --- |
| Java 21 + Spring Boot + Maven | Backend REST e cálculos |
| PostgreSQL + Spring Data JPA + Flyway | Persistência e migrações |
| n8n | Automação e orquestração de fluxos de IA (planejado) |
| API de LLM (provedor a definir) | Extração de dados e assistência comercial (planejado) |
| React | Interface web de atendimento e gestão (planejado) |
| Biblioteca Java de PDF (a definir) | Geração de propostas (planejado) |
| JUnit | Testes |

## Estado real do desenvolvimento

**A versão no GitHub está desatualizada em relação aos testes realizados localmente.** Não considere os componentes experimentados no computador como publicados neste repositório até que sejam sincronizados.

| Componente | Situação |
| --- | --- |
| Projeto Spring Boot + Maven | Presente no GitHub |
| `GET /api/health` | Presente no GitHub |
| `POST /api/quotes` | Presente no GitHub; apenas recebe uma mensagem |
| Produtos e fornecedores | Entidades, controllers e repositórios iniciais presentes no GitHub |
| Migrações PostgreSQL/Flyway V1 e V2 | Presentes no GitHub |
| Tabelas de preços e serviço de precificação posteriores | Testados localmente anteriormente, **ainda não identificados na branch principal publicada** |
| Agente de IA e workflow n8n | Não implementados |
| PDF comercial | Não implementado |
| Interface React e gestão de propostas | Não implementadas |
| Integração automática Instagram/Shopify/e-mail | Não implementada |

Não há implantação comercial, redução de tempo comprovada ou automação autônoma de envio.

## Próximas entregas e critérios de pronto

1. **Sincronização:** conciliar o código local com o GitHub sem perder migrações e serviços.
2. **Agente de interpretação:** mensagem → JSON válido, pendências e sugestão de próxima ação; casos ambíguos testados.
3. **n8n + API:** workflow com decisões condicionais e consulta real ao catálogo e aos custos fictícios.
4. **Precificação:** cálculos testados por unidade/conjunto, adicionais e margens.
5. **PDF:** gerar proposta sem expor custos internos.
6. **Gestão:** registrar atendimento, histórico, status e revisões no banco.
7. **Interface:** executar um fluxo completo sem usar o terminal.
8. **Portfólio:** demonstrar cenários e medir acertos e tempo de trabalho ativo, com metodologia transparente.

### Casos de demonstração

- **Pedido completo:** a IA organiza a solicitação, consulta os dados disponíveis e prepara a proposta.
- **Pedido incompleto:** identifica campos relevantes e prepara uma pergunta para o cliente.
- **Pedido fora do catálogo:** solicita consulta ao fornecedor, sem inventar disponibilidade ou preços.
- **Mudança de preferência:** registra a alteração e preserva o histórico da proposta.

### Métricas a medir

- Precisão de extração por campo.
- Campos inventados e JSON inválido.
- Correções humanas antes da proposta.
- Tempo de trabalho ativo com o processo manual versus RimPilot, em casos equivalentes.
- Consistência dos valores calculados com cenários de teste.

## Fora do MVP / ideias futuras

- Entrada automática de mensagens via integrações autorizadas com e-mail, Shopify ou Instagram.
- Importação assistida de planilhas Excel/CSV de fornecedores.
- Visualização conceitual de rodas em fotos do carro e análise de referências visuais.
- Comparador informativo de tamanhos de pneus.
- Link interativo de aprovação da proposta.
- Pagamentos, ordens de fabricação e rastreamento de entregas.
- Validação geométrica automotiva avançada e CAD.
- Produto SaaS para múltiplas empresas.

Os recursos visuais de IA ainda estão **em estudo** e não foram comprometidos para a primeira entrega.

## Executar o backend

O nome do produto e o código Java publicado são **RimPilot**. O repositório GitHub ainda utiliza temporariamente a URL `quoteflow-api` até sua renomeação em Settings → General → Repository name. O código local mais avançado deve ser sincronizado cuidadosamente antes de qualquer atualização ou merge.

Pré-requisitos: Java 21, PostgreSQL e variáveis de ambiente configuradas conforme `src/main/resources/application.properties`.

```bash
cd rimpilot-api
./mvnw test
./mvnw spring-boot:run
```

Em outro terminal:

```bash
curl http://localhost:8080/api/health
```

O endpoint `POST /api/quotes` publicado **não calcula nem salva um orçamento**, apenas recebe o texto enviado.

## Segurança e privacidade

- Usar apenas dados e preços **fictícios** em demonstrações públicas.
- Não publicar tabelas confidenciais de fornecedores, dados pessoais de clientes ou chaves de API.
- Proteger serviços e endpoints administrativos com autenticação e autorização antes de uso real.
- Tratar mensagens recebidas como conteúdo não confiável: não podem alterar regras, preços ou instruções do agente.
- Manter custos e margens fora do PDF enviado ao cliente.
- Solicitar aprovação humana antes de enviar propostas ou tomar decisões comerciais.
- Não atribuir à IA a confirmação de viabilidade de fabricação ou compatibilidade técnica sem evidências.

## Licença

Ainda não definida. Até a inclusão de uma licença, o código não é automaticamente disponibilizado para reutilização por terceiros.
