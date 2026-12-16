# Roteiro de testes: notebooks e pedidos de sala avulsos (SCRUM-360)

Execução em 16/12/2026, com o banco H2 vazio (pasta `data/` apagada antes), regra de prazo padrão (quinta-feira, 18:00, `America/Fortaleza`).

Siga na ordem: os IDs das tabelas (1, 2, 3...) dependem dos passos anteriores. Cada teste pode ser feito no Swagger (**Try it out → corpo → Execute**).

## 1. Cadastrar notebook: `POST /notebooks`

| Corpo usado | Esperado | Código esperado | Obtido | Código obtido |
| --- | --- | --- | --- | --- |
| `{"numero": 12}` | Notebook criado, status `OPERACIONAL` | 201 | `{"id":1,"numero":12,"status":"OPERACIONAL"}` | 201 |
| `{"numero": 12}` (de novo) | Número repetido recusado | 409 | `"Já existe um notebook cadastrado com este número"` | 409 |
| `{"numero": 0}` | Número precisa ser positivo | 400 | `"O número do notebook deve ser maior que zero"` | 400 |

## 2. Consultar notebooks: `GET /notebooks` e `GET /notebooks/{id}`

| Requisição | Esperado | Código esperado | Obtido | Código obtido |
| --- | --- | --- | --- | --- |
| `GET /notebooks` | Lista com o notebook 12 | 200 | `[{"id":1,"numero":12,"status":"OPERACIONAL"}]` | 200 |
| `GET /notebooks?status=OPERACIONAL` | Lista com o notebook 12 | 200 | `[{"id":1,"numero":12,"status":"OPERACIONAL"}]` | 200 |
| `GET /notebooks?status=QUEBRADO` | Status inexistente recusado | 400 | `"Method parameter 'status': Failed to convert value..."` | 400 |
| `GET /notebooks/1` | Notebook 12 | 200 | `{"id":1,"numero":12,"status":"OPERACIONAL"}` | 200 |
| `GET /notebooks/9999` | Não encontrado | 404 | `"Notebook não encontrado"` | 404 |

## 3. Mudar o status: `PATCH /notebooks/{id}/status`

| Rota e corpo usado | Esperado | Código esperado | Obtido | Código obtido |
| --- | --- | --- | --- | --- |
| `/notebooks/1/status` `{"status": "EM_MANUTENCAO"}` | Status alterado | 200 | `{"id":1,"numero":12,"status":"EM_MANUTENCAO"}` | 200 |
| `/notebooks/1/status` `{"status": "MANUTENCAO"}` | Enum escrito errado recusado | 400 | `"JSON parse error: ... not one of the values accepted for Enum class: [OPERACIONAL, EM_MANUTENCAO, BAIXADO]"` | 400 |
| `/notebooks/9999/status` `{"status": "BAIXADO"}` | Não encontrado | 404 | `"Notebook não encontrado"` | 404 |

## 4. Preparar turma, aulas e salas (rotas do Eduardo e do João Pedro)

| Requisição | Corpo usado | Código obtido |
| --- | --- | --- |
| `POST /turmas` | `{"nome": "TDS 2026", "curso": "Técnico em Desenvolvimento de Sistemas", "quantidadeAlunos": 30}` | 201 (turma 1) |
| `POST /aulas` | `{"turmaId": 1, "docente": "Ana Lima", "data": "2026-12-21", "inicio": "13:30", "fim": "17:30", "recursoObrigatorio": "Projetor"}` | 201 (aula 1) |
| `POST /salas` | `{"nome": "Laboratório 3", "capacidade": 32, "tipo": "LABORATORIO", "recursos": "Projetor, 32 computadores"}` | 201 (sala 1) |
| `POST /salas` | `{"nome": "Sala 5", "capacidade": 40, "tipo": "SALA_DE_AULA", "recursos": "Projetor"}` | 201 (sala 2) |

## 5. Criar pedido: `POST /pedidos-sala`

A aula 1 é na segunda-feira 21/12, então o prazo dela é quinta-feira 17/12 às 18:00.

| Corpo usado | Esperado | Código esperado | Obtido | Código obtido |
| --- | --- | --- | --- | --- |
| `{"aulaId": 1, "solicitante": "Maria Souza", "necessidade": "Laboratório com projetor"}` | Pedido 1 com data e horário da aula; `recebidoEm` = `registradoEm`; no prazo | 201 | `"data":"2026-12-21"`, `"inicio":"13:30:00"`, `"prazoLimite":"2026-12-17T18:00:00"`, `"tardio":false` | 201 |
| `{"aulaId": 1, "data": "2026-12-14", "inicio": "08:00", "fim": "12:00", "solicitante": "Maria Souza", "necessidade": "Reposição", "recebidoEm": "2026-12-11T09:00:00"}` | Pedido 2 tardio: o prazo usa a data **do pedido** (14/12 → limite 10/12 18:00), e ele chegou em 11/12 | 201 | `"prazoLimite":"2026-12-10T18:00:00"`, `"tardio":true` | 201 |
| `{"aulaId": 1, "solicitante": "Maria Souza", "necessidade": "Sala", "recebidoEm": "2026-12-20T09:00:00"}` | `recebidoEm` no futuro recusado | 400 | `"O recebimento da mensagem não pode estar no futuro"` | 400 |
| `{"aulaId": 9999, "solicitante": "Maria Souza", "necessidade": "Sala"}` | Aula inexistente | 404 | `"Aula não encontrada"` | 404 |
| `{"aulaId": 1, "inicio": "08:00", "solicitante": "Maria Souza", "necessidade": "Sala"}` | `inicio` sem `fim` recusado | 400 | `"Os horários de início e fim devem ser informados em conjunto"` | 400 |
| `{"aulaId": 1}` | Solicitante e necessidade obrigatórios | 400 | 2 erros: `"A necessidade de sala deve ser informada"`, `"O solicitante deve ser informado"` | 400 |

## 6. Listar e consultar pedidos

| Requisição | Esperado | Código esperado | Obtido | Código obtido |
| --- | --- | --- | --- | --- |
| `GET /pedidos-sala` | Pedidos 1 e 2 | 200 | Pedidos 1 e 2, ambos `PENDENTE` | 200 |
| `GET /pedidos-sala?status=PENDENTE` | Pedidos 1 e 2 | 200 | Pedidos 1 e 2 | 200 |
| `GET /pedidos-sala?status=ABERTO` | Status inexistente recusado | 400 | `"Method parameter 'status': Failed to convert value..."` | 400 |
| `GET /pedidos-sala/pendentes` | Pedidos 1 e 2 com o objeto `aula` completo | 200 | Pedidos 1 e 2, com `"aula":{"id":1,"turmaId":1,"docente":"Ana Lima",...}` | 200 |
| `GET /pedidos-sala/1` | Pedido 1 | 200 | Pedido 1 | 200 |
| `GET /pedidos-sala/9999` | Não encontrado | 404 | `"Pedido não encontrado"` | 404 |

## 7. Aprovar: `POST /pedidos-sala/{id}/aprovar`

| Rota e corpo usado | Esperado | Código esperado | Obtido | Código obtido |
| --- | --- | --- | --- | --- |
| `/pedidos-sala/1/aprovar` `{"salaId": 1}` | Pedido 1 aprovado, sala 1 ocupada | 200 | `"status":"APROVADO"` | 200 |
| `/pedidos-sala/1/aprovar` `{"salaId": 1}` (de novo, mesma sala) | Pedido já aprovado recusado | 409 | **Aceito sem erro:** `"status":"APROVADO"`, sem ocupação duplicada | **200** |
| `/pedidos-sala/1/aprovar` `{"salaId": 2}` (de novo, outra sala) | Aula já está em outra sala | 409 | `"A aula já está registrada em outra sala"` | 409 |
| `/pedidos-sala/2/aprovar` `{"salaId": 2}` | Outro pedido da mesma aula já aprovado | 409 | `"Já existe um pedido aprovado para esta aula"` | 409 |
| `/pedidos-sala/2/aprovar` `{}` | `salaId` obrigatório | 400 | `"A sala deve ser informada"` | 400 |
| `/pedidos-sala/9999/aprovar` `{"salaId": 1}` | Pedido inexistente | 404 | `"Pedido não encontrado"` | 404 |
| `/pedidos-sala/3/aprovar` `{"salaId": 9999}` (pedido 3: aula 2 de 22/12, criada só para este teste) | Sala inexistente | 404 | `"Sala não encontrada"` | 404 |

**Divergência:** aprovar de novo, na mesma sala, um pedido que já está aprovado devolve 200. O service não barra esse caso: a checagem de "já existe pedido aprovado para esta aula" ignora o próprio pedido (`existsByAulaIdAndStatusAndIdNot`), e `registrarAulaEmSala` devolve a ocupação que já existe quando a sala e o horário são os mesmos. Nada é duplicado; a chamada é idempotente. Se a equipe quiser 409 nesse caso, é uma mudança de regra no `PedidoSalaService`, fora do escopo desta documentação.

## 8. Recusar: `POST /pedidos-sala/{id}/recusar`

| Requisição | Esperado | Código esperado | Obtido | Código obtido |
| --- | --- | --- | --- | --- |
| `POST /pedidos-sala/2/recusar` | Pedido 2 recusado, sem ocupar sala | 200 | `"status":"REJEITADO"` | 200 |
| `POST /pedidos-sala/2/recusar` (de novo) | Só pedido pendente pode ser recusado | 409 | `"Apenas pedidos pendentes podem ser recusados"` | 409 |
| `POST /pedidos-sala/1/recusar` (aprovado) | Só pedido pendente pode ser recusado | 409 | `"Apenas pedidos pendentes podem ser recusados"` | 409 |
| `POST /pedidos-sala/9999/recusar` | Não encontrado | 404 | `"Pedido não encontrado"` | 404 |
| `POST /pedidos-sala/2/aprovar` `{"salaId": 2}` (depois de recusado) | Pedido rejeitado não pode ser aprovado | 409 | `"Um pedido rejeitado não pode ser aprovado"` | 409 |
