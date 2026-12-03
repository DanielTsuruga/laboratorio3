import { useState } from 'react'
import HomeBase from './HomeBase.jsx'
import CursosTela from './secretaria/CursosTela.jsx'
import DisciplinasTela from './secretaria/DisciplinasTela.jsx'
import ProfessoresTela from './secretaria/ProfessoresTela.jsx'
import AlunosTela from './secretaria/AlunosTela.jsx'
import SemestresTela from './secretaria/SemestresTela.jsx'
import PeriodosTela from './secretaria/PeriodosTela.jsx'

const ABAS = [
  { chave: 'cursos', rotulo: 'Cursos', Componente: CursosTela },
  { chave: 'disciplinas', rotulo: 'Disciplinas', Componente: DisciplinasTela },
  { chave: 'professores', rotulo: 'Professores', Componente: ProfessoresTela },
  { chave: 'alunos', rotulo: 'Alunos', Componente: AlunosTela },
  { chave: 'semestres', rotulo: 'Semestres', Componente: SemestresTela },
  { chave: 'periodos', rotulo: 'Períodos', Componente: PeriodosTela },
]

export default function SecretariaHome() {
  const [aba, setAba] = useState('cursos')
  const Ativa = ABAS.find((a) => a.chave === aba).Componente

  return (
    <div className="crud">
      <HomeBase titulo="Área da Secretaria">
        <nav className="menu-abas">
          {ABAS.map((a) => (
            <button
              key={a.chave}
              className={a.chave === aba ? 'ativa' : ''}
              onClick={() => setAba(a.chave)}
            >
              {a.rotulo}
            </button>
          ))}
        </nav>
        <Ativa />
      </HomeBase>
    </div>
  )
}
