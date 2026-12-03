import { Navigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext.jsx'

/**
 * Protege rotas autenticadas. Se "perfil" for informado, exige que o
 * usuário tenha esse perfil; caso contrário, redireciona para a home dele.
 */
export default function PrivateRoute({ perfil, children }) {
  const { usuario, carregando } = useAuth()

  if (carregando) {
    return <div className="home">Carregando...</div>
  }

  if (!usuario) {
    return <Navigate to="/login" replace />
  }

  if (perfil && usuario.perfil !== perfil) {
    return <Navigate to={homePorPerfil(usuario.perfil)} replace />
  }

  return children
}

export function homePorPerfil(perfil) {
  switch (perfil) {
    case 'ALUNO':
      return '/aluno'
    case 'PROFESSOR':
      return '/professor'
    case 'SECRETARIA':
      return '/secretaria'
    default:
      return '/login'
  }
}
