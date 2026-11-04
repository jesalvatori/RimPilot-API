# RimPilot — Catálogo de configurações de rodas

Esta entrega cria a estrutura de **busca exata de configurações**, sem inventar preços ou compatibilidade.

## Nova migração

`V5__wheel_configurations.sql` cria a tabela `wheel_configurations` com:

- produto e fornecedor vinculados às tabelas existentes;
- diâmetro em polegadas;
- construção (ex.: `2-piece forged`);
- acabamento (ex.: `brushed silver`);
- situação ativa;
- referência opcional de preço `supplier_prices.wheel_configuration_id`, que **não reatribui** os preços antigos.

## Endpoint de leitura

```http
GET /api/wheel-configurations/search?diameterInches=20&construction=2-piece%20forged&finish=brushed%20silver
```

Exemplo de resposta quando há uma configuração cadastrada:

```json
[
  {
    "configurationId": 1,
    "productId": 1,
    "supplierId": 1,
    "diameterInches": 20,
    "construction": "2-piece forged",
    "finish": "brushed silver",
    "pricingStatus": "REQUIRES_CONFIGURATION_PRICE_VERIFICATION"
  }
]
```

Se não houver configuração correspondente, a resposta será `[]`. **Não há busca aproximada, aprovação de encaixe, nem cálculo de cotação neste endpoint.**

## Cadastro de um exemplo fictício (opcional, somente no banco local)

Antes de inserir, confira a existência dos registros de produto e fornecedor. Use IDs reais do banco local, sem publicar planilhas confidenciais:

```sql
SELECT id, name FROM products;
SELECT id, name FROM suppliers;
INSERT INTO wheel_configurations
    (product_id, supplier_id, diameter_inches, construction, finish)
VALUES (1, 1, 20, '2-piece forged', 'brushed silver');
```

O INSERT é **apenas ilustrativo** e exige que produto e fornecedor ID 1 existam. O nome da configuração e a disponibilidade são fictícios.

## Integração n8n posterior

No caminho `Consultar fornecedores` do Switch, o próximo HTTP Request deverá enviar diâmetro, construção e acabamento extraídos pela IA para o novo endpoint. **Antes de executar, validar que nenhum campo está ausente.** O Java retorna as configurações exatas cadastradas, e a revisão humana decide se o pedido deve seguir para cotação ou consulta ao fornecedor.

O endpoint de leitura atual não possui autenticação e só é adequado a ambiente de desenvolvimento local. Antes de uso comercial, adicionar controle de acesso, autenticação, limites e auditoria. O serviço de preços existente continua ligado ao produto e fornecedor, não garantindo que o preço sirva à configuração específica. Não usar o resultado como cotação pronta.
