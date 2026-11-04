# RimPilot — Entrega para o perfil AI Builder

## Responsabilidades

- **Backend Java:** contratos REST, validação, dados, regras de preços, futura geração de PDF e histórico.
- **Fluxo n8n:** LLM para extração estruturada, decisões condicionais, integração HTTP, erros e supervisão humana.
- **Apresentação:** um atendimento reproduzível de ponta a ponta e métricas avaliadas sem inventar resultados.

## O que esta branch entrega

1. `POST /api/intake/analyze` — recebe os campos extraídos pela IA e decide, por regras simples, se faltam informações ou se podemos consultar o catálogo.
2. Testes unitários para pedidos completos, incompletos e inválidos.
3. Modelo de automação n8n para estudar e configurar.
4. Arquivo de exemplos para testes de extração.
5. CI de build/testes com PostgreSQL no GitHub Actions.

**Não confundir READY_FOR_CATALOG_LOOKUP com orçamento pronto**: ainda precisamos obter preço cadastrado e revisão comercial.

## Critério para apresentação

### Cenário 1 — Cliente incompleto
Mensagem: `Hi, I have a BMW M4 and want aggressive wheels`

Resultado esperado: JSON com desconhecidos em `null`; API identifica dados ausentes; pessoa revisa a resposta sugerida.

### Cenário 2 — Pedido definido
Mensagem: `I need four 20-inch 2-piece wheels in brushed silver`

Resultado esperado: campos normalizados; API libera **consulta ao catálogo**, sem inventar preço.

### Cenário 3 — Pedido fora do catálogo
Mensagem: `Can you make an unusual custom finish not listed?`

Resultado esperado: sem disponibilidade nem preço inventados; consulta humana ao fornecedor.

## Antes da integração final

- Sincronizar a versão mais recente **local** (V3/V4 de preços e PricingService) com a branch.
- Definir políticas de preço e os campos necessários para cotar com o vendedor.
- Criar persistência de atendimento e versões de orçamento.
- Criar gerador PDF e uma interface de revisão.
- Integrar o n8n a um modelo de IA com credenciais guardadas fora do repositório.
- Testar precisão de extração, perguntas necessárias, custo por chamada e tempo ativo do vendedor.

## Atenção a dados reais

Não colocar mensagens identificáveis de clientes, planilhas confidenciais ou preços de compra no GitHub ou em plataformas externas sem autorização adequada.
