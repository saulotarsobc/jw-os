# JW OS

Launcher independente para Android 8 ou superior, com texto diário, atalhos para o JW Library e Modo Reunião. É possível abrir o JW OS como aplicativo antes de escolhê-lo como tela inicial.

## Estrutura

| Pasta | Conteúdo |
| --- | --- |
| `app/` | Aplicativo Android, telas e manifesto |
| `modules/daily-text/` | Serviço Kotlin de texto diário, consulta pela linha de comando e testes |
| `images/` | Referência da tela inicial e papel de parede padrão |
| `scripts/` | Automação em PowerShell |
| `config/` | Exemplos de configuração local |
| `gradle/wrapper/` | Arquivos que executam a versão de Gradle do projeto |

O arquivo `settings.gradle.kts` registra os módulos. O Gradle gera as pastas `build/` e `.gradle/` localmente e empacota `images/papel-de-parede-padrao.png` como recurso Android.

## Uso

Em **Ajustes → Escolher tela inicial**, escolha o JW OS ou volte ao launcher anterior. Para abrir a lista de aplicativos, toque na seta inferior ou deslize para cima quando a tela estiver sem rolagem.

Toque no cartão para ver o comentário ou em **Ler no JW Library** para abrir a leitura no app oficial. Em **Ajustes → Idioma do texto diário**, informe o código do JW.org e toque em **Consultar**. O código inicial é `T` para português do Brasil. `LSB` seleciona a edição de Libras. O serviço confere o idioma e a data local antes de guardar a última leitura no aparelho. Mudanças no HTML do site podem interromper a consulta.

Os atalhos **Bíblia** e **Reuniões** abrem a lista de livros da Bíblia de Estudo e a programação da semana em português do Brasil. O JW Library pode manter a aba Início selecionada ao exibir esses conteúdos.

### Modo Reunião

Quando o Não Perturbe está ativo, o JW OS oculta a barra de status na tela inicial. Deslize da borda superior para baixo para vê-la temporariamente. A navegação inferior continua disponível. A barra volta ao desativar o Não Perturbe. Se houver outro modo mantendo o silêncio, ela continua oculta.

Ao iniciar uma reunião no Android 15 ou superior, o JW OS também solicita ao sistema que oculte os ícones das notificações silenciadas pela regra de Reunião. Cada aplicativo, inclusive o JW Library, controla a visibilidade da própria barra de status.

No Android 15 ou superior, toque em **Modo Reunião** e autorize o acesso ao Não Perturbe nos ajustes do sistema. Volte à tela inicial, toque novamente e escolha a duração. O JW OS usa uma regra própria com exceções de prioridade. Confira as exceções no Android antes de depender do silêncio. Toque no controle ativo para encerrar antes da hora. O Android pode atrasar o alarme de encerramento em segundo plano. Em versões anteriores ao Android 15, o controle abre os ajustes do sistema.

## Scripts PowerShell

Use JDK 17 ou superior compatível com o Gradle 9.5, Android SDK 35, Build Tools 36.0.0 e adb no PATH. Configure `ANDROID_HOME` ou copie `config/local.properties.sample` para `local.properties` na raiz e ajuste `sdk.dir`. Execute os scripts na raiz do projeto.

```powershell
.\scripts\consultar.ps1 -Idioma T
.\scripts\consultar.ps1 -Idioma LSB
.\scripts\testar.ps1
.\scripts\instalar.ps1
```

O script consultar executa uma consulta real no computador. O script testar executa os testes do serviço e dos atalhos e compila o APK. O script instalar também executa testar, instala ou atualiza o JW OS e verifica se o processo está em execução logo após a abertura em um aparelho autorizado por ADB. Ele usa `adb install -r` para preservar os dados de `org.jwos.preview`. Se o Android recusar a atualização, o script para sem desinstalar o app.

## Escopo

Protótipo de uso local e independente. Os [termos do JW.org](https://www.jw.org/pt/termos-de-uso/) restringem a distribuição de ferramentas de extração e a reprodução de conteúdo em aplicativos. Antes de distribuir, obtenha autorização ou use apenas links para a leitura oficial.
