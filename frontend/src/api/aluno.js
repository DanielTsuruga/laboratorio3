import api from './client.js'

export const alunoApi = {
  disciplinasDisponiveis: () => api.get('/api/aluno/disciplinas').then((r) => r.data),
  minhasMatriculas: () => api.get('/api/aluno/matriculas').then((r) => r.data),
  matricular: (disciplinaId, tipo) =>
    api.post('/api/aluno/matriculas', { disciplinaId, tipo }).then((r) => r.data),
  cancelar: (id) => api.delete(`/api/aluno/matriculas/${id}`),
}

export const professorApi = {
  minhasDisciplinas: () => api.get('/api/professor/disciplinas').then((r) => r.data),
  alunosDaDisciplina: (id) => api.get(`/api/professor/disciplinas/${id}/alunos`).then((r) => r.data),
}
