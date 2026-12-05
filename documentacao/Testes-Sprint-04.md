# Verificação final da Sprint 04

## Testes técnicos

A publicação do APK 0.4.0 depende da aprovação de compilação, testes unitários, Android Lint e suíte instrumentada completa em emulador Android API 35. Cada execução registra o commit e produz artefatos no GitHub Actions. Os testes usam dados fictícios e bancos de teste.

Além da cobertura dos ciclos anteriores, a etapa final verifica restauração completa, preservação de vínculos e prioridades, novos IDs após importação, cancelamento, backup vazio, rejeição de arquivos inválidos, limite de 10 MB, UTF-8 inválido, falha durante a gravação com rollback e persistência após reabertura. O teste de interface verifica a confirmação de substituição e o resultado visível. A interação com diferentes provedores do seletor de arquivos deve ser conferida no aparelho real.

## Conferência no celular e com a parceira

Situação: pendente para esta versão. Não atribuir aprovação da parceira nem reaproveitar como prova os testes de versões anteriores. Registrar data, modelo, Android, versão do APK e observações ao executar.

| Procedimento | Resultado esperado |
| --- | --- |
| Instalar o APK e abrir as quatro áreas | Início, Demandas, Funcionários e Configurações acessíveis. |
| Cadastrar com campos obrigatórios vazios e depois preenchidos | Erros claros; gravação somente com dados válidos. |
| Alterar título, prazo, situação, prioridade e funcionário | Detalhes e listagem refletem as alterações. |
| Buscar, filtrar e abrir demandas de um funcionário | Resultados coerentes e retorno à consulta. |
| Cancelar exclusão e depois confirmar com dados fictícios | Cancelamento preserva; confirmação remove apenas o registro indicado. |
| Excluir funcionário vinculado | Demandas mantidas sem vínculo. |
| Exportar pelo seletor do aparelho | JSON acessível no local escolhido, com conteúdo esperado. |
| Criar uma demanda extra, selecionar backup e cancelar | Nenhum registro alterado. |
| Restaurar o backup e reabrir o aplicativo | Conteúdo da cópia recuperado; registro extra removido após confirmação. |
| Selecionar arquivo inválido | Mensagem de erro; dados anteriores preservados. |
| Ativar/desativar notificações | Permissão solicitada quando necessária; opção respeitada. |
| Usar fonte ampliada e orientação diferente | Conteúdo legível, controles acessíveis e campos preservados. |
| Pedir à parceira que organize uma demanda fictícia | Registrar sua avaliação, dificuldades e ajustes solicitados. |

## Limites da entrega

O APK é assinado para depuração e pode não atualizar uma instalação anterior. Não desinstalar versões com dados importantes sem uma cópia conferida. O JSON não é criptografado. Os lembretes não têm horário exato e dependem do agendamento do Android. Os testes automatizados não substituem a avaliação profissional nem o teste desta versão no aparelho real.
