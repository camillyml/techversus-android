# TechVersus

Sistema de Avaliação Comparativa Multicritério de Produtos (AHP-TOPSIS)

Aplicativo Android desenvolvido para a disciplina **Programação para Dispositivos Móveis (FACOM32503)**, do Bacharelado em Sistemas de Informação da **Universidade Federal de Uberlândia (UFU)**, sob orientação do Prof. Cláudio C. Rodrigues.

## Sobre o projeto

O TechVersus ajuda o usuário a escolher o melhor produto entre quatro opções, avaliando cinco critérios ao mesmo tempo (como preço, desempenho e bateria). Para isso, combina dois métodos de apoio à decisão:

- **AHP:** o usuário compara os critérios dois a dois (escala de Saaty, 1 a 9). O app calcula os pesos e a Razão de Consistência (RC). Se RC > 0,10, o avanço é bloqueado até a correção.
- **TOPSIS:** usa os pesos e os valores dos produtos para calcular a distância à melhor e à pior situação possível (d+ e d-) e o coeficiente de proximidade (CCi), gerando o ranking final.

## Categorias disponíveis

- **Notebooks Corporativos:** Desempenho, Preço, Bateria, Peso e Qualidade de construção.
- **Smartphones Premium:** Desempenho, Preço, Qualidade das câmeras, Autonomia de bateria e Armazenamento.

## Funcionalidades

- Listagem de categorias e produtos, com detalhes de cada produto
- Comparação de critérios dois a dois (10 comparações)
- Cálculo de pesos, λmax, IC e RC, com alerta de inconsistência
- Entrada dos valores de cada produto, um critério por vez
- Resumo dos dados antes do cálculo
- Ranking final com d+, d- e CCi, destacando o melhor produto
- Análise detalhada: matriz normalizada ponderada e comparação de CCi
- Nova avaliação a qualquer momento

## Tecnologias

- Kotlin
- Jetpack Compose e Material 3
- Arquitetura MVVM (StateFlow)
- Firebase (base de dados remota)
- Git/GitHub, Figma e Microsoft Teams

## Arquitetura

O app é organizado em quatro camadas:

| Camada | Responsabilidade |
|---|---|
| UI (Compose) | Telas e navegação |
| ViewModel | Estado do app e ligação entre telas, cálculos e dados |
| Cálculos | `AhpEngine` (pesos e consistência) e `TopsisEngine` (ranking) |
| Repositório | Acesso aos dados no Firebase |

As telas não acessam cálculos nem dados diretamente: tudo passa pelo ViewModel.

## Estrutura de pastas

```
app/src/main/java/.../techversus/
├── ui/          # telas Compose e navegação
├── viewmodel/   # ViewModel e estados
├── engine/      # AhpEngine e TopsisEngine
├── data/        # Repositório e acesso ao Firebase
└── model/       # classes de dados
```

## Como executar

1. Baixe ou clone o repositório:
   ```
   git clone https://github.com/[SEU_USUARIO]/techversus-android.git
   ```
2. Abra a pasta no **Android Studio**.
3. Adicione o arquivo `google-services.json` em `app/`.
4. Aguarde a sincronização do Gradle.
5. Execute em um emulador ou dispositivo Android.

## Links

- [Protótipo no Figma](https://www.figma.com/proto/lBTkD2SWAPk0th9SYcuk7i/TechVersus?node-id=8-2&t=kF36UPte5T3dsfEp-1)
- [Relatório da Etapa 1](docs/Relatorio_Etapa1_TechVersus.pdf)

