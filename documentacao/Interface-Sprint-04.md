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
