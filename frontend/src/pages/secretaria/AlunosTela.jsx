import { useEffect, useState } from 'react'
import CrudTela from './CrudTela.jsx'
import { alunosApi, cursosApi } from '../../api/secretaria.js'

export default function AlunosTela() {
  const [cursos, setCursos] = useState([])

  useEffect(() => {
    cursosApi.listar().then(setCursos).catch(() => setCursos([]))
  }, [])

  const opcoesCurso = cursos.map((c) => ({ valor: c.id, rotulo: c.nome }))

  return (
    <CrudTela
      titulo="Alunos"
      api={alunosApi}
      vazioInicial={{ nome: '', email: '', matriculaNumero: '', cursoId: '', senha: '' }}
      campos={[
        { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
        { nome: 'email', rotulo: 'E-mail', tipo: 'email', obrigatorio: true },
        { nome: 'matriculaNumero', rotulo: 'Matrícula', obrigatorio: true },
        { nome: 'cursoId', rotulo: 'Curso', tipo: 'select', opcoes: opcoesCurso },
        {
          nome: 'senha',
          rotulo: 'Senha (em branco mantém a atual ao editar)',
          tipo: 'password',
          placeholder: 'senha inicial',
        },
      ]}
      colunas={[
        { chave: 'nome', rotulo: 'Nome' },
        { chave: 'email', rotulo: 'E-mail' },
        { chave: 'matriculaNumero', rotulo: 'Matrícula' },
        { chave: 'cursoNome', rotulo: 'Curso', render: (a) => a.cursoNome || '—' },
      ]}
      montarPayload={(f) => ({
        nome: f.nome,
        email: f.email,
        matriculaNumero: f.matriculaNumero,
        cursoId: f.cursoId || null,
        senha: f.senha || null,
      })}
      montarEdicao={(a) => ({
        nome: a.nome,
        email: a.email,
        matriculaNumero: a.matriculaNumero,
        cursoId: a.cursoId || '',
        senha: '',
      })}
    />
  )
}
