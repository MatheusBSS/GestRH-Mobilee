# GestRH Mobile

Aplicativo Android para organizar as demandas de uma profissional que atua no RH da Câmara Municipal de Ceres. Permite acompanhar tarefas, prazos e situações de atividades como férias, folha de pagamento e décimo terceiro. Os cálculos da folha continuam fora do aplicativo.

Projeto da disciplina **Programação Mobile Aplicada**, do curso de Análise e Desenvolvimento de Sistemas da **UniEVANGÉLICA**, semestre 2026/2.

## Baixar o aplicativo

A entrega da **Sprint 04 é a versão 0.4.0**, compatível com Android 8.0 ou superior.

**[Abrir downloads do GestRH Mobile](https://github.com/MatheusBSS/GestRH-Mobilee/releases)**

1. Abra a versão com o título **GestRH Mobile 0.4.0 — Entrega da Sprint 04**.
2. Em **Assets**, baixe **GestRH-Mobile-0.4.0.apk**. Os arquivos “Source code” são o código-fonte, não o instalador.
3. Abra o APK no celular. Se solicitado, permita a instalação pelo navegador ou gerenciador utilizado.
4. Toque em **Instalar** e depois em **Abrir**. Não é necessário Android Studio.

A publicação ocorre automaticamente depois do merge na `main`, quando compilação, testes unitários, Android Lint e testes Android no emulador forem aprovados. O arquivo `SHA256SUMS.txt`, disponível junto do APK, contém seu resumo de integridade.

### Cuidados ao atualizar

Esta é uma entrega acadêmica com **assinatura de depuração**, para avaliação com dados fictícios. A assinatura é gerada pelo executor e pode ser diferente daquela usada na versão já instalada. Uma assinatura permanente ainda é necessária para distribuição de uso real.

Se houver conflito de assinatura, **não desinstale uma versão com dados importantes**: isso apaga o banco local. Se a instalação atual permite exportação, salve e confira seu backup antes da troca. Se ela não permite, mantenha-a e teste a nova versão em outro aparelho ou emulador. Não há envio automático nem recuperação dos registros pela internet.

## O que o aplicativo oferece

- Cadastro e edição de demandas, com título, prazo, observação, situação e prioridade.
- Consulta, busca por título sem diferenciar acentos ou maiúsculas e filtros por situação ou atraso.
- Resumo geral e ordenação por prazo. Uma demanda vencida tem prazo anterior ao dia atual e ainda não foi concluída.
- Cadastro de funcionários e associação opcional às demandas, com consulta das atividades de cada pessoa.
- Detalhes completos e exclusão mediante confirmação. Excluir um funcionário mantém suas demandas, retirando somente o vínculo.
- Lembretes opcionais para atividades não concluídas vencidas ou com prazo até amanhã.
- Exportação e restauração de uma cópia local em JSON.

Os dados ficam no armazenamento interno do aparelho, usando Room. O aplicativo não calcula salários e não depende de servidor para funcionar. O bloqueio de tela do aparelho continua sendo importante para proteger o acesso.

## Backup e restauração

Em **Configurações → Exportar backup**, escolha onde salvar o arquivo. A cópia inclui funcionários, demandas, identificadores, prazos, situações, prioridades e vínculos. O arquivo contém nomes e observações **sem criptografia**, portanto deve ser guardado em local protegido.

Em **Configurações → Restaurar backup**, selecione um JSON gerado pelo GestRH. Antes de confirmar, confira a data e as quantidades exibidas. **A restauração substitui todos os registros do aparelho**, inclusive quando o backup está vazio; não combina duas bases. Exporte os dados atuais se precisar preservá-los.

Arquivos incompatíveis, incompletos, com vínculos inválidos ou maiores que 10 MB são recusados. O formato aceito nesta versão é 1, banco 4. A gravação ocorre em uma única transação: se falhar, os registros anteriores são preservados. A cópia não inclui preferências de notificação.

## Lembretes

Os lembretes começam desativados. Ative-os em Configurações e autorize notificações no Android, quando solicitado. A verificação é periódica, com no máximo um aviso por dia, e pode ser adiada pela economia de bateria. Não há alarme em horário exato. As notificações não mostram nomes, títulos ou observações das demandas.

## Verificações e avaliação

A publicação exige os testes definidos no [GitHub Actions](https://github.com/MatheusBSS/GestRH-Mobilee/actions): compilação, regras unitárias, Android Lint e suíte completa em emulador API 35. Os relatórios e as capturas produzidas pelos testes ficam nos artefatos da execução.

Os testes cobrem cadastro, consulta, edição, persistência, migrações, prioridades, vínculos, exclusão, navegação, notificações e backup. A restauração tem cenários de confirmação, cancelamento, arquivo vazio, dados inválidos, limite de tamanho, falha durante gravação e reabertura do banco.

**A avaliação da versão 0.4.0 pela parceira e sua execução no celular real continuam pendentes.** A aprovação relatada para a versão 0.2.0 em 25/10/2026 não é tratada como aprovação desta versão. Consulte o [roteiro final](documentacao/Testes-Sprint-04.md).

## Abrir e executar o projeto

1. No Android Studio, use **Get from VCS / Clone Repository** com `https://github.com/MatheusBSS/GestRH-Mobilee.git`.
2. Selecione `main` e abra a pasta que contém `settings.gradle.kts`.
3. Instale Android SDK Platform 35 e Build-Tools 35.0.0 e selecione JDK 17 para o Gradle.
4. Aguarde a sincronização e execute em um emulador ou aparelho Android.

A base usa Kotlin 2.1.20, Compose BOM 2025.04.01, Room 2.7.2, AGP 8.9.2 e Gradle 8.11.1. Use Android Studio compatível com AGP 8.9. A primeira compilação precisa de internet para baixar as dependências.

No terminal, execute `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`. No Windows, use `gradlew.bat`. Com um dispositivo conectado, execute `:app:connectedDebugAndroidTest`. O APK local é gerado em `app/build/outputs/apk/debug/app-debug.apk`.

## Organização do código

Dentro de `app/src/main/java/br/com/gestrh/mobile/`:

| Pasta ou arquivo | Finalidade |
| --- | --- |
| `AtividadePrincipal.kt` | Abre o aplicativo e retoma o agendamento dos lembretes ativos. |
| `apresentacao/` | Telas Compose, navegação, tema e ViewModels. |
| `dados/modelos/` | Demandas, funcionários, situações e prioridades. |
| `dados/banco/` | Room, consultas, conversores e migrações do banco. |
| `dados/RepositorioDemandas.kt` | Cadastro, edição e exclusão de demandas. |
| `backup/` | Exportação, validação e restauração de JSON. |
| `lembretes/` | Verificação periódica de prazos e notificações. |

Os textos ficam em `app/src/main/res/values/strings.xml`. Os testes estão em `app/src/test/` e `app/src/androidTest/`. As estruturas de banco exportadas pelo Room ficam em `app/schemas/`. Não há migração destrutiva configurada.

## Histórico do projeto

Os documentos das sprints anteriores foram preservados como registros de cada etapa. Eventuais pendências descritas neles devem ser interpretadas na data daquele ciclo, e não como o estado atual da versão 0.4.0.

- [Sprint 01](documentacao/Sprint-01.md) e [seu roteiro de testes](documentacao/Testes-Sprint-01.md).
- [Roteiro da Sprint 03](documentacao/Testes-Sprint-03.md).
- [Interface e evolução da Sprint 04](documentacao/Interface-Sprint-04.md).
- [APK histórico da Sprint 02](https://github.com/MatheusBSS/GestRH-Mobilee/releases/tag/v0.2.0-teste.4).

O repositório é público para consulta da professora. Use somente dados fictícios nos exemplos e nas capturas. Não envie informações reais de funcionários, senhas, chaves de assinatura ou configurações particulares do computador. Matheus é responsável pela implementação e pela organização dos commits.
