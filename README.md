# Teste de Caixa Branca — Processamento de Pedidos

## 1. Introdução

Este trabalho foi desenvolvido para a disciplina de UX/UI e Testes de Software do curso de Análise e Desenvolvimento de Sistemas do Centro Universitário FACENS.

O objetivo é realizar uma análise de caixa branca em um código Java legado, identificando problemas de qualidade, segurança, validação e funcionamento.

O cenário analisado é o Cenário 3 — Processamento de Pedidos, representado pela classe `ProcessadorPedidos`.

Durante o trabalho, foram realizadas a análise estática do código, a construção dos grafos de fluxo de controle, o cálculo da complexidade ciclomática, a identificação dos caminhos independentes, a execução dos testes e a implementação de uma versão revisada.

## 2. Objetivos

- Identificar problemas no código original.
- Realizar uma análise estática.
- Construir os grafos de fluxo de controle.
- Calcular a complexidade ciclomática.
- Identificar caminhos básicos independentes.
- Elaborar e executar casos de teste.
- Corrigir os problemas encontrados.
- Comparar os resultados das duas versões.

## 3. Tecnologias utilizadas

- Java — JDK 25.
- IntelliJ IDEA.
- Git e GitHub.
- Draw.io.
- Microsoft Excel.
- PowerShell.
- JavaDoc.
- BigDecimal.

Os testes foram implementados utilizando Java, sem dependência de bibliotecas externas.

## 4. Estrutura do projeto

```text
atividade-caixa-branca/
│
├── original/
│   └── ProcessadorPedidos.java
│
├── revisado/
│   └── ProcessadorPedidos.java
│
├── testes/
│   ├── TesteProcessadorPedidosOriginal.java
│   └── TesteProcessadorPedidosRevisado.java
│
├── diagramas/
│   ├── grafo_calcularAcrescimo.drawio
│   ├── grafo_calcularAcrescimo.drawio.png
│   ├── grafo_processar.drawio
│   └── grafo_processar.drawio.png
│
├── evidencias/
│   ├── 02_testes_original.png
│   ├── 05_testes_revisado.png
│   ├── resultado_testes_original.txt
│   └── resultado_testes_revisado.txt
│
├── PLANO_DE_TESTE.xlsx
└── README.md
```

## 5. Descrição do código original

A classe ProcessadorPedidos é responsável por calcular o valor total de um pedido, considerando os preços dos produtos, a forma de pagamento, a quantidade de parcelas e a condição de cliente VIP.

A classe possui três métodos principais:

| Método | Responsabilidade |
|---|---|
| calcularAcrescimo | Calcula o acréscimo conforme a forma de pagamento e a quantidade de parcelas. |
| processar | Calcula o subtotal, aplica descontos e acréscimos e determina a aprovação do pedido. |
| getUltimoTotal | Retorna o último valor total armazenado. |

### 5.1. Regras de negócio identificadas

- Pagamentos via PIX não possuem acréscimo.
- Pagamentos no crédito à vista possuem acréscimo de 3%.
- Pagamentos no crédito com mais de uma parcela possuem acréscimo de 8%.
- Clientes VIP recebem desconto de 10% quando o subtotal é superior a R$ 100,00.
- O acréscimo é calculado após a aplicação do desconto.

## 6. Etapa 1 — Análise estática

A análise estática foi realizada por meio da leitura e inspeção do código-fonte original, sem a necessidade de executá-lo nesta etapa.

Foram avaliados aspectos como documentação, nomenclatura, inicialização de variáveis, estruturas de repetição, tratamento de exceções, validação de entradas e precisão dos cálculos.

Os 18 itens avaliados estão registrados na aba CAIXA BRANCO (ESTÁTICO) da planilha:

[Consultar plano de teste](PLANO_DE_TESTE.xlsx)

### 6.1. Principais problemas encontrados

| Problema | Localização no código original | Consequência |
|---|---|---|
| Ausência de JavaDoc | Linhas 6–49 | Dificuldade de compreensão e manutenção. |
| Pagamento nulo | Linha 8 | Pode gerar NullPointerException. |
| Pagamento desconhecido | Linhas 19–20 | Permite pagamentos inválidos sem acréscimo. |
| Parcelas inválidas | Linhas 13–16 | Aceita parcelas iguais a zero ou negativas. |
| Vetor de preços nulo | Linha 28 | Gera uma exceção durante o processamento. |
| Preços negativos | Linhas 29–31 | Ignora produtos com valores negativos. |
| Vetor vazio | Linhas 26–40 | Permite aprovar pedidos sem produtos. |
| Estado anterior preservado | Linhas 3–4 e 37–44 | Pode retornar uma aprovação de outro pedido. |
| Tratamento inadequado de exceções | Linhas 41–43 | Oculta erros durante o processamento. |
| Utilização de double | Linhas 3, 7, 26 e 36 | Pode causar imprecisão em cálculos monetários. |
| Valores numéricos fixos | Linhas 14, 16, 33 e 34 | Dificulta alterações nas regras de negócio. |
| Ausência de validação de valores especiais | Linhas 29–30 | Pode aceitar valores infinitos ou ignorar NaN. |

### 6.2. Aspectos positivos identificados

- Nomes de classes e métodos significativos.
- Variáveis inicializadas corretamente.
- Estrutura de repetição com condição de parada.
- Utilização de atributos privados.
- Organização básica das operações em métodos.

Não foi possível verificar a conformidade com uma arquitetura específica, pois não foi fornecido um padrão arquitetural de referência.

## 7. Etapa 2 — Grafos de fluxo de controle

Os grafos de fluxo de controle representam os possíveis caminhos de execução do código original.

Foram elaborados grafos para os métodos calcularAcrescimo e processar.

### 7.1. Convenções utilizadas

- Elipse: início ou saída do método.
- Retângulo: instrução ou bloco de processamento.
- Losango: condição ou estrutura de decisão.
- Seta contínua: fluxo normal de execução.
- Seta tracejada: fluxo excepcional.
- N: identificação de um nó.

As condições compostas foram representadas separadamente quando existe avaliação de curto-circuito.

Os fluxos excepcionais relevantes foram incluídos nos grafos.

### 7.2. Grafo do método calcularAcrescimo

![Grafo calcularAcrescimo](diagramas/grafo_calcularAcrescimo.drawio.png)

[Arquivo editável do grafo](diagramas/grafo_calcularAcrescimo.drawio)

| Nó | Descrição |
|---|---|
| N1 | Início do método. |
| N2 | Inicialização do acréscimo. |
| N3 | Switch da forma de pagamento. |
| N4 | PIX sem acréscimo e break. |
| N5 | Verificação da quantidade de parcelas. |
| N6 | Caso default, sem acréscimo. |
| N7 | Aplicação de acréscimo de 8%. |
| N8 | Aplicação de acréscimo de 3%. |
| N9 | Break do pagamento no crédito. |
| N10 | Retorno do acréscimo. |
| N11 | Saída normal ou excepcional do método. |

### 7.3. Grafo do método processar

![Grafo processar](diagramas/grafo_processar.drawio.png)

[Arquivo editável do grafo](diagramas/grafo_processar.drawio)

| Nó | Descrição |
|---|---|
| N1 | Início do método. |
| N2 | Inicialização do subtotal. |
| N3 | Início do try e inicialização do índice. |
| N4 | Verificação da condição do for. |
| N5 | Verificação do preço do produto. |
| N6 | Soma do preço ao subtotal. |
| N7 | Incremento do índice. |
| N8 | Verificação se o cliente é VIP. |
| N9 | Verificação se o subtotal é superior a 100. |
| N10 | Aplicação do desconto de 10%. |
| N11 | Cálculo do total com acréscimo. |
| N12 | Verificação se o total é maior ou igual a zero. |
| N13 | Atualização do total e da aprovação. |
| N14 | Captura da exceção e preservação do estado anterior. |
| N15 | Retorno da aprovação. |
| N16 | Saída do método. |

## 8. Etapa 3 — Complexidade ciclomática

A complexidade ciclomática é uma métrica proposta por Thomas McCabe que permite identificar a quantidade de caminhos linearmente independentes de um grafo de fluxo de controle.

A fórmula utilizada foi:

```text
V(G) = E - N + 2P
```

Onde:

- E: quantidade de arestas.
- N: quantidade de nós.
- P: quantidade de componentes conectados.
- V(G): complexidade ciclomática.

### 8.1. Método calcularAcrescimo

```text
E = 14
N = 11
P = 1

V(G) = 14 - 11 + 2(1)
V(G) = 5
```

O método possui complexidade ciclomática igual a 5.

#### Conferência pelas decisões

- Switch com três alternativas normais: +2.
- Condição parcelas > 1: +1.
- Fluxo excepcional de pagamento nulo: +1.
- Caminho inicial: +1.

```text
V(G) = 2 + 1 + 1 + 1
V(G) = 5
```

### 8.2. Método processar

```text
E = 22
N = 16
P = 1

V(G) = 22 - 16 + 2(1)
V(G) = 8
```

O método possui complexidade ciclomática igual a 8.

#### Conferência pelas decisões

- Condição do for: +1.
- Verificação do preço: +1.
- Verificação do cliente VIP: +1.
- Verificação do subtotal superior a 100: +1.
- Verificação do total: +1.
- Fluxo excepcional de vetor nulo: +1.
- Fluxo excepcional de pagamento nulo: +1.
- Caminho inicial: +1.

```text
V(G) = 1 + 1 + 1 + 1 + 1 + 1 + 1 + 1
V(G) = 8
```

### 8.3. Comparação dos métodos

| Método | Nós | Arestas | Complexidade |
|---|---:|---:|---:|
| calcularAcrescimo | 11 | 14 | 5 |
| processar | 16 | 22 | 8 |

O método processar apresenta maior complexidade por possuir uma estrutura de repetição, mais condições e fluxos excepcionais.

Os valores apresentados correspondem aos grafos do código original e incluem as arestas excepcionais representadas.

## 9. Etapa 4 — Caminhos básicos independentes

Os caminhos independentes foram identificados a partir dos grafos de fluxo de controle.

Cada novo caminho da base acrescenta pelo menos uma aresta ainda não percorrida pelos caminhos anteriores.

### 9.1. Método calcularAcrescimo

| Caminho | Sequência de nós | Descrição | Teste |
|---|---|---|---|
| C1 | N1 → N2 → N3 → N4 → N10 → N11 | Pagamento PIX. | CT01 |
| C2 | N1 → N2 → N3 → N5 → N7 → N9 → N10 → N11 | Crédito parcelado. | CT02 |
| C3 | N1 → N2 → N3 → N5 → N8 → N9 → N10 → N11 | Crédito à vista. | CT03 |
| C4 | N1 → N2 → N3 → N6 → N10 → N11 | Pagamento desconhecido. | CT04 |
| C5 | N1 → N2 → N3 → N11 | Pagamento nulo e saída excepcional. | CT05 |

### 9.2. Método processar

#### P1 — Pedido sem produtos

```text
N1 → N2 → N3 → N4 → N8 → N11 →
N12 → N13 → N15 → N16
```

Caso de teste: CT06.

#### P2 — Pedido com preço positivo

```text
N1 → N2 → N3 → N4 → N5 → N6 →
N7 → N4 → N8 → N11 → N12 →
N13 → N15 → N16
```

Caso de teste: CT07.

#### P3 — Pedido com preço negativo

```text
N1 → N2 → N3 → N4 → N5 → N7 →
N4 → N8 → N11 → N12 → N13 →
N15 → N16
```

Caso de teste: CT08.

#### P4 — Cliente VIP sem desconto

```text
N1 → N2 → N3 → N4 → N5 → N6 →
N7 → N4 → N8 → N9 → N11 →
N12 → N13 → N15 → N16
```

Caso de teste: CT09.

#### P5 — Cliente VIP com desconto

```text
N1 → N2 → N3 → N4 → N5 → N6 →
N7 → N4 → N8 → N9 → N10 →
N11 → N12 → N13 → N15 → N16
```

Caso de teste: CT10.

#### P6 — Vetor de preços nulo

```text
N1 → N2 → N3 → N4 → N14 →
N15 → N16
```

Caso de teste: CT11.

#### P7 — Pagamento nulo

```text
N1 → N2 → N3 → N4 → N8 →
N11 → N14 → N15 → N16
```

Caso de teste: CT12.

#### P8 — Total que não satisfaz a condição total >= 0

```text
N1 → N2 → N3 → N4 → N8 →
N11 → N12 → N15 → N16
```

Este caminho foi identificado no grafo, mas não foi executado nos testes.

Na implementação original, os preços negativos são ignorados e os acréscimos e descontos utilizados não tornam o subtotal negativo. Portanto, não foi encontrada uma entrada direta que percorresse esse caminho na implementação analisada.

A existência desse caminho no grafo não significa que ele seja necessariamente executável.

### 9.3. Resumo dos caminhos

| Método | Caminhos identificados | Caminhos da base exercitados |
|---|---:|---:|
| calcularAcrescimo | 5 | 5 |
| processar | 8 | 7 |

Os caminhos exercitados foram associados aos casos de teste por meio da inspeção do código e das entradas utilizadas. Não foi utilizada uma ferramenta automática de medição de cobertura.

## 10. Etapa 5 — Testes do código original

Os testes foram desenvolvidos para verificar o comportamento do código original, incluindo situações válidas e inválidas.

Os resultados esperados nesta etapa representam o comportamento identificado na implementação original, inclusive seus defeitos.

### 10.1. Matriz de testes

| ID | Entrada ou cenário | Resultado esperado | Resultado obtido | Status |
|---|---|---|---|---|
| CT01 | PIX, subtotal 100, 1 parcela | Acréscimo 0 | 0 | PASSOU |
| CT02 | Crédito, subtotal 100, 2 parcelas | Acréscimo 8 | 8 | PASSOU |
| CT03 | Crédito, subtotal 100, 1 parcela | Acréscimo 3 | 3 | PASSOU |
| CT04 | DINHEIRO, subtotal 100 | Acréscimo 0 | 0 | PASSOU |
| CT05 | Pagamento nulo | NullPointerException | NullPointerException | PASSOU |
| CT06 | Vetor vazio, PIX | true, total 0 | true, total 0 | PASSOU |
| CT07 | [50], PIX | true, total 50 | true, total 50 | PASSOU |
| CT08 | [-50], PIX | true, total 0 | true, total 0 | PASSOU |
| CT09 | [100], PIX, VIP | true, total 100 | true, total 100 | PASSOU |
| CT10 | [200], PIX, VIP | true, total 180 | true, total 180 | PASSOU |
| CT11 | Vetor nulo | false, total 0 | false, total 0 | PASSOU |
| CT12 | Vetor vazio e pagamento nulo | false, total 0 | false, total 0 | PASSOU |
| CT13 | [100], crédito, 0 parcelas | true, total 103 | true, total 103 | PASSOU |
| CT14 | [100], pagamento INVALIDO | true, total 100 | true, total 100 | PASSOU |
| CT15 | Pedido válido seguido de pedido com vetor nulo | true, depois true, total 100 | true, depois true, total 100 | PASSOU |
| CT16 | [200], VIP, crédito, 2 parcelas | true, total 194,40 | true, total 194,40 | PASSOU |
| CT17 | [20, 30, 50], PIX | true, total 100 | true, total 100 | PASSOU |
| CT18 | [50, -20, 30], PIX | true, total 80 | true, total 80 | PASSOU |

Quando não informado, foi utilizada uma parcela e cliente não VIP.

### 10.2. Resultados

| Indicador | Resultado |
|---|---:|
| Total de testes | 18 |
| Testes aprovados | 18 |
| Testes reprovados | 0 |
| Percentual de aprovação | 100% |

### 10.3. Evidências

![Resultado dos testes originais](evidencias/02_testes_original.png)

[Consultar resultados completos dos testes originais](evidencias/resultado_testes_original.txt)

As evidências acima correspondem aos casos CT01 até CT18.

### 10.4. Análise dos resultados

Apesar de todos os testes terem passado, foram confirmados problemas no funcionamento do código original.

Os testes CT04, CT06, CT08, CT13, CT14, CT15 e CT18 demonstram comportamentos inadequados que estavam presentes na implementação.

O CT05 também confirmou a ocorrência de uma exceção causada pela ausência de validação do pagamento.

O principal problema identificado foi a preservação do estado anterior. Após um pedido válido, um pedido inválido poderia retornar a aprovação e o valor do pedido anterior.

Dessa forma, a aprovação dos testes indica que os resultados observados corresponderam aos comportamentos esperados da implementação original, e não que o código estava livre de defeitos.

## 11. Etapa 6 — Revisão do código

Após a análise e execução dos testes, foi desenvolvida uma versão revisada da classe ProcessadorPedidos.

O código original foi preservado na pasta original, permitindo a comparação entre as duas versões.

### 11.1. Validação da forma de pagamento

Foi criado o método validarPagamento, responsável por verificar se a forma de pagamento é válida.

A versão revisada aceita PIX e CREDITO, rejeitando valores nulos ou desconhecidos.

### 11.2. Validação das parcelas

Foi adicionada uma validação para impedir quantidades de parcelas iguais a zero ou negativas.

Também foi definida a regra de que pagamentos via PIX devem possuir apenas uma parcela.

### 11.3. Validação dos produtos

A versão revisada rejeita:

- Vetores nulos.
- Vetores vazios.
- Preços negativos.
- Valores infinitos.
- Valores NaN.

Diferentemente da versão original, um produto inválido provoca a rejeição do pedido completo.

### 11.4. Reinicialização do estado

Os atributos ultimoTotal e aprovado são reinicializados no início de cada processamento.

```java
ultimoTotal = 0;
aprovado = false;
```

Essa alteração impede que um pedido inválido utilize informações de um pedido anterior.

### 11.5. Precisão monetária

A classe BigDecimal foi utilizada nos cálculos internos para melhorar a precisão das operações monetárias.

O valor final é arredondado para duas casas decimais utilizando RoundingMode.HALF_UP.

```java
BigDecimal total = subtotal.add(acrescimo)
        .setScale(2, RoundingMode.HALF_UP);
```

Os parâmetros e retornos públicos em double foram mantidos para preservar a compatibilidade com a interface original.

### 11.6. Utilização de constantes

As taxas e o limite de desconto foram transformados em constantes nomeadas:

```java
private static final BigDecimal TAXA_CREDITO_PARCELADO =
        new BigDecimal("0.08");

private static final BigDecimal TAXA_CREDITO_AVISTA =
        new BigDecimal("0.03");

private static final BigDecimal DESCONTO_VIP =
        new BigDecimal("0.10");

private static final BigDecimal LIMITE_DESCONTO =
        new BigDecimal("100.00");
```

Essa alteração facilita a compreensão e manutenção das regras de negócio.

### 11.7. Tratamento de exceções

O tratamento genérico de RuntimeException foi substituído pelo tratamento de IllegalArgumentException para as falhas de validação previstas.

```java
catch (IllegalArgumentException e) {
    System.err.println(
            "Pedido rejeitado: " + e.getMessage());
}
```

A versão revisada informa o motivo da rejeição em vez de ignorar a exceção.

### 11.8. Documentação JavaDoc

Foram adicionados comentários JavaDoc à classe e aos métodos, descrevendo suas responsabilidades, parâmetros, retornos e exceções aplicáveis.

Também foram documentadas as regras de desconto e acréscimo.

### 11.9. Premissas adotadas

Como não foi disponibilizada uma especificação completa das regras de negócio, algumas decisões foram adotadas durante a revisão:

- Aceitar somente PIX e CREDITO.
- Rejeitar pedidos sem produtos.
- Rejeitar o pedido completo quando existir um preço inválido.
- Exigir parcelas positivas.
- Exigir uma única parcela para pagamentos via PIX.
- Arredondar valores monetários para duas casas decimais.
- Retornar total zero após a rejeição de um pedido.

Essas decisões representam propostas de correção e devem ser validadas com os responsáveis pelas regras de negócio em um sistema real.

## 12. Etapa 7 — Testes do código revisado

Após as correções, os 18 casos de teste iniciais foram reaplicados, com os resultados esperados ajustados para as novas validações.

Também foram adicionados seis novos casos de teste para verificar situações complementares.

### 12.1. Matriz de testes

| ID | Entrada ou cenário | Resultado esperado | Resultado obtido | Status |
|---|---|---|---|---|
| CT01 | PIX, subtotal 100, 1 parcela | Acréscimo 0 | 0 | PASSOU |
| CT02 | Crédito, subtotal 100, 2 parcelas | Acréscimo 8 | 8 | PASSOU |
| CT03 | Crédito, subtotal 100, 1 parcela | Acréscimo 3 | 3 | PASSOU |
| CT04 | Pagamento DINHEIRO | IllegalArgumentException | IllegalArgumentException | PASSOU |
| CT05 | Pagamento nulo | IllegalArgumentException | IllegalArgumentException | PASSOU |
| CT06 | Vetor vazio | false, total 0 | false, total 0 | PASSOU |
| CT07 | [50], PIX | true, total 50 | true, total 50 | PASSOU |
| CT08 | [-50], PIX | false, total 0 | false, total 0 | PASSOU |
| CT09 | [100], PIX, VIP | true, total 100 | true, total 100 | PASSOU |
| CT10 | [200], PIX, VIP | true, total 180 | true, total 180 | PASSOU |
| CT11 | Vetor nulo | false, total 0 | false, total 0 | PASSOU |
| CT12 | Vetor vazio e pagamento nulo | false, total 0 | false, total 0 | PASSOU |
| CT13 | Crédito com 0 parcelas | false, total 0 | false, total 0 | PASSOU |
| CT14 | Pagamento INVALIDO | false, total 0 | false, total 0 | PASSOU |
| CT15 | Pedido válido seguido de pedido com vetor nulo | true, depois false, total 0 | true, depois false, total 0 | PASSOU |
| CT16 | [200], VIP, crédito, 2 parcelas | true, total 194,40 | true, total 194,40 | PASSOU |
| CT17 | [20, 30, 50], PIX | true, total 100 | true, total 100 | PASSOU |
| CT18 | [50, -20, 30], PIX | false, total 0 | false, total 0 | PASSOU |
| CT19 | Preço infinito | false, total 0 | false, total 0 | PASSOU |
| CT20 | Preço NaN | false, total 0 | false, total 0 | PASSOU |
| CT21 | PIX com 2 parcelas | false, total 0 | false, total 0 | PASSOU |
| CT22 | Crédito com -1 parcela | false, total 0 | false, total 0 | PASSOU |
| CT23 | [0.10, 0.20], PIX | true, total 0,30 | true, total 0,30 | PASSOU |
| CT24 | Acréscimo sobre subtotal -100 | IllegalArgumentException | IllegalArgumentException | PASSOU |

Quando não informado, foi utilizada uma parcela e cliente não VIP.

### 12.2. Resultados

| Indicador | Resultado |
|---|---:|
| Total de testes | 24 |
| Testes aprovados | 24 |
| Testes reprovados | 0 |
| Percentual de aprovação | 100% |

### 12.3. Evidências

![Resultado dos testes revisados](evidencias/05_testes_revisado.png)

[Consultar resultados completos dos testes revisados](evidencias/resultado_testes_revisado.txt)

As evidências acima correspondem aos casos CT01 até CT24.

## 13. Comparação entre as versões

### 13.1. Comparação das características

| Característica | Código original | Código revisado |
|---|---|---|
| Validação de pagamento | Inadequada | Implementada |
| Validação de parcelas | Ausente | Implementada |
| Validação de vetor nulo | Ausente | Implementada |
| Validação de vetor vazio | Ausente | Implementada |
| Preços negativos | Ignorados | Rejeitados |
| Valores infinitos | Podem ser aceitos | Rejeitados |
| Valores NaN | Ignorados | Rejeitados |
| Estado anterior | Preservado indevidamente | Reinicializado |
| Cálculos monetários | double | BigDecimal internamente |
| Tratamento de exceções | Exceção ignorada | Motivo da rejeição informado |
| Taxas e limites | Valores fixos no código | Constantes nomeadas |
| Documentação | Ausente | JavaDoc |
| Desconto VIP | Implementado | Preservado e documentado |

### 13.2. Comparação dos comportamentos corrigidos

| Caso | Original | Revisado |
|---|---|---|
| CT04 — Pagamento desconhecido | Acréscimo zero | Exceção de validação |
| CT05 — Pagamento nulo | NullPointerException | IllegalArgumentException |
| CT06 — Vetor vazio | Pedido aprovado | Pedido rejeitado |
| CT08 — Preço negativo | Pedido aprovado | Pedido rejeitado |
| CT13 — Zero parcelas | Pedido aprovado | Pedido rejeitado |
| CT14 — Pagamento inválido | Pedido aprovado | Pedido rejeitado |
| CT15 — Estado anterior | Aprovação anterior preservada | Estado reinicializado |
| CT18 — Preços misturados | Preço negativo ignorado | Pedido rejeitado |

### 13.3. Comparação dos resultados dos testes

| Indicador | Original | Revisado |
|---|---:|---:|
| Testes executados | 18 | 24 |
| Testes aprovados | 18 | 24 |
| Testes reprovados | 0 | 0 |
| Taxa de aprovação | 100% | 100% |

A quantidade de casos de teste aumentou de 18 para 24, representando um crescimento de aproximadamente 33,33%.

A versão revisada manteve os comportamentos válidos da versão original nos cenários testados e passou a rejeitar entradas inadequadas.

## 14. Como executar o projeto

### 14.1. Pré-requisitos

- Java JDK 25 instalado.
- Terminal com acesso aos comandos java e javac.
- Git, caso seja necessário clonar o repositório.

Os comandos devem ser executados na pasta raiz do projeto.

### 14.2. Verificar a instalação do Java

```powershell
java -version
javac -version
```

### 14.3. Compilar o código original

```powershell
javac -encoding UTF-8 -d target/original original/ProcessadorPedidos.java testes/TesteProcessadorPedidosOriginal.java
```

### 14.4. Executar os testes originais

```powershell
java -cp target/original TesteProcessadorPedidosOriginal
```

### 14.5. Salvar os resultados originais

```powershell
java -cp target/original TesteProcessadorPedidosOriginal | Tee-Object -FilePath evidencias/resultado_testes_original.txt
```

### 14.6. Compilar o código revisado

```powershell
javac -encoding UTF-8 -d target/revisado revisado/ProcessadorPedidos.java testes/TesteProcessadorPedidosRevisado.java
```

### 14.7. Executar os testes revisados

```powershell
java -cp target/revisado TesteProcessadorPedidosRevisado
```

### 14.8. Salvar os resultados revisados

```powershell
java -cp target/revisado TesteProcessadorPedidosRevisado 2>&1 | Tee-Object -FilePath evidencias/resultado_testes_revisado.txt
```

As versões são compiladas em diretórios diferentes porque ambas possuem uma classe chamada ProcessadorPedidos.

Durante a execução dos testes revisados, podem aparecer mensagens de rejeição no terminal. Essas mensagens fazem parte do comportamento esperado nos testes de entradas inválidas e não representam necessariamente falhas nos testes.

## 15. Limitações do trabalho

- A análise foi realizada com base no código fornecido e nas regras de negócio identificadas.
- Não foi disponibilizada uma arquitetura de referência.
- Não foi utilizada uma ferramenta automática de medição de cobertura.
- O caminho correspondente à condição total >= 0 falsa não foi executado.
- Os grafos e os cálculos de complexidade correspondem ao código original.
- A aprovação de todos os testes não garante a ausência de outros defeitos.
- Não foram realizados testes de desempenho ou concorrência.
- Apesar da utilização de BigDecimal internamente, a interface pública ainda utiliza double.
- Os testes utilizam uma tolerância de 0,0001 para comparação de valores monetários. Por isso, o CT23 verifica o resultado esperado, mas não comprova isoladamente a eliminação de imprecisões de ponto flutuante.
- O CT12 utiliza duas entradas inválidas simultaneamente. A rejeição é verificada, mas o teste não isola completamente cada validação.

## 16. Conclusão

A realização deste trabalho permitiu compreender a importância dos testes de caixa branca para identificar problemas que podem não ser percebidos apenas pela utilização normal de um sistema.

A análise estática possibilitou identificar falhas relacionadas à validação de dados, tratamento de exceções, precisão monetária e preservação do estado anterior.

A construção dos grafos e o cálculo da complexidade ciclomática ajudaram a compreender os caminhos de execução dos métodos e a elaborar os casos de teste.

Após as correções, a versão revisada apresentou melhorias na validação das entradas, na organização do código, na documentação e no tratamento de erros.

Foram executados 18 testes no código original e 24 testes no código revisado, todos com os resultados esperados para suas respectivas versões.

Conclui-se que as correções tornaram o processamento de pedidos mais confiável nos cenários avaliados, mantendo as principais regras de negócio identificadas no código original.

## 17. Referências

MCCABE, Thomas J. A Complexity Measure. IEEE Transactions on Software Engineering, v. SE-2, n. 4, p. 308–320, 1976.

https://doi.org/10.1109/TSE.1976.233837

ORACLE. Java Documentation.

https://docs.oracle.com/en/java/

ORACLE. BigDecimal — Java API Documentation.

https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/math/BigDecimal.html

ORACLE. JavaDoc Guide.

https://docs.oracle.com/en/java/javase/25/javadoc/

DRAW.IO. Diagramming Documentation.

https://www.drawio.com/doc/

FACENS. Material didático da disciplina de UX/UI e Testes de Software, 2026.