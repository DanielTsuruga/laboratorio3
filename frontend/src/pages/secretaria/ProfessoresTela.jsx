import CrudTela from './CrudTela.jsx'
import { professoresApi } from '../../api/secretaria.js'

export default function ProfessoresTela() {
  return (
    <CrudTela
      titulo="Professores"
      api={professoresApi}
      vazioInicial={{ nome: '', email: '', senha: '' }}
      campos={[
        { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
        { nome: 'email', rotulo: 'E-mail', tipo: 'email', obrigatorio: true },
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
      ]}
      montarPayload={(f) => ({ nome: f.nome, email: f.email, senha: f.senha || null })}
      montarEdicao={(p) => ({ nome: p.nome, email: p.email, senha: '' })}
    />
  )
}
