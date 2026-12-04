import api from './client.js'

// Fábrica de funções CRUD para um recurso sob /api/secretaria
function crud(recurso) {
  const base = `/api/secretaria/${recurso}`
  return {
    listar: () => api.get(base).then((r) => r.data),
    criar: (dados) => api.post(base, dados).then((r) => r.data),
    atualizar: (id, dados) => api.put(`${base}/${id}`, dados).then((r) => r.data),
    excluir: (id) => api.delete(`${base}/${id}`),
  }
}

export const cursosApi = crud('cursos')
export const disciplinasApi = crud('disciplinas')
export const professoresApi = crud('professores')
export const alunosApi = crud('alunos')
export const semestresApi = crud('semestres')
export const periodosApi = {
  ...crud('periodos'),
  // Encerra o período; retorna o resumo { disciplinasAtivas, disciplinasCanceladas, ... }
  encerrar: (id) => api.post(`/api/secretaria/periodos/${id}/encerrar`).then((r) => r.data),
}

// Extrai mensagem de erro do back-end ({mensagem} ou {message})
export function mensagemErro(err, fallback = 'Erro inesperado') {
  return err?.response?.data?.mensagem || err?.response?.data?.message || fallback
}
