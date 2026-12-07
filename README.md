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

- Kotlin 2.2 e Jetpack Compose com Material 3 (tema escuro do protótipo, fonte Inter)
- Arquitetura MVVM: um `ViewModel` com `StateFlow` (estados Idle, Processing, Success e Error)
- Navigation Compose (uma Activity, nove telas)
- Firebase Cloud Firestore (base remota), com cópia local em JSON
- Gson (leitura do JSON) e Coil (fotos por URL, opcional)
- Testes de unidade com JUnit e kotlinx-coroutines-test
- Git/GitHub (com GitHub Actions), Figma e Microsoft Teams

Versões principais: Android Gradle Plugin 8.13.2, Gradle 8.14.3, Compose BOM 2025.10.01, Firebase BOM 34.5.0, minSdk 26 (Android 8.0), compileSdk/targetSdk 36.

## Arquitetura

O app é organizado em quatro camadas:

| Camada | Responsabilidade |
|---|---|
| UI (Compose) | Telas, componentes visuais e navegação (`ui/`) |
| ViewModel | Estado do app e ligação entre telas, cálculos e dados (`DecisionViewModel`) |
| Cálculos | `AhpEngine` (pesos e consistência), `TopsisEngine` (ranking) e `SaatyScale` (escala 1 a 9) |
| Repositório | `CatalogRepository`: lê o Firestore e, se não der, o JSON local |

As telas não acessam cálculos nem dados diretamente: tudo passa pelo ViewModel. As dependências são criadas à mão em `di/AppContainer.kt` (sem Hilt, para manter o projeto simples).

### Fluxo de telas

Abertura → Categorias → Produtos (↔ Detalhes do produto) → Importância dos critérios (AHP) → Valores dos produtos (uma tela por critério) → Resumo → Ranking → Análise detalhada. "Nova avaliação" volta às Categorias.

### Métodos

- **AHP:** a tela de importância tem um controle deslizante com a escala de Saaty (9 7 5 3 1 3 5 7 9) para cada um dos 10 pares de critérios. Os pesos saem da normalização das colunas da matriz e da média das linhas, como pede o enunciado. Depois o app calcula λmax, IC = (λmax − n)/(n − 1), IR (tabela de Saaty) e RC = IC/IR. Com RC > 0,10 o botão de avançar fica bloqueado e aparece um aviso.
- **TOPSIS:** normalização vetorial, matriz ponderada pelos pesos do AHP, soluções ideal (A+) e anti-ideal (A−) considerando critérios de benefício e de custo, distâncias d+ e d− e coeficiente CCi = d− / (d+ + d−). O ranking ordena os produtos pelo CCi.

## Estrutura de pastas

```
app/src/main/
├── assets/dados-categorias-ahp-topsis.json   # cópia local das categorias
├── java/br/ufu/techversus/
│   ├── MainActivity.kt, TechVersusApp.kt
│   ├── di/          # AppContainer (injeção de dependências manual)
│   ├── model/       # classes de dados (Category, Criterion, Product, resultados)
│   ├── engine/      # AhpEngine, TopsisEngine e SaatyScale
│   ├── data/        # repositório, Firestore, JSON local e DTOs
│   ├── viewmodel/   # DecisionViewModel e estados da interface
│   └── ui/          # tema, componentes, telas, navegação e previews
└── res/             # ícone, fontes, cores e textos
app/src/test/        # testes de unidade
firebase/firestore.rules
```

## Como executar

1. Clone o repositório:
   ```
   git clone https://github.com/camillyml/techversus-android.git
   ```
2. Abra a pasta no **Android Studio** (Narwhal 3 Feature Drop, 2025.1.3, ou mais recente). O Android Studio já traz o JDK 17 de que o projeto precisa.
3. Copie o arquivo `google-services.json` para a pasta `app/` (veja a seção Firebase). Esse arquivo não fica no GitHub.
4. Aguarde a sincronização do Gradle.
5. Execute a configuração `app` em um emulador ou dispositivo Android 8.0 ou mais recente.

Sem o `google-services.json` o app também compila e funciona: ele usa os dados do JSON local e mostra na tela de categorias de onde vieram os dados.

## Firebase

Projeto no Firebase: `techversus-c602a`, app Android `br.ufu.techversus`.

1. No [Console do Firebase](https://console.firebase.google.com/), abra o projeto e vá em **Configurações do projeto > Seus apps**. Baixe o `google-services.json` e coloque em `app/`.
2. Em **Firestore Database**, crie o banco (se ainda não existir).
3. Em **Firestore Database > Regras**, cole o conteúdo de [`firebase/firestore.rules`](firebase/firestore.rules) e publique.
4. Rode o app uma vez em modo de depuração (botão Run do Android Studio). Se a coleção `categories` estiver vazia, o app envia para lá os dados do JSON local.
5. Depois dessa carga, troque as regras de criação por `allow create: if false;` (está explicado no próprio arquivo) e publique de novo.

Estrutura dos dados no Firestore:

```
categories/{categoriaId}
  name, description, tag, icon, order
  criteria[]       # id, name, type (BENEFICIO ou CUSTO), unit, decimals, step, minValue, maxValue...
  pairwiseMatrix   # matriz AHP padrão, achatada em n·n números
  products/{produtoId}
    name, subtitle, model, manufacturer, summary, description, highlights, imageUrl, order
    values         # mapa idDoCritério → valor
```

Para mudar produtos ou valores, edite os documentos pelo console (ou o JSON local e repita a carga numa base vazia). Se o Firestore estiver fora do ar, vazio ou sem conexão, o app usa o JSON local.

## Testes

```
./gradlew testDebugUnitTest
```

Os testes conferem o AHP com a simulação do enunciado (pesos, λmax, IC, IR e RC), o TOPSIS com o exemplo do professor (ranking C, E, A, D, B), os valores do protótipo no Figma, a escala de Saaty, a leitura do JSON e do Firestore, o repositório com e sem Firebase e o ViewModel (bloqueio por RC > 0,10, validação de valores e ranking).

A cada envio para o GitHub, o GitHub Actions (`.github/workflows/android.yml`) roda os testes e gera o APK de depuração, que fica disponível para download na aba **Actions**. Esse APK é gerado sem o `google-services.json`, então usa os dados locais.

## Licenças

A fonte Inter é distribuída sob a SIL Open Font License 1.1 ([docs/licencas/Inter-OFL.txt](docs/licencas/Inter-OFL.txt)).

## Links

- [Protótipo no Figma](https://www.figma.com/proto/lBTkD2SWAPk0th9SYcuk7i/TechVersus?node-id=8-2&t=kF36UPte5T3dsfEp-1)
- [Relatório da Etapa 1](docs/Relatorio_Etapa1_TechVersus%20(1).pdf)

