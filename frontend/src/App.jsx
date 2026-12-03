import { Navigate, Route, Routes } from 'react-router-dom'
import Login from './pages/Login.jsx'
import AlunoHome from './pages/AlunoHome.jsx'
import ProfessorHome from './pages/ProfessorHome.jsx'
import SecretariaHome from './pages/SecretariaHome.jsx'
import PrivateRoute, { homePorPerfil } from './routes/PrivateRoute.jsx'
import { useAuth } from './auth/AuthContext.jsx'

function Raiz() {
  const { usuario, carregando } = useAuth()
  if (carregando) {
    return <div className="home">Carregando...</div>
  }
  return <Navigate to={usuario ? homePorPerfil(usuario.perfil) : '/login'} replace />
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Raiz />} />
      <Route path="/login" element={<Login />} />
      <Route
        path="/aluno"
        element={
          <PrivateRoute perfil="ALUNO">
            <AlunoHome />
          </PrivateRoute>
        }
      />
      <Route
        path="/professor"
        element={
          <PrivateRoute perfil="PROFESSOR">
            <ProfessorHome />
          </PrivateRoute>
        }
      />
      <Route
        path="/secretaria"
        element={
          <PrivateRoute perfil="SECRETARIA">
            <SecretariaHome />
          </PrivateRoute>
        }
      />
      {/* Rota inexistente volta ao login */}
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  )
}
