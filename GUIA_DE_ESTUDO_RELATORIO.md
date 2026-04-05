# Guia de Estudo do Relatorio

Este material foi feito para ajudar o grupo a estudar o relatorio impresso e responder perguntas em sala com mais seguranca.

O foco aqui e:
- entender os termos estatisticos;
- saber o que cada grafico mostra;
- reconhecer os principais padroes do dataset;
- ter respostas claras para perguntas provaveis.

## 1. O que existe no trabalho

O relatorio foi construido a partir da base de vendas de um e-commerce internacional.

Variavel criada:
- `Total_Sale = Quantity x UnitPrice`

Isso significa:
- `Quantity` = quantidade vendida em uma transacao;
- `UnitPrice` = preco unitario do item;
- `Total_Sale` = valor total daquela transacao.

## 2. Termos que o grupo precisa dominar

### Frequencia absoluta
E a quantidade de vezes que algo aparece.

Exemplo:
- se `Europe` aparece em 526.725 transacoes, essa e a frequencia absoluta.

### Frequencia relativa
E a participacao percentual sobre o total.

Exemplo:
- se `Europe` representa 97,80% do faturamento total, essa e a frequencia relativa em termos percentuais do grafico de setores.

### Media
E a soma de todos os valores dividida pelo numero de observacoes.

Leitura:
- a media e sensivel a valores extremos;
- se houver muitos valores muito altos, ela sobe bastante.

### Mediana
E o valor central da distribuicao.

Leitura:
- metade dos dados fica abaixo dela;
- metade fica acima;
- costuma representar melhor o "valor tipico" quando ha muitos extremos.

### Moda
E o valor que mais se repete.

Se nao houver repeticao relevante, pode aparecer como:
- `amodal`

### Minimo e maximo
Menor e maior valor observado.

### Amplitude
E a diferenca entre o maximo e o minimo.

### Variancia
Mostra o quanto os dados se espalham em torno da media.

Leitura:
- quanto maior a variancia, maior a dispersao.

### Desvio padrao
Tambem mede dispersao, mas em uma escala mais facil de interpretar do que a variancia.

Leitura:
- desvio padrao alto = dados muito espalhados;
- desvio padrao baixo = dados mais concentrados.

Importante:
- o desvio padrao nao deve ser analisado sozinho;
- ele precisa ser comparado com a media e com o contexto da variavel.

Exemplo simples:
- se a media fosse `10` e o desvio padrao fosse `2`, os dados estariam relativamente proximos da media;
- se a media fosse `10` e o desvio padrao fosse `150`, os dados estariam muito espalhados.

Exemplo do trabalho para `Quantity`:
- media = `10,53`
- desvio padrao = `155,59`

Leitura:
- esse desvio padrao e altissimo;
- ele mostra que as quantidades vendidas variam demais;
- isso acontece porque ha muitas quantidades pequenas e alguns valores extremamente altos, como `80.995`.

### Coeficiente de variacao
E o desvio padrao em relacao a media, expresso em porcentagem.

Leitura:
- permite comparar variabilidade entre variaveis diferentes;
- quanto maior, mais heterogeneos sao os dados.

### Quartis
Dividem os dados ordenados em quatro partes.

Interpretacao:
- `Q1`: 25% dos dados estao abaixo;
- `Q2`: mediana;
- `Q3`: 75% dos dados estao abaixo.

### IQR
`IQR = Q3 - Q1`

Leitura:
- mede a dispersao da parte central dos dados;
- e muito usado no boxplot.

Exemplo do trabalho para `Quantity`:
- `Q1 = 1,00`
- `Q3 = 10,00`
- `IQR = 10,00 - 1,00 = 9,00`

Interpretacao:
- os 50% centrais das observacoes de `Quantity` estao entre `1` e `10`;
- isso significa que a metade mais "tipica" da base esta concentrada nesse intervalo;
- valores muito acima disso podem indicar comportamento extremo.

Exemplo do trabalho para `Total_Sale`:
- `Q1 = 3,75`
- `Q3 = 17,70`
- `IQR = 13,95`

Leitura:
- os 50% centrais do valor total por transacao estao entre `3,75` e `17,70`;
- transacoes muito acima desse intervalo merecem atencao porque podem ser outliers.

### Outlier
E um valor muito distante do comportamento mais comum da base.

No boxplot, costuma ser identificado pela regra:
- abaixo de `Q1 - 1,5 x IQR`
- acima de `Q3 + 1,5 x IQR`

### Estratificado por categoria ou continente
Significa que a analise foi separada em grupos.

Exemplo:
- `Total_Sale estratificado por Continent`
- `Total_Sale estratificado por Product_Category`

### Tabela cruzada
E uma tabela que cruza duas variaveis categoricas.

Ela serve para responder perguntas como:
- "Em qual mes determinada categoria apareceu mais?"
- "Em qual continente uma categoria aparece com maior frequencia?"
- "Como os continentes se distribuem ao longo dos meses?"

Importante no seu trabalho:
- as tabelas cruzadas mostram frequencia absoluta;
- isso significa contagem de registros da base;
- nao significa soma de `Quantity`;
- nao significa soma de `Total_Sale`;
- nao significa numero de produtos distintos.

Exemplo de leitura:
- se na tabela `Product_Category x Month`, na linha `Lighting & Candles` e coluna `Nov`, aparecer `5000`, isso quer dizer que houve `5000` registros dessa categoria em novembro.

## 3. Como ler cada grafico

### Histograma
Mostra a distribuicao de frequencias de uma variavel numerica.

No trabalho:
- histograma de `Quantity`

O que observar:
- onde ha maior concentracao;
- se a distribuicao e simetrica ou assimetrica;
- se ha "cauda" para valores altos.

Leitura tipica:
- muitas barras altas no inicio e poucas nos valores muito grandes indicam assimetria a direita.

### Boxplot
Resume a distribuicao de uma variavel por grupo.

No trabalho:
- boxplot de `Quantity` por `Product_Category`

O que observar:
- mediana;
- tamanho da caixa;
- comprimento dos whiskers;
- presenca de outliers.

Leitura tipica:
- caixa maior = mais variabilidade;
- muitos pontos extremos = mais outliers;
- mediana mais alta = grupo com quantidades tipicas maiores.

Como enxergar o IQR no boxplot:
- a caixa vai de `Q1` ate `Q3`;
- a altura da caixa representa o `IQR`;
- se a caixa e grande, o `IQR` e grande;
- se a caixa e pequena, o `IQR` e pequeno.

Exemplo:
- se uma categoria tem `Q1 = 2` e `Q3 = 12`, entao `IQR = 10`;
- isso indica maior dispersao na parte central;
- se outra tem `Q1 = 2` e `Q3 = 5`, entao `IQR = 3`;
- essa segunda categoria tem distribuicao central mais concentrada.

### Grafico de barras
Compara grupos.

No trabalho:
- volume de vendas por categoria;
- volume total por continente;
- top 10 paises por faturamento.

O que observar:
- quem lidera;
- diferencas grandes ou pequenas entre barras;
- se poucos grupos concentram grande parte do resultado.

### Grafico de linha
Mostra evolucao ao longo do tempo.

No trabalho:
- evolucao das vendas por mes

O que observar:
- meses de pico;
- meses de queda;
- tendencia de crescimento ou oscilacao.

### Grafico de setores
Mostra participacao percentual no total.

No trabalho:
- participacao percentual por continente

O que observar:
- quem domina o total;
- quais grupos tem participacao pequena;
- lembrar que fatias muito pequenas podem quase desaparecer visualmente.

Observacao importante para apresentar:
- no grafico de setores, `South America` e `Africa` aparecem como `0,0%` por arredondamento visual, mas nao sao zero de verdade.

## 4. O que o dataset mostra de mais importante

### 4.1 Continentes

Faturamento total por continente:
- `Europe`: `10.426.657,82` e `97,7965%`
- `Oceania`: `138.521,31` e `1,2993%`
- `Asia`: `87.018,94` e `0,8162%`
- `North America`: `7.246,77` e `0,0680%`
- `South America`: `1.143,60` e `0,0107%`
- `Africa`: `1.002,31` e `0,0094%`

Interpretacao pronta:
- o faturamento esta extremamente concentrado na Europa;
- os demais continentes tem participacao muito pequena;
- por isso o grafico de setores mostra uma fatia dominante e varias fatias quase invisiveis.

### 4.2 Categorias de produto com maior faturamento

Top categorias por `Total_Sale`:
- `Other`: `5.625.726,17`
- `Bags & Accessories`: `1.142.178,75`
- `Lighting & Candles`: `881.632,66`
- `Stationery & Crafts`: `723.852,50`
- `Storage & Organization`: `716.711,40`

Interpretacao pronta:
- a categoria `Other` concentra sozinha uma parcela muito grande do faturamento;
- isso sugere forte concentracao em uma categoria agregada e menos detalhada;
- as demais categorias ficam bem abaixo dela.

### 4.3 Meses com maior e menor faturamento

Faturamento por mes:
- `Janeiro`: `1.515.110,70`
- `Novembro`: `1.508.490,58`
- `Outubro`: `1.154.911,30`
- `Setembro`: `1.058.247,32`
- `Fevereiro`: `523.631,89`

Interpretacao pronta:
- ha meses com picos bem claros, especialmente janeiro e novembro;
- fevereiro foi o mes mais fraco entre os observados;
- o comportamento mensal nao e linear, ha oscilacao ao longo do tempo.

### 4.4 Paises com mais transacoes

Top paises por numero de transacoes:
- `United Kingdom`: `485.064`
- `Germany`: `9.033`
- `France`: `8.407`
- `EIRE`: `7.886`
- `Spain`: `2.484`

Interpretacao pronta:
- o Reino Unido domina com enorme distancia;
- o volume de transacoes fora dele cai drasticamente;
- a base e fortemente concentrada nesse pais.

### 4.5 Insight util para responder perguntas comparativas

Mesmo com menos transacoes que a Alemanha, a Holanda aparece com faturamento muito alto.

Leitura:
- quantidade de transacoes e faturamento nao sao a mesma coisa;
- um pais pode ter menos transacoes, mas ticket medio maior.

## 5. Medidas descritivas mais importantes para memorizar

### Quantity
- media: `10,53`
- mediana: `3`
- minimo: `1`
- maximo: `80.995`
- `Q1 = 1`
- `Q3 = 10`
- `IQR = 9`
- desvio padrao: `155,59`
- coeficiente de variacao: `1477,59%`

Interpretacao:
- a media e muito maior que a mediana;
- isso indica assimetria a direita;
- existem valores extremos muito altos;
- a variabilidade e enorme.

### UnitPrice
- media: `3,91`
- mediana: `2,08`
- minimo: `0,06`
- maximo: `13.541,33`
- `Q1 = 1,25`
- `Q3 = 4,13`
- `IQR = 2,88`
- desvio padrao: `35,93`
- coeficiente de variacao: `919,20%`

Interpretacao:
- o preco unitario tambem e bastante assimetrico;
- ha itens com valores muito acima da maioria.

### Total_Sale
- media: `20,13`
- mediana: `9,90`
- minimo: `0,06`
- maximo: `168.469,60`
- `Q1 = 3,75`
- `Q3 = 17,70`
- `IQR = 13,95`
- desvio padrao: `270,49`
- coeficiente de variacao: `1343,58%`

Interpretacao:
- o faturamento por transacao tem grande dispersao;
- poucos valores muito altos puxam a media para cima.

## 6. O que dizer sobre variabilidade

Se o professor perguntar:
- "Essa variavel e homogenea ou heterogenea?"

Resposta segura:
- `Quantity`, `UnitPrice` e `Total_Sale` sao bastante heterogeneas, porque apresentam desvio padrao alto, coeficiente de variacao muito elevado e grande distancia entre mediana e valor maximo.

Se perguntar:
- "Qual evidencia mostra isso?"

Use:
- media bem maior que a mediana;
- maximos extremamente altos;
- CV muito alto;
- presenca de outliers no boxplot.

### Exemplo pronto com `Quantity`

Valores:
- media: `10,53`
- mediana: `3,00`
- moda: `1,00`
- maximo: `80.995,00`
- desvio padrao: `155,59`
- CV: `1477,59%`

Como interpretar:
- a media esta bem acima da mediana;
- a moda e `1`, mostrando que o valor mais frequente e muito baixo;
- o maximo e extremamente alto comparado ao centro da distribuicao;
- o desvio padrao e altissimo em relacao a media;
- por isso a variavel `Quantity` tem variabilidade muito alta e forte assimetria.

Resposta pronta:
- "O desvio padrao de `Quantity` e altissimo. Isso fica claro porque ele e muito maior do que a media, o coeficiente de variacao e extremamente elevado e o valor maximo esta muito distante da mediana e da moda."

## 7. O que dizer sobre outliers

Para `Total_Sale`, o centro da distribuicao vai de:
- `Q1 = 3,75`
- `Q3 = 17,70`

Logo:
- `IQR = 13,95`
- limite superior para outliers fica em aproximadamente `38,63`

Isso significa:
- transacoes bem acima de `38,63` ja podem ser consideradas outliers pelo criterio do boxplot;
- como o valor maximo chega a `168.469,60`, existem outliers muito fortes.

Resposta pronta:
- "Sim, ha outliers evidentes, porque o maximo esta muito acima do intervalo central da distribuicao e o boxplot mostra valores extremos."

### Exemplo de outlier com `Quantity`

Para `Quantity`:
- `Q1 = 1,00`
- `Q3 = 10,00`
- `IQR = 9,00`

Limites do boxplot:
- limite inferior = `1 - 1,5 x 9 = -12,5`
- limite superior = `10 + 1,5 x 9 = 23,5`

Leitura:
- como quantidade nao pode ser negativa, o limite inferior nao preocupa;
- valores acima de `23,5` tendem a ser tratados como outliers;
- como existe valor de ate `80.995`, ha outliers muito fortes.

## 8. Categorias com maior dispersao de Quantity

Categorias com mediana e IQR altos:
- `Seasonal / Christmas`: mediana `6`, `IQR = 10`
- `Lighting & Candles`: mediana `5`, `IQR = 10`
- `Stationery & Crafts`: mediana `5`, `IQR = 10`
- `Bags & Accessories`: mediana `5`, `IQR = 8`

Leitura:
- essas categorias tendem a ter quantidades tipicas mais altas ou mais espalhadas;
- uma caixa maior no boxplot indica maior variabilidade nas quantidades vendidas.

## 9. Como defender o uso de escala logaritmica, se perguntarem

No relatorio atual, alguns graficos usam escala logaritmica para melhorar a leitura visual.

Argumento simples:
- "A escala logaritmica foi usada para facilitar a visualizacao de dados muito assimetricos. Como existem muitos valores pequenos e poucos valores extremamente grandes, o log reduz o efeito dos extremos e permite enxergar melhor a distribuicao completa."

Argumento complementar:
- "O log foi usado apenas na visualizacao. Os dados e os calculos estatisticos continuam baseados nos valores originais."

## 10. Perguntas provaveis e respostas-modelo

### "O que o histograma mostra?"
Resposta:
- "Ele mostra como a `Quantity` se distribui em classes. A maior concentracao esta nas quantidades menores, e ha uma cauda longa para valores altos, indicando assimetria a direita."

### "Como voce sabe que a distribuicao e assimetrica?"
Resposta:
- "Porque a media e maior que a mediana e porque existem valores maximos muito distantes da maior parte da base."

### "O que o boxplot ajuda a comparar?"
Resposta:
- "Ele ajuda a comparar mediana, dispersao e outliers entre as categorias de produto."

### "O que significa uma caixa maior no boxplot?"
Resposta:
- "Significa maior dispersao no intervalo interquartil, ou seja, maior variabilidade na parte central dos dados."

### "O que e IQR, na pratica?"
Resposta:
- "E a distancia entre o primeiro e o terceiro quartil. Ele mostra o tamanho do intervalo onde estao os 50% centrais dos dados."

### "Como sei se o desvio padrao e alto ou baixo?"
Resposta:
- "Nao olho para ele sozinho. Eu comparo com a media e com o coeficiente de variacao. No caso de `Quantity`, o desvio padrao de `155,59` e muito maior que a media de `10,53`, entao a dispersao e altissima."

### "Como ler uma tabela cruzada?"
Resposta:
- "Eu escolho uma linha e uma coluna. O numero na intersecao mostra a frequencia absoluta daquela combinacao. No trabalho, isso significa contagem de registros, nao soma de quantidade nem faturamento."

### "A tabela `Product_Category x Month` mostra o que?"
Resposta:
- "Ela mostra quantos registros de cada categoria apareceram em cada mes. Serve para comparar a distribuicao das categorias ao longo do tempo."

### "A tabela cruzada mostra produtos distintos?"
Resposta:
- "Nao. Ela mostra frequencia absoluta de registros da base para cada combinacao das variaveis."

### "Por que alguns continentes quase nao aparecem no grafico de setores?"
Resposta:
- "Porque a Europa concentra cerca de 97,8% do faturamento. Os outros continentes, especialmente North America, South America e Africa, tem participacoes muito pequenas."

### "South America e Africa sao 0%?"
Resposta:
- "Nao. Elas tem participacao positiva, mas tao pequena que, quando arredondamos para uma casa decimal, aparecem como 0,0%."

### "Qual mes teve melhor desempenho?"
Resposta:
- "Janeiro teve o maior faturamento, muito proximo de novembro, que tambem aparece como pico."

### "Qual pais domina a base?"
Resposta:
- "O United Kingdom domina tanto em numero de transacoes quanto em faturamento."

### "Qual categoria mais se destaca?"
Resposta:
- "A categoria `Other`, com ampla vantagem no faturamento total."

## 11. Frases curtas que ajudam na apresentacao

Use frases como:
- "A base apresenta forte concentracao geografica na Europa."
- "A distribuicao e assimetrica a direita."
- "Ha grande variabilidade nas quantidades e no faturamento."
- "Os outliers puxam a media para cima."
- "A mediana representa melhor o comportamento tipico do que a media nesse caso."
- "Nem sempre mais transacoes significam maior faturamento."

## 12. Erros comuns que o grupo deve evitar

Nao dizer:
- "0,0% significa ausencia total"

Melhor dizer:
- "0,0% significa participacao muito pequena apos arredondamento"

Nao dizer:
- "A media mostra o valor mais comum"

Melhor dizer:
- "A media e o valor medio; o valor mais comum e a moda"

Nao dizer:
- "Boxplot mostra frequencia"

Melhor dizer:
- "Boxplot mostra distribuicao, dispersao, mediana e outliers"

Nao dizer:
- "Q1 = 1 significa 1%"

Melhor dizer:
- "Q1 = 1 significa que 25% dos dados estao em 1 ou abaixo desse valor"

Nao dizer:
- "IQR e a media do meio"

Melhor dizer:
- "IQR e a distancia entre Q1 e Q3, ou seja, o intervalo dos 50% centrais"

Nao dizer:
- "Desvio padrao alto quer dizer valor alto"

Melhor dizer:
- "Desvio padrao alto quer dizer maior espalhamento dos dados"

Nao dizer:
- "Tabela cruzada mostra faturamento"

Melhor dizer:
- "No nosso caso, a tabela cruzada mostra frequencia absoluta de registros"

## 13. Roteiro rapido de estudo em grupo

Cada integrante deve saber responder:
1. O que e `Total_Sale`
2. O que e media, mediana, moda e outlier
3. O que cada grafico representa
4. Por que a Europa domina o faturamento
5. Quais meses foram pico e vale
6. Por que media e mediana estao distantes
7. O que significa alta variabilidade

## 14. Resumo final para memorizar

Se precisarem resumir o trabalho em poucos pontos:
- o faturamento esta fortemente concentrado na Europa;
- o Reino Unido domina a base;
- a categoria `Other` lidera com folga;
- janeiro e novembro foram os meses de maior faturamento;
- `Quantity`, `UnitPrice` e `Total_Sale` sao variaveis muito assimetricas e com alta dispersao;
- ha outliers relevantes;
- a mediana costuma representar melhor o valor tipico do que a media.

## 15. Mini glossario com exemplos do proprio trabalho

### Q1
Primeiro quartil.

Exemplo em `Quantity`:
- `Q1 = 1,00`

Leitura:
- 25% das observacoes de `Quantity` estao em `1` ou abaixo.

### Q2
Segundo quartil.

No relatorio, e a mesma coisa que:
- mediana

Exemplo em `Quantity`:
- `Q2 = 3,00`

Leitura:
- 50% das observacoes estao ate `3`.

### Q3
Terceiro quartil.

Exemplo em `Quantity`:
- `Q3 = 10,00`

Leitura:
- 75% das observacoes estao ate `10`.

### IQR
Intervalo interquartil.

Exemplo em `Quantity`:
- `IQR = 10 - 1 = 9`

Leitura:
- os 50% centrais dos dados estao entre `1` e `10`.

### Desvio padrao
Medida de dispersao.

Exemplo em `Quantity`:
- media = `10,53`
- desvio padrao = `155,59`

Leitura:
- as quantidades variam muito em torno da media.

### Tabela cruzada
Cruzamento entre duas variaveis categoricas.

Exemplo:
- `Product_Category x Month`

Leitura:
- permite ver em que meses cada categoria apareceu mais ou menos.
