package br.com.gestrh.mobile.apresentacao

import br.com.gestrh.mobile.apresentacao.telas.TelaDetalhesDemanda
import br.com.gestrh.mobile.apresentacao.telas.TelaDemandasFuncionario
import br.com.gestrh.mobile.apresentacao.componentes.ExcluirRegistro
import androidx.activity.compose.BackHandler
import br.com.gestrh.mobile.apresentacao.navegacao.NavegacaoPrincipal
import br.com.gestrh.mobile.apresentacao.navegacao.SecaoPrincipal
import br.com.gestrh.mobile.apresentacao.telas.TelaConfiguracoes
import br.com.gestrh.mobile.dados.RepositorioFuncionarios
import br.com.gestrh.mobile.apresentacao.funcionarios.FuncionariosViewModel
import br.com.gestrh.mobile.apresentacao.telas.TelaFuncionarios
import br.com.gestrh.mobile.apresentacao.telas.TelaCadastroFuncionario
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import br.com.gestrh.mobile.apresentacao.edicao.EdicaoDemandaViewModel
import br.com.gestrh.mobile.apresentacao.telas.TelaEdicaoDemanda
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.gestrh.mobile.apresentacao.listagem.FiltroDemandas
import br.com.gestrh.mobile.apresentacao.listagem.lembrarDataAtual
import br.com.gestrh.mobile.apresentacao.listagem.ListaDemandasViewModel
import br.com.gestrh.mobile.R
import br.com.gestrh.mobile.apresentacao.cadastro.CadastroDemandaViewModel
import br.com.gestrh.mobile.apresentacao.telas.TelaCadastroDemanda
import br.com.gestrh.mobile.apresentacao.telas.TelaInicial
import br.com.gestrh.mobile.dados.RepositorioDemandas
import br.com.gestrh.mobile.dados.banco.BancoDeDados

@Composable
fun AplicativoGestRH(
    repositorio: RepositorioDemandas? = null,
    repositorioFuncionarios: RepositorioFuncionarios? = null
) {
    val contexto = LocalContext.current.applicationContext
    val fonteDados = remember(repositorio, contexto) {
        repositorio ?: RepositorioDemandas(BancoDeDados.obter(contexto).demandas())
    }
    val cadastro: CadastroDemandaViewModel = viewModel { CadastroDemandaViewModel(fonteDados) }
    val lista: ListaDemandasViewModel = viewModel { ListaDemandasViewModel(fonteDados) }
    val estadoLista by lista.estado.collectAsStateWithLifecycle()
    var busca by rememberSaveable { mutableStateOf("") }
    var filtro by rememberSaveable { mutableStateOf(FiltroDemandas.TODAS) }
    val hoje = lembrarDataAtual()
    LaunchedEffect(estadoLista.demandas, estadoLista.carregando, estadoLista.falhou, hoje) {
        if (!estadoLista.carregando && !estadoLista.falhou && !br.com.gestrh.mobile.lembretes.precisaLembrete(estadoLista.demandas, hoje))
            br.com.gestrh.mobile.lembretes.Lembretes.limparAviso(contexto)
    }
    var mostrandoCadastro by rememberSaveable { mutableStateOf(false) }

    val edicao: EdicaoDemandaViewModel = viewModel { EdicaoDemandaViewModel(fonteDados) }
    var demandaEmEdicao by rememberSaveable { mutableStateOf<Long?>(null) }
    val idEdicao = demandaEmEdicao
    var demandaDetalhada by rememberSaveable { mutableStateOf<Long?>(null) }

    var funcionarioConsultado by rememberSaveable { mutableStateOf<Long?>(null) }
    var secao by rememberSaveable { mutableStateOf(SecaoPrincipal.INICIO) }
    var cadastrandoFuncionario by rememberSaveable { mutableStateOf(false) }

    val fonteFuncionarios = remember(repositorioFuncionarios, contexto) {
        repositorioFuncionarios ?: RepositorioFuncionarios(BancoDeDados.obter(contexto).funcionarios())
    }
    val funcionarios: FuncionariosViewModel = viewModel { FuncionariosViewModel(fonteFuncionarios) }
    val estadoFuncionarios by funcionarios.estado.collectAsStateWithLifecycle()
    val exclusao: ExclusaoViewModel = viewModel { ExclusaoViewModel(fonteDados, fonteFuncionarios) }
    LaunchedEffect(exclusao.concluida) {
        exclusao.concluida?.let {
            demandaDetalhada = null
            demandaEmEdicao = null
            if (it == "funcionario") funcionarioConsultado = null
            exclusao.limpar()
        }
    }


    BackHandler(enabled = !mostrandoCadastro && funcionarioConsultado == null && demandaDetalhada == null && idEdicao == null && !cadastrandoFuncionario && secao != SecaoPrincipal.INICIO) {
        secao = SecaoPrincipal.INICIO
    }

    if (cadastrandoFuncionario) {
        TelaCadastroFuncionario(
            aoSalvar = funcionarios::salvar,
            aoVoltar = { cadastrandoFuncionario = false },
            salvando = funcionarios.salvando,
            salvo = funcionarios.salvo,
            falhou = funcionarios.falhaSalvamento
        )
    } else if (idEdicao != null) {
        LaunchedEffect(idEdicao) {
            if (edicao.demanda?.id != idEdicao && !edicao.carregando && !edicao.falhaConsulta) {
                edicao.carregar(idEdicao)
            }
        }
        key(idEdicao) {
            TelaEdicaoDemanda(edicao,
                rotuloRetorno = if (funcionarioConsultado != null) R.string.voltar_lista else if (secao == SecaoPrincipal.DEMANDAS) R.string.voltar_demandas else R.string.voltar_inicio,
                aoVoltar = { demandaEmEdicao = null; demandaDetalhada = null },
                aoTentarNovamente = { edicao.carregar(idEdicao) },
                funcionarios = estadoFuncionarios, aoRecarregarFuncionarios = funcionarios::carregar)
        }
    } else if (demandaDetalhada != null) {
        val demanda = estadoLista.demandas.firstOrNull { it.id == demandaDetalhada }
        TelaDetalhesDemanda(demanda, estadoFuncionarios.funcionarios.firstOrNull { it.id == demanda?.funcionarioId }?.nome,
            estadoLista.carregando, estadoLista.falhou, hoje,
            aoEditar = { demanda?.let { edicao.carregar(it.id); demandaEmEdicao = it.id } },
            aoVoltar = { if (!exclusao.executando) demandaDetalhada = null }, aoTentarNovamente = lista::carregar,
            exclusao = { nome -> ExcluirRegistro(nome, false, exclusao.executando, exclusao.erro,
                aoConfirmar = { demandaDetalhada?.let { exclusao.excluir(it, false) } }, aoLimpar = exclusao::limpar) })
    } else if (mostrandoCadastro) {
        TelaCadastroDemanda(
            aoSalvar = cadastro::salvar,
            rotuloRetorno = if (funcionarioConsultado != null) R.string.voltar_lista else if (secao == SecaoPrincipal.DEMANDAS) R.string.voltar_demandas else R.string.voltar_inicio,
            funcionarios = estadoFuncionarios,
            aoRecarregarFuncionarios = funcionarios::carregar,
            aoVoltar = { mostrandoCadastro = false },
            salvando = cadastro.salvando,
            salvo = cadastro.salvo,
            erroAoSalvar = if (cadastro.falhou) stringResource(R.string.falha_salvamento) else null
        )
    } else if (funcionarioConsultado != null) {
        TelaDemandasFuncionario(requireNotNull(funcionarioConsultado), estadoFuncionarios, estadoLista, hoje,
            aoAbrir = { demandaDetalhada = it }, aoVoltar = { funcionarioConsultado = null },
            aoRecarregar = { lista.carregar(); funcionarios.carregar() },
            exclusao = { nome -> ExcluirRegistro(nome, true, exclusao.executando, exclusao.erro,
                aoConfirmar = { funcionarioConsultado?.let { exclusao.excluir(it, true) } }, aoLimpar = exclusao::limpar) })
    } else {
        NavegacaoPrincipal(secao = secao, aoSelecionar = { secao = it }) {
            when (secao) {
                SecaoPrincipal.FUNCIONARIOS -> TelaFuncionarios(
                    estado = estadoFuncionarios,
                    aoAbrirFuncionario = { funcionarioConsultado = it },
                    aoNovoFuncionario = {
                        funcionarios.iniciarCadastro()
                        cadastrandoFuncionario = true
                    },
                    aoTentarNovamente = funcionarios::carregar,
                    aoVoltar = { secao = SecaoPrincipal.INICIO }
                )
                SecaoPrincipal.CONFIGURACOES -> TelaConfiguracoes()
                SecaoPrincipal.INICIO, SecaoPrincipal.DEMANDAS -> TelaInicial(
                    estado = estadoLista, funcionarios = estadoFuncionarios,
                    aoTentarNovamente = lista::carregar,
                    busca = busca, filtro = filtro, hoje = hoje,
                    aoBuscar = { busca = it }, aoFiltrar = { filtro = it },
                    exibirResumo = secao == SecaoPrincipal.INICIO,
                    exibirAtalhoFuncionarios = false,
                    aoEditarDemanda = { id ->
                        demandaDetalhada = id
                    },
                    aoNovaDemanda = {
                        cadastro.iniciarCadastro()
                        mostrandoCadastro = true
                    }
                )
            }
        }
    }
}
