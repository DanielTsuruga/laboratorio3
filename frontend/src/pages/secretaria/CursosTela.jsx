import CrudTela from './CrudTela.jsx'
import { cursosApi } from '../../api/secretaria.js'

export default function CursosTela() {
  return (
    <CrudTela
      titulo="Cursos"
      api={cursosApi}
      vazioInicial={{ nome: '', creditos: '' }}
      campos={[
        { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
        { nome: 'creditos', rotulo: 'Créditos', tipo: 'number', obrigatorio: true },
      ]}
      colunas={[
        { chave: 'nome', rotulo: 'Nome' },
        { chave: 'creditos', rotulo: 'Créditos' },
      ]}
      montarPayload={(f) => ({ nome: f.nome, creditos: Number(f.creditos) })}
      montarEdicao={(c) => ({ nome: c.nome, creditos: c.creditos })}
    />
  )
}
