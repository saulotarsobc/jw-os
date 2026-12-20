# JW OS

Launcher independente para Android 8 ou superior, com texto diário, atalhos para o JW Library e Modo Reunião. É possível abrir o JW OS como aplicativo antes de escolhê-lo como tela inicial.

## Tela inicial

|                                           Não Perturbe desativado                                            |                                                      Não Perturbe ativado                                                       |
| :----------------------------------------------------------------------------------------------------------: | :-----------------------------------------------------------------------------------------------------------------------------: |
| <img src="images/home.png" alt="JW OS com a barra de status visível e o Modo Reunião desligado" width="320"> | <img src="images/home-nao-perturbe.png" alt="JW OS com a barra de status oculta e o horário de término da reunião" width="320"> |

## Estrutura

| Pasta                 | Conteúdo                                                                |
| --------------------- | ----------------------------------------------------------------------- |
| `app/`                | Aplicativo Android, telas e manifesto                                   |
| `modules/daily-text/` | Serviço Kotlin de texto diário, consulta pela linha de comando e testes |
| `images/`             | Papel de parede padrão e imagens da tela inicial                        |
| `scripts/`            | Automação em PowerShell                                                 |
| `config/`             | Exemplos de configuração local                                          |
| `gradle/wrapper/`     | Arquivos que executam a versão de Gradle do projeto                     |

O arquivo `settings.gradle.kts` registra os módulos. O Gradle gera as pastas `build/` e `.gradle/` localmente e empacota `images/papel-de-parede-padrao.png` como recurso Android.

## Uso

Em **Ajustes → Escolher tela inicial**, escolha o JW OS ou volte ao launcher anterior. Para abrir a lista de aplicativos, toque na seta inferior ou deslize para cima quando a tela estiver sem rolagem.

Toque no versículo para ver o texto completo e o comentário. A tela inicial exibe até quatro linhas do versículo. Toque na referência abaixo dele para abrir a leitura no JW Library.

Em **Ajustes → Idioma do texto diário**, pesquise pelo nome ou código e toque no idioma desejado. A busca aceita nomes sem acento, como `portugues`, e códigos como `LSB` (Libras). O idioma atual aparece marcado no topo da lista. O padrão é português do Brasil (`T`).

A lista funciona offline. Para trocar de idioma, o JW OS precisa consultar a leitura do dia pela internet. Ele só salva a escolha depois de confirmar o idioma e a data local. Se a consulta falhar, a leitura anterior é mantida. Mudanças no HTML do site podem interromper a consulta.

A engrenagem no canto superior esquerdo abre os ajustes. Os três atalhos inferiores seguem a ordem da barra do JW Library.

- **Início** abre o JW Library e indica qual aba tocar. O aplicativo pode retomar a última tela aberta.
- **Bíblia** e **Reuniões** abrem a lista de livros da Bíblia de Estudo e a programação da semana em português do Brasil. O JW Library pode manter a aba Início selecionada ao exibir esses conteúdos.

### Modo Reunião

O sino no canto superior direito controla o **Modo Reunião**. Quando o modo está ativo, o sino aparece riscado e mostra o horário de término ao lado, se houver.

Quando o Não Perturbe está ativo, o JW OS oculta a barra de status na tela inicial. Deslize da borda superior para baixo para vê-la temporariamente. A navegação inferior continua disponível. A barra volta ao desativar o Não Perturbe. Se houver outro modo mantendo o silêncio, ela continua oculta.

Ao iniciar uma reunião no Android 15 ou superior, o JW OS também solicita ao sistema que oculte os ícones das notificações silenciadas pela regra de Reunião. Cada aplicativo, inclusive o JW Library, controla a visibilidade da própria barra de status.

No Android 15 ou superior, toque no sino e autorize o acesso ao Não Perturbe nos ajustes do sistema. Volte à tela inicial, toque novamente e escolha a duração. O JW OS usa uma regra própria com exceções de prioridade. Confira as exceções no Android antes de depender do silêncio. Toque no controle ativo para encerrar antes da hora. O Android pode atrasar o alarme de encerramento em segundo plano. Em versões anteriores ao Android 15, o controle abre os ajustes do sistema.

## Scripts PowerShell

Use JDK 17 ou superior compatível com o Gradle 9.5, Android SDK 35, Build Tools 36.0.0 e adb no PATH. Configure `ANDROID_HOME` ou copie `config/local.properties.sample` para `local.properties` na raiz e ajuste `sdk.dir`. Execute os scripts na raiz do projeto.

```powershell
.\scripts\consultar.ps1 -Idioma T
.\scripts\consultar.ps1 -Idioma LSB
.\scripts\testar.ps1
.\scripts\instalar.ps1
```

O script consultar executa uma consulta real no computador. O script testar executa os testes do serviço, dos atalhos e da busca de idiomas e compila o APK. O script instalar também executa testar, instala ou atualiza o JW OS e verifica se o processo está em execução logo após a abertura em um aparelho autorizado por ADB. Ele usa `adb install -r` para preservar os dados de `org.jwos.preview`. Se o Android recusar a atualização, o script para sem desinstalar o app.

Para atualizar a lista de idiomas, execute `.\scripts\atualizar-idiomas.ps1` e gere um novo APK. O script consulta o catálogo de _Examine as Escrituras Diariamente_ do ano atual no JW.org e grava os nomes e códigos em `app/src/main/res/raw/idiomas.tsv`. Use `-Ano 2026` para escolher uma edição específica.

### Atualizar as capturas

Após alterar a tela inicial, conecte um aparelho Android 15 ou superior desbloqueado, com acesso ao Não Perturbe concedido ao JW OS. Execute na raiz do repositório.

```powershell
.\scripts\instalar.ps1 -CapturarHome
```

Para repetir apenas as capturas com o APK de desenvolvimento já instalado, use `.\scripts\capturar-home.ps1`. A automação alterna a regra do JW OS por sete segundos. Se o modo estava ativo, notificações podem tocar nesse intervalo. Escolha um momento adequado e deixe o aparelho livre até o fim.

O script verifica o foco da janela, a barra de status e o retorno ao modo inicial antes de substituir os dois PNGs. Confira se as imagens mostram a leitura carregada e se não há dados privados antes de publicá-las.

## Escopo

Protótipo de uso local e independente. Os [termos do JW.org](https://www.jw.org/pt/termos-de-uso/) restringem a distribuição de ferramentas de extração e a reprodução de conteúdo em aplicativos. Antes de distribuir, obtenha autorização ou use apenas links para a leitura oficial.
