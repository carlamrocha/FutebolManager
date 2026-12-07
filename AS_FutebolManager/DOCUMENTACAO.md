# PROJETO SEMESTRAL — FUTEBOL MANAGER

## Identificação

**Curso:** Análise e Desenvolvimento de Sistemas

**Disciplina:** Estrutura de Dados

**Integrantes:**
- Carla Magnus Rocha
- Tailon Alves

## 1. Resumo do projeto

O Futebol Manager é um jogo de tabuleiro estratégico
desenvolvido em Java, com execução via console.

Cada jogador assume o papel de um gestor de futebol,
administrando seus recursos financeiros, adquirindo
clubes, recebendo taxas de mando de campo, participando
de leilões e buscando conquistar o maior patrimônio.

O projeto aplica os conceitos de estruturas de dados
estudados durante o semestre, utilizando implementações
manuais de lista duplamente ligada circular, pilha,
fila e algoritmo de ordenação Selection Sort.

## 2. Tecnologias utilizadas

- Linguagem Java
- IntelliJ IDEA
- Programação Orientada a Objetos
- Estruturas de Dados
- Markdown

## 3. Organização do projeto

O projeto foi dividido em cinco pacotes:

- app: classe principal e menu do sistema.
- model: entidades e atributos do jogo.
- estruturas: implementação das estruturas de dados.
- service: regras de negócio e gerenciamento da partida.
- util: configurações, dados e validação de entradas.

## 4. Regras do jogo

- A partida permite de 2 a 6 jogadores.
- O tabuleiro possui de 10 a 40 clubes, além das casas especiais.
- Cada jogador inicia com saldo padrão de R$ 1.000.000,00.
- A movimentação ocorre pelo lançamento de dois dados.
- Os jogadores podem adquirir clubes e receber taxas de mando.
- A passagem pelo Início gera patrocínio de R$ 100.000,00,
  respeitando as regras de voltas pendentes.
- As cartas de Sorte/Revés podem gerar benefícios ou prejuízos.
- O jogo possui regras de rebaixamento, leilão,
  folha salarial e premiação de títulos.
- Em caso de dívida, o jogador poderá perder clubes
  ou ser eliminado por falência.
- A partida termina ao atingir o limite de rodadas
  ou quando resta apenas um jogador não eliminado.
- O campeão é definido pelo maior patrimônio total,
  utilizando o saldo como critério de desempate.

## 5. Estruturas de dados utilizadas

### 5.1 Cadastro de jogadores e clubes — ArrayList

Para armazenar os jogadores e os clubes, foi utilizada
a estrutura ArrayList.

Essa estrutura foi escolhida por permitir inserção,
remoção, consulta e edição dos elementos de maneira
simples e dinâmica.

O ArrayList é utilizado como estrutura de apoio,
sem substituir as estruturas obrigatórias implementadas
manualmente.

**Trechos de código:**

Classe CadastroJogadores:

```java
private final ArrayList<Jogador> jogadores;

public ArrayList<Jogador> getJogadores() {
    return new ArrayList<>(jogadores);
}
```

Classe CadastroClubes:

```java
private final ArrayList<Clube> clubes;

public ArrayList<Clube> getClubes() {
    return new ArrayList<>(clubes);
}
```

**S1 — Cadastro e listagem de jogadores.**

![S1](screenshots/S1.png)

**S2 — Cadastro e listagem de clubes e seus atributos.**

![S2](screenshots/S2.png)

### 5.2 Lista Duplamente Ligada Circular — Tabuleiro

O tabuleiro foi implementado manualmente utilizando
uma lista duplamente ligada circular.

Cada casa possui duas referências:

- next: aponta para a próxima casa.
- prev: aponta para a casa anterior.

A última casa está conectada à primeira, permitindo
que os jogadores completem várias voltas pelo tabuleiro.

Essa estrutura é mais adequada que uma lista simplesmente
ligada, pois permite avançar e retroceder diretamente.

Diferentemente de um vetor, a movimentação não depende
de índices, sendo realizada de nó em nó.

**Trecho de código:**

```java
Casa proxima = jogador.getPosicaoAtual().getNext();
jogador.setPosicaoAtual(proxima);
```

Movimentação para trás:

```java
Casa anterior = jogador.getPosicaoAtual().getPrev();
jogador.setPosicaoAtual(anterior);
```

**S3 — Tabuleiro circular, demonstrando a ligação
entre a última e a primeira casa.**

![S3](screenshots/S3.png)

### 5.3 Pilha — Baralho de Sorte/Revés

O baralho foi implementado utilizando uma pilha
desenvolvida manualmente, seguindo o princípio LIFO
(Last In, First Out).

Isso significa que o último elemento inserido
é o primeiro a ser removido.

O sistema utiliza duas pilhas:

- Pilha principal: armazena as cartas disponíveis.
- Pilha de descarte: armazena as cartas utilizadas.

Quando a pilha principal fica vazia, as cartas
descartadas são recuperadas, embaralhadas e inseridas
novamente no baralho.

O embaralhamento utiliza o algoritmo Fisher-Yates,
com apoio da classe Random.

**Trecho de código:**

```java
public Carta comprarCarta() {
    if (baralho.estaVazia()) {
        reabastecerBaralho();
    }
    return baralho.desempilhar();
}
```

**S4 — Carta de Sorte/Revés e aplicação do seu efeito.**

![S4](screenshots/S4.png)

### 5.4 Fila — Histórico, turnos e Série B

A fila foi implementada manualmente utilizando
o princípio FIFO (First In, First Out).

O primeiro elemento inserido é o primeiro a ser
removido.

Essa estrutura é utilizada para controlar:

- A ordem dos turnos dos jogadores.
- O histórico das jogadas.
- Os jogadores rebaixados para a Série B.
- A ordem dos participantes do leilão.

O histórico possui capacidade configurável, sendo
o valor padrão de 10 registros.

Quando o histórico atinge sua capacidade máxima,
o registro mais antigo é removido para permitir
a inserção de um novo registro.

**Trecho de código:**

```java
while (registros.getTamanho() >= limite) {
    registros.desenfileirar();
}

registros.enfileirar(registro);
```

Os jogadores rebaixados permanecem na fila da
Série B até conseguirem dados iguais ou completarem
três tentativas sem sucesso.

**S5 — Rebaixamento e posição do jogador na fila.**

![S5](screenshots/S5a.png)

**S6 — Permanência e liberação da Série B.**

![S6](screenshots/S6.png)

**S7 — Histórico com pelo menos oito registros.**

![S7](screenshots/S7.png)

### 5.5 Ordenação — Selection Sort

Para gerar a classificação final, foi utilizado
o algoritmo Selection Sort, implementado manualmente.

O algoritmo percorre a lista, identifica o jogador
mais bem classificado e realiza a troca de posições.

A classificação considera o patrimônio total,
o saldo como critério de desempate e a ordem
inversa de eliminação dos jogadores eliminados.

Uma cópia da lista é utilizada para preservar
a ordem original dos jogadores.

**Trecho de código:**

```java
if (melhor != i) {
    Jogador auxiliar = ranking.get(i);
    ranking.set(i, ranking.get(melhor));
    ranking.set(melhor, auxiliar);
}
```

Não foram utilizados métodos prontos de ordenação,
como Collections.sort() ou Arrays.sort().

## 6. Movimentação e passagem pelo Início

A movimentação dos jogadores é realizada de nó em nó,
utilizando as referências next e prev do tabuleiro.

Ao passar pela casa Início no sentido normal,
o jogador recebe o patrocínio e completa uma temporada,
desde que não possua voltas pendentes.

Quando o jogador retrocede cruzando o Início,
uma volta pendente é registrada e nenhum patrocínio
é recebido.

Na próxima passagem pelo Início, essa pendência
é descontada, evitando pagamentos indevidos.

**S8 — Passagem pelo Início com recebimento
do patrocínio e atualização do saldo.**

![S8](screenshots/S8.png)

**S9 — Retrocesso cruzando o Início sem patrocínio.**

![S9](screenshots/S9.png)

## 7. Gerenciamento financeiro

### 7.1 Compra de clubes

Ao visitar um clube sem proprietário, o jogador
pode optar pela compra, desde que possua saldo
suficiente.

Após a confirmação, o valor é descontado do saldo
e o clube passa a pertencer ao jogador.

**S10 — Compra de clube e atualização do saldo.**

![S10](screenshots/S10.png)

### 7.2 Taxa de mando de campo

Quando um jogador visita um clube pertencente
a outro jogador, deve pagar uma taxa de mando.

O valor é calculado multiplicando a taxa base
pelo multiplicador do clube.

O multiplicador aumenta conforme as regras
de visitação, respeitando o limite de 2,0.

**S11 — Cálculo da taxa de mando, débito
e crédito entre jogadores.**

![S11](screenshots/S11.png)

### 7.3 Leilão

Ao cair na casa Leilão, um clube disponível
é sorteado para receber ofertas.

Os participantes são organizados em uma fila,
respeitando a ordem dos turnos.

O lance mínimo corresponde a 50% do valor
original do clube.

O jogador que apresentar a maior oferta válida
adquire o clube pelo valor ofertado.

**S12a — Ativação do leilão e clube sorteado.**

![S12a](screenshots/S12a.png)

**S12b — Ofertas realizadas pelos jogadores.**

![S12b](screenshots/S12b.png)

**S12c — Resultado do leilão.**

![S12c](screenshots/S12c.png)

### 7.4 Venda forçada e falência

Quando um jogador não possui saldo suficiente
para realizar um pagamento, seus clubes são
vendidos ao banco, começando pelo de menor
valor original.

Cada clube é vendido por 50% do seu valor
original, retornando ao banco sem proprietário
e com multiplicador igual a 1,0.

Caso os recursos ainda sejam insuficientes,
o jogador é eliminado da partida.

**S13 — Venda forçada de clubes e/ou falência.**

![S13](screenshots/S13.png)

## 8. Encerramento e relatório final

A partida é encerrada automaticamente quando
o limite de rodadas é atingido ou quando resta
apenas um jogador não eliminado.

O relatório final apresenta:

- Classificação dos jogadores.
- Patrimônio total e saldo.
- Temporadas completas.
- Quantidade de clubes.
- Quantidade de rebaixamentos.
- Clube com a maior taxa de mando.
- Jogador com maior arrecadação em taxas.
- Histórico final das jogadas.
- Identificação do campeão.

**S14 — Relatório final da partida.**

![S14](screenshots/S14.png)

## 9. Divisão de tarefas

### Carla Magnus Rocha

- Organização e desenvolvimento do projeto.
- Implementação das estruturas de dados.
- Desenvolvimento das regras do jogo.
- Implementação do ranking e relatório final.
- Integração das funcionalidades.
- Elaboração da documentação.

### Segundo integrante

- Descrever as atividades efetivamente realizadas
  pelo integrante.

## 10. Declaração de utilização de Inteligência Artificial

Durante o desenvolvimento do projeto, foi utilizada
a ferramenta ChatGPT, da OpenAI, como apoio na
organização do código, implementação das estruturas
de dados, desenvolvimento das regras do jogo,
correção de erros e elaboração da documentação.

Os códigos sugeridos foram inseridos e compilados
no ambiente IntelliJ IDEA.

A verificação das funcionalidades será complementada
pelos testes de execução e screenshots apresentados
nesta documentação.

## 11. Considerações finais

O desenvolvimento do Futebol Manager possibilitou
a aplicação prática dos conceitos de estruturas
de dados e programação orientada a objetos.

A implementação manual das estruturas permitiu
compreender seu funcionamento e sua aplicação
na resolução de problemas.

O projeto integra diferentes estruturas de dados
em um único sistema, demonstrando sua importância
na organização e no processamento das informações.