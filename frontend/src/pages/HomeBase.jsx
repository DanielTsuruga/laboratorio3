import { useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext.jsx'

/** Layout comum das homes por perfil: título, nome do usuário e botão sair. */
export default function HomeBase({ titulo, children }) {
  const { usuario, logout } = useAuth()
  const navigate = useNavigate()

  function handleSair() {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <div className="home">
      <div className="topo">
        <div>
          <h1>{titulo}</h1>
          <span className="usuario">Olá, {usuario?.nome}</span>
        </div>
        <button className="secundario" onClick={handleSair}>
          Sair
        </button>
      </div>
      {children}
    </div>
  )
}
