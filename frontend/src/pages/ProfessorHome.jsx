import { useEffect, useState } from 'react'
import HomeBase from './HomeBase.jsx'
import { professorApi } from '../api/aluno.js'
import { mensagemErro } from '../api/secretaria.js'

export default function ProfessorHome() {
  const [disciplinas, setDisciplinas] = useState([])
  const [selecionada, setSelecionada] = useState(null)
  const [alunos, setAlunos] = useState([])
  const [erro, setErro] = useState('')
  const [carregando, setCarregando] = useState(true)

  useEffect(() => {
    professorApi
      .minhasDisciplinas()
      .then(setDisciplinas)
      .catch((err) => setErro(mensagemErro(err, 'Falha ao carregar disciplinas.')))
      .finally(() => setCarregando(false))
  }, [])

  function selecionar(disciplina) {
    setSelecionada(disciplina)
    setErro('')
    setAlunos([])
    professorApi
      .alunosDaDisciplina(disciplina.id)
      .then(setAlunos)
      .catch((err) => setErro(mensagemErro(err, 'Falha ao carregar alunos.')))
  }

  return (
    <div className="crud">
    <HomeBase titulo="Área do Professor">
      {erro && <p className="erro">{erro}</p>}

      <section>
        <h2>Minhas disciplinas</h2>
        {carregando ? (
          <p className="vazio">Carregando...</p>
        ) : disciplinas.length === 0 ? (
          <p className="vazio">Você não leciona disciplinas no momento.</p>
        ) : (
          <table className="tabela">
            <thead>
              <tr>
                <th>Disciplina</th>
                <th>Curso</th>
                <th>Status</th>
                <th>Alunos</th>
              </tr>
            </thead>
            <tbody>
              {disciplinas.map((d) => (
                <tr key={d.id}>
                  <td>{d.nome}</td>
                  <td>{d.cursoNome || '—'}</td>
                  <td>{d.status}</td>
                  <td>
                    <button
                      className={selecionada?.id === d.id ? '' : 'secundario'}
                      onClick={() => selecionar(d)}
                    >
                      Ver alunos
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>

      {selecionada && (
        <section style={{ marginTop: '2rem' }}>
          <h2>Alunos — {selecionada.nome}</h2>
          {alunos.length === 0 ? (
            <p className="vazio">Nenhum aluno matriculado nesta disciplina.</p>
          ) : (
            <table className="tabela">
              <thead>
                <tr>
                  <th>Nome</th>
                  <th>E-mail</th>
                  <th>Matrícula</th>
                  <th>Tipo</th>
                </tr>
              </thead>
              <tbody>
                {alunos.map((a) => (
                  <tr key={a.alunoId}>
                    <td>{a.nome}</td>
                    <td>{a.email}</td>
                    <td>{a.matriculaNumero}</td>
                    <td>{a.tipo}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </section>
      )}
    </HomeBase>
    </div>
  )
}
