# Neverland Overlay - Aplicativo Android

Este é um aplicativo Android desenvolvido em Kotlin com arquitetura MVVM e Jetpack Compose, projetado para fornecer um sistema de overlay flutuante interativo para o jogo "The Legend of Neverland".

## Funcionalidades

- **Overlay Flutuante**: Uma bolinha arrastável que permanece sobre outros aplicativos.
- **Painel Interativo**: Clique na bolinha para abrir um painel com abas (Geral, Funções, Configurações).
- **Cabala Infinita e Safiras**: Contadores persistentes para recursos do jogo.
- **Timer**: Temporizador configurável para eventos do jogo.
- **Eventos Simulados**: Registro de eventos com feedback visual.
- **Configurações**: Opções para notificações, modo discreto e ajuste de opacidade.
- **Persistência**: Todas as configurações e contadores são salvos localmente usando Jetpack DataStore.

## Requisitos

- Android 10 (API 29) ou superior.
- Permissão de "Sobrepor a outros aplicativos" (solicitada ao iniciar).

## Estrutura do Projeto

- `MainActivity`: Gerencia as permissões e inicia o serviço de overlay.
- `FloatingBubbleService`: O serviço que mantém a bolinha flutuante e o painel na tela.
- `OverlayViewModel`: Gerencia a lógica de negócios e o estado da interface do usuário.
- `OverlayRepository`: Lida com a persistência de dados usando DataStore.
- `FloatingPanelCompose`: Define a interface do usuário do painel usando Jetpack Compose.
- `ui.theme`: Contém as definições de cores, tipografia e tema (Dark Mode).

## Como Buildar

1. Abra o projeto no **Android Studio**.
2. Certifique-se de ter o SDK do Android 34 instalado.
3. Sincronize o projeto com os arquivos Gradle.
4. Execute o aplicativo em um dispositivo físico ou emulador com Android 10+.

## Instruções de Uso

1. Ao abrir o app, clique em **"Ativar Overlay"**.
2. Conceda a permissão de sobreposição se solicitado.
3. A bolinha flutuante aparecerá na tela. Você pode arrastá-la para qualquer lugar.
4. Clique na bolinha para abrir o painel de controle.
5. Use as abas para acessar diferentes funcionalidades.
6. O aplicativo funcionará em segundo plano enquanto você joga.

---
Desenvolvido por Manus AI.
