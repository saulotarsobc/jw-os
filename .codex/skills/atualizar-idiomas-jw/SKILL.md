---
name: atualizar-idiomas-jw
description: "Consulta os idiomas de Examine as Escrituras Diariamente no JW.org, compara com o catálogo do JW OS e atualiza o seletor Android. Use para verificar novos idiomas, incorporar códigos ou renovar a lista anual do texto diário. A troca do idioma pessoal fica em Ajustes."
---

# Atualizar idiomas do texto diário

Execute os comandos em PowerShell na raiz do JW OS. Use o ano local atual por padrão. Para outra edição, passe o mesmo `-Ano AAAA` em todas as chamadas de `atualizar-idiomas.ps1`.

## Consultar e comparar

1. Confira se há edições locais em `app/src/main/res/raw/idiomas.tsv` que precisam ser preservadas. Execute `.\scripts\atualizar-idiomas.ps1 -SomenteVerificar`.
2. Leia o resultado por código. `+` indica inclusão, `~` indica mudança de nome e `-` indica ausência na edição consultada. Se o pedido for só de consulta ou se não houver diferenças, informe o ano, o total e o resultado sem regravar o arquivo.
3. Investigue perdas inesperadas antes de aplicar. Se a resposta vier incompleta, preserve a lista local. Ao preparar uma edição futura, verifique se os idiomas da edição atual ainda precisam estar disponíveis.

## Incorporar ao app

- Execute `.\scripts\atualizar-idiomas.ps1` para gerar o TSV. Confira as mudanças e repita a consulta com `-SomenteVerificar` para confirmar que o recurso corresponde ao catálogo.
- O Android já usa `R.raw.idiomas` em `MainActivity.kt`. `LanguageCatalog.kt` carrega as linhas em UTF-8 com código e nome separados por tabulação. `LanguagePicker.kt` exibe os resultados. Novos idiomas entram pelo TSV, sem duplicar a lista em Kotlin ou alterar a preferência salva do usuário.
- Execute `.\scripts\testar.ps1` para validar a busca e compilar o APK. Se a instalação no celular fizer parte do pedido, `.\scripts\instalar.ps1` já inclui esses testes. Confira o novo idioma em **Ajustes → Idioma do texto diário** pelo nome e pelo código. Uma atualização apenas do catálogo mantém a aparência da tela inicial.
- Para conferir uma leitura real de um novo código do ano vigente, use `.\scripts\consultar.ps1 -Idioma CODIGO`. Esse comando consulta a data de hoje. Diferencie disponibilidade no catálogo de leitura confirmada. Informe os códigos alterados, o total e as verificações realizadas.

## Se a fonte mudar

O script consulta `GETPUBMEDIALINKS` em `b.jw-cdn.org/apis/pub-media/` para a publicação anual `esAA`, formato `JWPUB`, com `alllangs=1` e nomes em português (`txtCMSLang=T`). Use as chaves de `languages` como códigos `wtlocale` e o campo `name` como nome. Por exemplo, português do Brasil usa `T` e Libras usa `LSB`. O catálogo geral do site inclui idiomas sem texto diário. Se o serviço mudar, localize a fonte da edição anual no JW.org, confirme o mapeamento e ajuste o script compartilhado em `scripts/`.
