# JW OS

Prévia local do texto diário para Android 8 ou superior. O app JW OS Teste usa somente a permissão de internet. O launcher padrão permanece ativo.

## Estrutura

| Pasta | Conteúdo |
| --- | --- |
| `app/` | Aplicativo Android, telas e manifesto |
| `modules/daily-text/` | Serviço Java de texto diário, consulta pela linha de comando e testes |
| `scripts/` | Automação em PowerShell |
| `config/` | Exemplos de configuração local |
| `gradle/wrapper/` | Arquivos que executam a versão de Gradle do projeto |

O arquivo `settings.gradle` registra os módulos. O Gradle gera as pastas `build/` e `.gradle/` localmente.

## Uso

Abra o app, informe o código de idioma do JW.org e toque em **Consultar**. O código inicial é `T` para português do Brasil. `LSB` seleciona a edição de Libras e mostra o texto disponível nessa edição. O app guarda o último código consultado com sucesso.

A data vem do relógio local. O serviço segue o link do JW.org, verifica o idioma e seleciona o bloco da data solicitada. A leitura fica em memória enquanto a instância do serviço estiver ativa. Alterações na estrutura do site podem interromper a consulta. Não há tarefa em segundo plano nem cache persistente.

## Scripts PowerShell

Use JDK 17 ou superior compatível com o Gradle 9.5, Android SDK 35, Build Tools 36.0.0 e adb no PATH. Configure `ANDROID_HOME` ou copie `config/local.properties.sample` para `local.properties` na raiz e ajuste `sdk.dir`. Execute os scripts na raiz do projeto.

```powershell
.\scripts\consultar.ps1 -Idioma T
.\scripts\consultar.ps1 -Idioma LSB
.\scripts\testar.ps1
.\scripts\instalar.ps1
```

O script consultar executa uma consulta real no computador. O script testar executa testes com HTML sintético e compila a prévia. O script instalar também executa testar, instala ou atualiza a prévia e abre o app em um aparelho autorizado por ADB. Ele usa `adb install -r` para preservar os dados de `org.jwos.preview`. Se o Android recusar a atualização, o script para sem desinstalar o app.

## Escopo

Protótipo de uso local e independente. Os [termos do JW.org](https://www.jw.org/pt/termos-de-uso/) restringem a distribuição de ferramentas de extração e a reprodução de conteúdo em aplicativos. Antes de distribuir, obtenha autorização ou use apenas links para a leitura oficial.
