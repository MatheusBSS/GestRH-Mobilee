# Interface da Sprint 04

A primeira etapa prepara o tema e a navegação. A identidade mantém o azul-petróleo do GestRH, com superfícies claras, texto escuro e formas arredondadas. Os componentes seguem Material 3 e os tamanhos de texto acompanham a configuração de fonte do Android.

## Organização das telas

| Área | Conteúdo nesta etapa | Evolução seguinte |
| --- | --- | --- |
| Início | Resumo e consulta existentes, com acesso ao cadastro | Renovar o painel e apresentar próximos prazos |
| Demandas | Consulta com busca, filtros e edição existentes | Renovar os cards e acrescentar detalhes |
| Funcionários | Cadastro e consulta existentes | Renovar a apresentação e acrescentar demandas por funcionário |
| Configurações | Informações sobre armazenamento local | Acrescentar controles de lembretes e backup quando implementados |

A barra inferior identifica cada área por ícone e texto. A seleção, a busca e o filtro são preservados na restauração de estado. O botão Voltar retorna ao Início a partir das outras áreas. Formulários e edição ocupam a tela inteira; ao cancelar, o aplicativo retorna à área de origem. Não há atalhos para recursos ainda indisponíveis.

## Componentes compartilhados

- TemaGestRH concentra cores, tipografia e formatos.
- CabecalhoTela organiza título e descrição.
- BotaoPrincipal padroniza a ação principal, com altura mínima de 52 dp.
- NavegacaoPrincipal organiza os destinos e respeita o espaço da barra de sistema.

## Verificação

Os testes NavegacaoPrincipalTest verificam troca de áreas, preservação de busca e filtro, restauração da seleção e retorno dos formulários. FluxoFuncionariosTest usa o destino da barra para abrir funcionários. A compilação dos testes não substitui sua execução no Android.

Não há alteração no banco, nos dados existentes, nas permissões ou na versão publicada nesta etapa.

## Etapas 2 e 3

O painel apresenta indicadores em cartões, o próximo prazo de uma atividade ainda em aberto e uma consulta com quantidade de resultados. Os cartões de demanda destacam título, situação e vencimento; observações longas aparecem resumidas na lista e continuam completas na edição.

Os formulários de cadastro e edição compartilham as seções Dados da atividade, Prazo e acompanhamento e Vínculo com funcionário. As situações se organizam em linhas conforme a largura disponível. As mensagens de sucesso e erro têm destaque e anúncio para leitores de tela. O teclado fecha ao salvar e ao abrir o calendário.

Funcionários passa a usar o cabeçalho e a ação principal padronizados, cartões com inicial do nome e orientação quando a lista está vazia. O retorno após salvar uma demanda identifica a área de origem.

As mudanças preservam os requisitos de campos obrigatórios, associação opcional, cancelamento e armazenamento local. As verificações Android incluem cadastro, edição, situação, associação e cancelamento, além da navegação.

## Etapas 4, 5 e 6

Ao tocar em uma demanda, a tela de detalhes apresenta título, prazo, situação, prioridade, funcionário e observação completa, com uma ação para editar. A lista continua resumida.

A prioridade pode ser baixa, média ou alta, no cadastro e na edição. A versão 4 do banco adiciona esse campo e atribui Média aos registros existentes, preservando os demais dados. A ordenação por prazo continua a mesma.

Ao tocar em um funcionário, uma consulta mostra somente as demandas vinculadas ao seu identificador. A tela informa quando não há vínculos. Abrir detalhes e editar a partir dessa consulta preserva o retorno à lista da pessoa.

## Etapas 7, 8 e 9

A exclusão é solicitada nos detalhes da demanda ou na consulta de um funcionário. A confirmação identifica o registro e permite cancelar. Excluir um funcionário preserva as demandas e remove somente o vínculo. A interface bloqueia confirmações repetidas durante a operação e oferece nova tentativa em caso de falha.

Os lembretes ficam desativados inicialmente. Em Configurações, a pessoa pode ativá-los e conceder a permissão de notificações no Android. O WorkManager verifica periodicamente atividades não concluídas com prazo até amanhã, incluindo vencidas. É enviado no máximo um aviso por dia, sem horário exato: o Android pode adiar a execução por economia de bateria. Desativar cancela o trabalho e o aviso. As notificações não mostram nomes, títulos ou observações.

O backup é um arquivo JSON escolhido pelo seletor de arquivos do Android. Inclui versão do formato, versão do banco, data de exportação, identificadores, funcionários, demandas, prazos, situações, prioridades e vínculos. A leitura usa uma transação para produzir uma cópia consistente. A exportação não remove nem altera dados. O arquivo não é criptografado e deve ser guardado em local protegido. Não há envio automático nem permissão ampla de armazenamento. A restauração foi adicionada na etapa 10, descrita abaixo.


## Etapas 10, 11 e 12

Em Configurações, a restauração permite selecionar um JSON exportado pelo aplicativo e conferir data e quantidades. A confirmação informa que todos os registros atuais serão substituídos. Cancelar preserva os dados; confirmar executa a operação em uma única transação, incluindo funcionários e demandas vinculadas. Uma falha desfaz toda a operação. A interface informa sucesso ou falha sem declarar conclusão antes do término.

A leitura aceita o formato 1 e banco 4, verifica identificadores únicos e positivos, vínculos existentes, datas, situações e prioridades. Arquivos maiores que 10 MB ou inválidos são recusados antes de modificar o banco. O arquivo vazio é permitido, com o mesmo aviso explícito de substituição. As preferências de lembretes permanecem no aparelho.

A revisão final adicionou testes de restauração e condicionou a publicação à aprovação dos testes unitários, lint e suíte Android em emulador API 35. O roteiro de avaliação manual está em Testes-Sprint-04.md. A avaliação pela parceira não foi realizada e permanece como pendência de validação externa.

A versão 0.4.0 é distribuída como APK de entrega acadêmica com assinatura de depuração. O README apresenta instalação, cuidados com atualizações, backup e limitações. A assinatura permanente para distribuição de uso real ainda não está configurada.

## Ícone do aplicativo — versão 0.4.1

O ícone reúne uma prancheta, uma pessoa e uma marca de conclusão, representando a organização das demandas de RH. Usa azul-petróleo, branco e verde. Está configurado no manifesto como ícone normal e redondo. O Android aplica a máscara escolhida pelo aparelho; a composição tem margem para evitar cortes. No Android 13 ou superior há uma variante monocromática vetorial para os ícones temáticos, quando habilitados pelo usuário.

A arte principal foi gerada para o projeto e está em `app/src/main/res/drawable-nodpi/icone_gestrh.png`. Os recursos adaptáveis e monocromáticos ficam nas pastas `mipmap-anydpi-v26`, `mipmap-anydpi-v33` e `drawable`.
