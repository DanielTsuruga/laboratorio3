import CrudTela from './CrudTela.jsx'
import { semestresApi } from '../../api/secretaria.js'

export default function SemestresTela() {
  return (
    <CrudTela
      titulo="Semestres"
      api={semestresApi}
      vazioInicial={{ ano: '', periodo: '' }}
      campos={[
        { nome: 'ano', rotulo: 'Ano', tipo: 'number', obrigatorio: true },
        { nome: 'periodo', rotulo: 'Período', tipo: 'number', obrigatorio: true },
      ]}
      colunas={[
        { chave: 'ano', rotulo: 'Ano' },
        { chave: 'periodo', rotulo: 'Período' },
      ]}
      montarPayload={(f) => ({ ano: Number(f.ano), periodo: Number(f.periodo) })}
      montarEdicao={(s) => ({ ano: s.ano, periodo: s.periodo })}
    />
  )
}
