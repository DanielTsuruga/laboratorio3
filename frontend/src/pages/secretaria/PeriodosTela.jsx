import { useEffect, useState } from 'react'
import CrudTela from './CrudTela.jsx'
import { periodosApi, semestresApi, mensagemErro } from '../../api/secretaria.js'

// Converte Date/ISO -> valor aceito por <input type="datetime-local">
function paraInputLocal(valor) {
  if (!valor) return ''
  const d = new Date(valor)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function formatar(valor) {
  if (!valor) return '—'
  return new Date(valor).toLocaleString('pt-BR')
}

export default function PeriodosTela() {
  const [semestres, setSemestres] = useState([])
  const [resumo, setResumo] = useState(null)

  useEffect(() => {
    semestresApi.listar().then(setSemestres).catch(() => setSemestres([]))
  }, [])

  const opcoesSemestre = semestres.map((s) => ({
    valor: s.id,
    rotulo: `${s.ano}/${s.periodo}`,
  }))

  async function encerrar(periodo, { recarregar, setErro, setSucesso }) {
    if (
      !window.confirm(
        'Confirma o encerramento deste período? Disciplinas com menos de 3 inscritos serão canceladas.',
      )
    ) {
      return
    }
    setErro('')
    setSucesso('')
    setResumo(null)
    try {
      const r = await periodosApi.encerrar(periodo.id)
      setResumo(r)
      setSucesso('Período encerrado.')
      recarregar()
    } catch (err) {
      setErro(mensagemErro(err, 'Não foi possível encerrar o período.'))
    }
  }

  return (
    <>
      {resumo && (
        <div className="contadores" style={{ flexWrap: 'wrap' }}>
          <span className="contador">Disciplinas ativas: {resumo.disciplinasAtivas}</span>
          <span className="contador">Disciplinas canceladas: {resumo.disciplinasCanceladas}</span>
          <span className="contador">Matrículas canceladas: {resumo.matriculasCanceladas}</span>
          {resumo.nomesAtivas?.length > 0 && (
            <span className="contador">Ativas: {resumo.nomesAtivas.join(', ')}</span>
          )}
          {resumo.nomesCanceladas?.length > 0 && (
            <span className="contador">Canceladas: {resumo.nomesCanceladas.join(', ')}</span>
          )}
        </div>
      )}
    <CrudTela
      titulo="Períodos de Matrícula"
      api={periodosApi}
      vazioInicial={{ inicio: '', fim: '', semestreId: '', aberto: 'false' }}
      campos={[
        { nome: 'inicio', rotulo: 'Início', tipo: 'datetime-local', obrigatorio: true },
        { nome: 'fim', rotulo: 'Fim', tipo: 'datetime-local', obrigatorio: true },
        { nome: 'semestreId', rotulo: 'Semestre', tipo: 'select', opcoes: opcoesSemestre, obrigatorio: true },
        {
          nome: 'aberto',
          rotulo: 'Aberto',
          tipo: 'select',
          opcoes: [
            { valor: 'true', rotulo: 'Sim' },
            { valor: 'false', rotulo: 'Não' },
          ],
        },
      ]}
      colunas={[
        { chave: 'inicio', rotulo: 'Início', render: (p) => formatar(p.inicio) },
        { chave: 'fim', rotulo: 'Fim', render: (p) => formatar(p.fim) },
        {
          chave: 'semestre',
          rotulo: 'Semestre',
          render: (p) => (p.semestreAno ? `${p.semestreAno}/${p.semestrePeriodo}` : '—'),
        },
        { chave: 'aberto', rotulo: 'Aberto', render: (p) => (p.aberto ? 'Sim' : 'Não') },
      ]}
      montarPayload={(f) => ({
        inicio: new Date(f.inicio).toISOString(),
        fim: new Date(f.fim).toISOString(),
        semestreId: f.semestreId || null,
        aberto: f.aberto === 'true',
      })}
      montarEdicao={(p) => ({
        inicio: paraInputLocal(p.inicio),
        fim: paraInputLocal(p.fim),
        semestreId: p.semestreId || '',
        aberto: p.aberto ? 'true' : 'false',
      })}
      acoesExtra={(p, ctx) =>
        p.aberto ? (
          <button key="encerrar" className="perigo" onClick={() => encerrar(p, ctx)}>
            Encerrar período
          </button>
        ) : null
      }
    />
    </>
  )
}
