import { useEffect, useState } from 'react'
import CrudTela from './CrudTela.jsx'
import { cursosApi, disciplinasApi, professoresApi } from '../../api/secretaria.js'

export default function DisciplinasTela() {
  const [cursos, setCursos] = useState([])
  const [professores, setProfessores] = useState([])

  useEffect(() => {
    cursosApi.listar().then(setCursos).catch(() => setCursos([]))
    professoresApi.listar().then(setProfessores).catch(() => setProfessores([]))
  }, [])

  const opcoesCurso = cursos.map((c) => ({ valor: c.id, rotulo: c.nome }))
  const opcoesProfessor = professores.map((p) => ({ valor: p.id, rotulo: p.nome }))

  return (
    <CrudTela
      titulo="Disciplinas"
      api={disciplinasApi}
      vazioInicial={{
        nome: '',
        creditos: '',
        vagasMaximas: 60,
        minimoAlunos: 3,
        cursoId: '',
        professorId: '',
      }}
      campos={[
        { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
        { nome: 'creditos', rotulo: 'Créditos', tipo: 'number', obrigatorio: true },
        { nome: 'vagasMaximas', rotulo: 'Vagas máximas', tipo: 'number' },
        { nome: 'minimoAlunos', rotulo: 'Mínimo de alunos', tipo: 'number' },
        { nome: 'cursoId', rotulo: 'Curso', tipo: 'select', opcoes: opcoesCurso, obrigatorio: true },
        { nome: 'professorId', rotulo: 'Professor', tipo: 'select', opcoes: opcoesProfessor },
      ]}
      colunas={[
        { chave: 'nome', rotulo: 'Nome' },
        { chave: 'creditos', rotulo: 'Créditos' },
        { chave: 'vagasMaximas', rotulo: 'Vagas' },
        { chave: 'minimoAlunos', rotulo: 'Mín.' },
        { chave: 'status', rotulo: 'Status' },
        { chave: 'cursoNome', rotulo: 'Curso', render: (d) => d.cursoNome || '—' },
        { chave: 'professorNome', rotulo: 'Professor', render: (d) => d.professorNome || '—' },
      ]}
      montarPayload={(f) => ({
        nome: f.nome,
        creditos: Number(f.creditos),
        vagasMaximas: f.vagasMaximas ? Number(f.vagasMaximas) : 60,
        minimoAlunos: f.minimoAlunos ? Number(f.minimoAlunos) : 3,
        cursoId: f.cursoId || null,
        professorId: f.professorId || null,
      })}
      montarEdicao={(d) => ({
        nome: d.nome,
        creditos: d.creditos,
        vagasMaximas: d.vagasMaximas,
        minimoAlunos: d.minimoAlunos,
        cursoId: d.cursoId || '',
        professorId: d.professorId || '',
      })}
    />
  )
}
