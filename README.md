# Gêmeo Digital do Porto de Santos · APS

Primeira entrega do Módulo Marítimo / Lineup de Navios. Aplicativo Android em Kotlin, Jetpack Compose e Material 3, com arquitetura MVVM e repositório mock em memória. Não requer conta, servidor ou acesso à internet durante o uso.

## Tecnologias

- Kotlin e Jetpack Compose com Material Design 3.
- Arquitetura MVVM com estado reativo e State Hoisting.
- Android 9 ou superior: `minSdk 28`, `targetSdk 34` e `compileSdk 37`.
- Android Gradle Plugin 9.3.3, Gradle Wrapper 9.5 e Compose BOM 2026.02.01.
- JUnit 4 para testes das regras de negócio.
- Repositório local com dados mockados em memória, sem dependência de backend.

## Funcionalidades

- Drawer com Lineup, Berços, Cargas, Navios, Tábuas de maré, Atracações e Configurações.
- 60 berços em seis setores ilustrativos, 15 produtos, 20 navios com IMOs sintéticos e 120 atracações iniciais.
- Lineup com KPIs reativos, pesquisa por berço/setor/navio/carga, filtros por categoria e paginação de cinco berços (12 páginas sem filtros).
- Canvas de 30 dias com rolagem horizontal, curva de maré, colunas críticas sombreadas, cascos, casaria, mastros, carga e operação.
- Toque para editar; arraste o centro para mover e os 18 dp de cada extremidade para redimensionar. A rolagem também funciona fora dos cascos. Cada linha oferece botões de edição como alternativa acessível aos gestos.
- Formulário com seleção do navio, carga, berço, volume, dias e status; preenchimento dos valores padrão do catálogo e exclusão com confirmação.
- Catálogos pesquisáveis e listagem consolidada das atracações, atualizada pelo mesmo estado do ViewModel.
- Tábuas Novembro/2026, Junho/2026 e Setembro/2026, com 30 alturas diárias cada.

## Regras e escolhas

- **RN001:** os intervalos são semiabertos `[início, liberação)`. Uma liberação no dia 5 permite outra atracação começar no dia 5. A liberação 31 ocupa até o fim do dia 30. `Berth.hasOverlap` ignora somente o identificador da própria atracação em edição.
- **RN002:** nenhum dia ocupado pode ser de maré baixa crítica. Criação, edição, transferência, arraste e redimensionamento usam a mesma validação. Gestos rápidos também verificam as posições intermediárias para impedir saltos sobre bloqueios. Uma tentativa inválida mantém a última posição válida, encerra as alterações daquele gesto e informa o motivo por Snackbar. O formulário mantém o erro visível.
- A troca de tábua é atômica e recusada quando invalida atracações existentes. Ajuste ou remova essas atracações antes de trocar. As tábuas compartilham o planejamento em memória do horizonte didático de 30 dias.
- **RN004 / RN005:** Operando `#E74C3C`, Programado `#E67E22`, Confirmado `#2ECC71`, nas faixas dos cascos e na legenda textual.
- **RN008:** todas as alterações passam por `MainViewModel`; listas `SnapshotStateList` e propriedades `mutableStateOf` atualizam timeline, KPIs e atracações. Transferências entre berços usam uma única transação de snapshots.
- Validações adicionais: volume positivo e finito, limites dos dias, navio cadastrado, carga de categoria compatível e calado do navio dentro do limite do berço.
- A pesquisa no lineup seleciona os berços que correspondem ao texto, incluindo suas atracações; os KPIs contabilizam as atracações dos berços encontrados.

## Organização

`data/model` contém entidades e validação; `data/local/SantosPortDefaultData.kt` gera o cenário; `ui/viewmodel/MainViewModel.kt` concentra estado e mutações; `ui/screens` contém telas declarativas e o Canvas; `ui/navigation` implementa o drawer; `ui/theme` centraliza o tema.

Os testes em `app/src/test` verificam intervalos adjacentes, sobreposição, maré crítica, limites, calado, volume inválido, integridade dos mocks, criação/edição/exclusão, transferência atômica, arraste/redimensionamento, troca de tábua e paginação/filtros.

## Limites desta entrega

Dados inteiramente sintéticos, sem valor para navegação ou operação portuária. Não há previsão oficial de maré, telemetria, backend ou persistência. O ViewModel preserva o estado durante rotação; encerrar o processo restaura o mock inicial. O desempenho de 60 FPS deve ser medido em dispositivo; a timeline limita a composição a cinco berços por página e usa listas lazy.

## Validação realizada

Em 16/11/2026, com Windows e JBR 25, o comando `assembleDebug testDebugUnitTest lintDebug` terminou com **BUILD SUCCESSFUL**:

- APK debug gerado.
- 16 testes aprovados, sem falhas ou erros.
- Lint sem erros; cinco avisos (target 34 exigido pelo enunciado, versões mais recentes de Gradle/Compose disponíveis, regras de backup e ícone padrão) e uma sugestão de otimização de estado inteiro.

Não foi realizada execução em dispositivo/emulador nem medição de FPS. A validação visual e dos gestos em hardware continua sendo uma etapa recomendada antes da apresentação.
