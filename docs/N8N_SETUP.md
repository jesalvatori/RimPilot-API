# Primeiro workflow n8n — interpretação de pedidos

Este fluxo é **um ponto de partida importável, não um fluxo já configurado para produção**.

## Passos

1. Abra o n8n e importe `automation/rimpilot-intake-starter.json`.
2. No nó **OpenAI - Extract Request**, configure uma credencial do tipo **Header Auth** com:
   - Header: `Authorization`
   - Value: `Bearer SUA_CHAVE_DA_API`
   Não coloque a chave diretamente no JSON exportado ou no GitHub.
3. Inicie o Spring Boot com acesso ao PostgreSQL.
4. No nó **RimPilot - Validate Intake**, ajuste a URL conforme sua instalação. Se n8n roda no Docker no Mac e Java roda no host, pode usar `http://host.docker.internal:8080/api/intake/analyze`; se ambos rodam diretamente no Mac, use `http://localhost:8080/api/intake/analyze`.
5. Clique em **Execute workflow** e inspecione os resultados dos nós.

## Dados de entrada

O fluxo de demonstração usa um nó Manual Trigger e uma mensagem fictícia. Futuramente, substitua a entrada manual por webhook/formulário ou integração autorizada com e-mail.

## Como funciona

- O primeiro nó define `customerMessage`.
- O segundo chama uma API de linguagem para extrair apenas dados explícitos em JSON.
- O terceiro converte a resposta em objeto, acrescenta a mensagem original e rejeita JSON inválido.
- O último faz POST para `/api/intake/analyze`, onde o Java aplica as regras de dados faltantes.

## Observações

- A API de IA tem custo próprio; confirme conta, orçamento e limites do provedor.
- O endpoint inicial não salva pedidos, consulta fornecedores nem gera PDFs.
- O resultado não deve ser enviado automaticamente ao cliente.
- Em produção, adicionar autenticação, limites de taxa, tratamento de erros, logs seguros e controle de acesso ao endpoint.
