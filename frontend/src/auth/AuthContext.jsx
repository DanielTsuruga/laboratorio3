import { createContext, useContext, useEffect, useState } from 'react'
import api, { getToken, setToken } from '../api/client.js'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(null)
  const [carregando, setCarregando] = useState(true)

  // Restaura a sessão a partir do token salvo no localStorage
  useEffect(() => {
    const token = getToken()
    if (!token) {
      setCarregando(false)
      return
    }
    api
      .get('/api/auth/me')
      .then((res) => setUsuario(res.data))
      .catch(() => {
        setToken(null)
        setUsuario(null)
      })
      .finally(() => setCarregando(false))
  }, [])

  async function login(email, senha) {
    const res = await api.post('/api/auth/login', { email, senha })
    setToken(res.data.token)
    const me = await api.get('/api/auth/me')
    setUsuario(me.data)
    return me.data
  }

  function logout() {
    setToken(null)
    setUsuario(null)
  }

  return (
    <AuthContext.Provider value={{ usuario, perfil: usuario?.perfil, carregando, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) {
    throw new Error('useAuth deve ser usado dentro de AuthProvider')
  }
  return ctx
}
