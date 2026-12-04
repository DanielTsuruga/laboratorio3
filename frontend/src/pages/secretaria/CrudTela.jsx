import { useEffect, useState } from 'react'
import { mensagemErro } from '../../api/secretaria.js'

/**
 * Tela CRUD genérica: tabela + formulário criar/editar + excluir com confirmação.
 *
 * props:
 *  - titulo: string
 *  - api: { listar, criar, atualizar, excluir }
 *  - colunas: [{ chave, rotulo, render? }]
 *  - campos: [{ nome, rotulo, tipo?, opcoes?, obrigatorio?, placeholder? }]
 *  - vazioInicial: objeto com os campos do formulário
 *  - montarPayload?: (form) => payload  (default: o próprio form)
 *  - montarEdicao?: (item) => form      (default: copia pelas chaves de vazioInicial)
 *  - acoesExtra?: (item, { recarregar, setErro, setSucesso }) => ReactNode
 *      botões extras por linha, antes de Editar/Excluir
 */
export default function CrudTela({
  titulo,
  api,
  colunas,
  campos,
  vazioInicial,
  montarPayload = (f) => f,
  montarEdicao,
  acoesExtra,
}) {
  const [itens, setItens] = useState([])
  const [form, setForm] = useState(vazioInicial)
  const [editandoId, setEditandoId] = useState(null)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [carregando, setCarregando] = useState(true)

  function carregar() {
    setCarregando(true)
    api
      .listar()
      .then(setItens)
      .catch((err) => setErro(mensagemErro(err, 'Falha ao carregar.')))
      .finally(() => setCarregando(false))
  }

  useEffect(() => {
    carregar()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  function limpar() {
    setForm(vazioInicial)
    setEditandoId(null)
  }

  function editar(item) {
    const dados = montarEdicao
      ? montarEdicao(item)
      : Object.fromEntries(Object.keys(vazioInicial).map((k) => [k, item[k] ?? '']))
    setForm(dados)
    setEditandoId(item.id)
    setErro('')
    setSucesso('')
  }

  async function salvar(e) {
    e.preventDefault()
    setErro('')
    setSucesso('')
    try {
      const payload = montarPayload(form)
      if (editandoId) {
        await api.atualizar(editandoId, payload)
        setSucesso('Registro atualizado.')
      } else {
        await api.criar(payload)
        setSucesso('Registro criado.')
      }
      limpar()
      carregar()
    } catch (err) {
      setErro(mensagemErro(err, 'Não foi possível salvar.'))
    }
  }

  async function excluir(item) {
    if (!window.confirm('Confirma a exclusão deste registro?')) {
      return
    }
    setErro('')
    setSucesso('')
    try {
      await api.excluir(item.id)
      if (editandoId === item.id) {
        limpar()
      }
      carregar()
    } catch (err) {
      setErro(mensagemErro(err, 'Não foi possível excluir.'))
    }
  }

  return (
    <section>
      <h2>{titulo}</h2>
      {erro && <p className="erro">{erro}</p>}
      {sucesso && <p className="sucesso">{sucesso}</p>}

      <form className="form-crud" onSubmit={salvar}>
        <h3>{editandoId ? 'Editar' : 'Novo'}</h3>
        <div className="form-grid">
          {campos.map((campo) => (
            <div className="campo" key={campo.nome}>
              <label htmlFor={campo.nome}>{campo.rotulo}</label>
              {campo.tipo === 'select' ? (
                <select
                  id={campo.nome}
                  value={form[campo.nome] ?? ''}
                  required={campo.obrigatorio}
                  onChange={(e) => setForm({ ...form, [campo.nome]: e.target.value })}
                >
                  <option value="">-- selecione --</option>
                  {(campo.opcoes || []).map((op) => (
                    <option key={op.valor} value={op.valor}>
                      {op.rotulo}
                    </option>
                  ))}
                </select>
              ) : (
                <input
                  id={campo.nome}
                  type={campo.tipo || 'text'}
                  value={form[campo.nome] ?? ''}
                  required={campo.obrigatorio}
                  placeholder={campo.placeholder}
                  onChange={(e) => setForm({ ...form, [campo.nome]: e.target.value })}
                />
              )}
            </div>
          ))}
        </div>
        <div className="form-acoes">
          <button type="submit">{editandoId ? 'Salvar' : 'Criar'}</button>
          {editandoId && (
            <button type="button" className="secundario" onClick={limpar}>
              Cancelar
            </button>
          )}
        </div>
      </form>

      {carregando ? (
        <p className="vazio">Carregando...</p>
      ) : itens.length === 0 ? (
        <p className="vazio">Nenhum registro cadastrado.</p>
      ) : (
        <table className="tabela">
          <thead>
            <tr>
              {colunas.map((c) => (
                <th key={c.chave}>{c.rotulo}</th>
              ))}
              <th>Ações</th>
            </tr>
          </thead>
          <tbody>
            {itens.map((item) => (
              <tr key={item.id}>
                {colunas.map((c) => (
                  <td key={c.chave}>{c.render ? c.render(item) : item[c.chave]}</td>
                ))}
                <td>
                  <div className="acoes">
                    {acoesExtra &&
                      acoesExtra(item, { recarregar: carregar, setErro, setSucesso })}
                    <button className="secundario" onClick={() => editar(item)}>
                      Editar
                    </button>
                    <button className="perigo" onClick={() => excluir(item)}>
                      Excluir
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
