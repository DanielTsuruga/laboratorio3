import { useEffect, useState } from 'react'
import HomeBase from './HomeBase.jsx'
import { alunoApi } from '../api/aluno.js'
import { mensagemErro } from '../api/secretaria.js'

export default function AlunoHome() {
  const [disponiveis, setDisponiveis] = useState([])
  const [matriculas, setMatriculas] = useState([])
  const [erro, setErro] = useState('')
  const [carregando, setCarregando] = useState(true)

  function carregar() {
    setCarregando(true)
    Promise.all([alunoApi.disciplinasDisponiveis(), alunoApi.minhasMatriculas()])
      .then(([disc, mats]) => {
        setDisponiveis(disc)
        setMatriculas(mats)
      })
      .catch((err) => setErro(mensagemErro(err, 'Falha ao carregar dados.')))
      .finally(() => setCarregando(false))
  }

  useEffect(() => {
    carregar()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const ativas = matriculas.filter((m) => m.status === 'ATIVA')
  const qtdObrigatorias = ativas.filter((m) => m.tipo === 'OBRIGATORIA').length
  const qtdOptativas = ativas.filter((m) => m.tipo === 'OPTATIVA').length

  async function matricular(disciplinaId, tipo) {
    setErro('')
    try {
      await alunoApi.matricular(disciplinaId, tipo)
      carregar()
    } catch (err) {
      setErro(mensagemErro(err, 'Não foi possível matricular.'))
    }
  }

  async function cancelar(id) {
    if (!window.confirm('Confirma o cancelamento desta matrícula?')) {
      return
    }
    setErro('')
    try {
      await alunoApi.cancelar(id)
      carregar()
    } catch (err) {
      setErro(mensagemErro(err, 'Não foi possível cancelar.'))
    }
  }

  return (
    <div className="crud">
    <HomeBase titulo="Área do Aluno">
      {erro && <p className="erro">{erro}</p>}

      <div className="contadores">
        <span className="contador">Obrigatórias: {qtdObrigatorias}/4</span>
        <span className="contador">Optativas: {qtdOptativas}/2</span>
      </div>

      <section>
        <h2>Disciplinas disponíveis</h2>
        {carregando ? (
          <p className="vazio">Carregando...</p>
        ) : disponiveis.length === 0 ? (
          <p className="vazio">Nenhuma disciplina disponível no período vigente.</p>
        ) : (
          <table className="tabela">
            <thead>
              <tr>
                <th>Disciplina</th>
                <th>Curso</th>
                <th>Professor</th>
                <th>Créditos</th>
                <th>Vagas restantes</th>
                <th>Matricular</th>
              </tr>
            </thead>
            <tbody>
              {disponiveis.map((d) => (
                <tr key={d.id}>
                  <td>{d.nome}</td>
                  <td>{d.cursoNome || '—'}</td>
                  <td>{d.professorNome || '—'}</td>
                  <td>{d.creditos}</td>
                  <td>
                    {d.vagasRestantes}/{d.vagasMaximas}
                  </td>
                  <td>
                    <div className="acoes">
                      <button onClick={() => matricular(d.id, 'OBRIGATORIA')}>Obrigatória</button>
                      <button className="secundario" onClick={() => matricular(d.id, 'OPTATIVA')}>
                        Optativa
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>

      <section style={{ marginTop: '2rem' }}>
        <h2>Minhas matrículas</h2>
        {matriculas.length === 0 ? (
          <p className="vazio">Você ainda não possui matrículas.</p>
        ) : (
          <table className="tabela">
            <thead>
              <tr>
                <th>Disciplina</th>
                <th>Tipo</th>
                <th>Semestre</th>
                <th>Status</th>
                <th>Ações</th>
              </tr>
            </thead>
            <tbody>
              {matriculas.map((m) => {
                const canceladaPorBaixaAdesao =
                  m.status === 'CANCELADA' && m.disciplinaStatus === 'CANCELADA'
                return (
                  <tr key={m.id}>
                    <td>{m.disciplinaNome}</td>
                    <td>{m.tipo}</td>
                    <td>{m.semestreAno ? `${m.semestreAno}/${m.semestrePeriodo}` : '—'}</td>
                    <td>
                      {m.status}
                      {canceladaPorBaixaAdesao && (
                        <span className="erro" style={{ display: 'block', fontSize: '0.8rem' }}>
                          Disciplina cancelada por falta de inscritos
                        </span>
                      )}
                    </td>
                    <td>
                      {m.status === 'ATIVA' ? (
                        <button className="perigo" onClick={() => cancelar(m.id)}>
                          Cancelar
                        </button>
                      ) : (
                        <span className="vazio">—</span>
                      )}
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        )}
      </section>
    </HomeBase>
    </div>
  )
}
