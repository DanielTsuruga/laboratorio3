# 🎓 Sistema de Matrículas 👨‍💻

> [!NOTE]
> Sistema web para gestão de matrículas de uma universidade, com login obrigatório e perfis de **aluno**, **professor** e **secretaria**, integrado a um **sistema externo de cobrança**.

---

## 📚 Índice
- [Sobre o Projeto](#-sobre-o-projeto)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Diagramas](#-diagramas)
  - [Casos de Uso](#casos-de-uso)
- [Histórias de Usuário](#-histórias-de-usuário)
- [Autores](#-autores)

---

## 📝 Sobre o Projeto

O **Sistema de Matrículas** é um projeto acadêmico que digitaliza o processo de matrícula de uma universidade. A aplicação centraliza a oferta de disciplinas de cada semestre, o período de matrículas e a inscrição dos alunos, garantindo as regras de negócio do processo (ex.: mínimo de 4 disciplinas obrigatórias e 2 optativas por aluno, cancelamento de disciplinas com menos de 3 inscritos).

O acesso é feito mediante **login obrigatório** e as funcionalidades variam conforme o perfil do usuário:

- **Aluno** — matricula-se, cancela e consulta suas matrículas.
- **Professor** — consulta os alunos matriculados em suas disciplinas.
- **Secretaria** — gera o currículo do semestre, gerencia cursos/disciplinas/professores/alunos e controla o período de matrículas.

Ao concluir uma matrícula, o **Sistema de Cobrança** (serviço externo) é notificado automaticamente.

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end
* **Biblioteca:** React
* **Build Tool:** Vite
* **Linguagem:** JavaScript

### 🖥️ Back-end
* **Linguagem/Runtime:** Java 25 (JDK)
* **Framework:** Spring Boot 4.0.x
* **Build:** Maven
* **Banco de Dados:** MongoDB Atlas
* **Autenticação:** Login obrigatório (Spring Security)

### 🔗 Integrações
* **Sistema de Cobrança:** serviço externo notificado após a matrícula do aluno.

---

## 🏗 Diagramas

### Casos de Uso

O diagrama de casos de uso está disponível em [`docs/casos-de-uso.md`](docs/casos-de-uso.md) e reproduzido abaixo.

```mermaid
flowchart LR
    %% Atores
    aluno(("👨‍🎓 Aluno"))
    professor(("👨‍🏫 Professor"))
    secretaria(("🏛️ Secretaria"))
    cobranca(("💳 Sistema de Cobrança"))

    subgraph Sistema["Sistema de Matrículas"]
        login["Realizar login"]

        %% Secretaria
        curriculo["Gerar currículo do semestre"]
        gerenciar["Gerenciar cursos, disciplinas,\nprofessores e alunos"]
        definirPeriodo["Definir período de matrículas"]
        encerrarPeriodo["Encerrar período de matrículas\n(cancelar disciplinas com < 3 inscritos)"]

        %% Aluno
        matricular["Matricular-se\n(4 obrigatórias + 2 optativas)"]
        cancelar["Cancelar matrícula"]
        consultarMat["Consultar matrículas"]

        %% Professor
        consultarAlunos["Consultar alunos matriculados\npor disciplina"]

        %% Cobrança
        notificar["Ser notificado após\na matrícula do aluno"]
    end

    %% Login — todos
    aluno --> login
    professor --> login
    secretaria --> login

    %% Secretaria
    secretaria --> curriculo
    secretaria --> gerenciar
    secretaria --> definirPeriodo
    secretaria --> encerrarPeriodo

    %% Aluno
    aluno --> matricular
    aluno --> cancelar
    aluno --> consultarMat

    %% Professor
    professor --> consultarAlunos

    %% Integração com o Sistema de Cobrança
    matricular -. "notifica" .-> notificar
    notificar --> cobranca
```

---

## 📖 Histórias de Usuário

> _Esta seção será preenchida na etapa 2._

---

## 👥 Autores

| Nome | GitHub |
| :--- | :--- |
| _Integrante 1 (placeholder)_ | [@usuario1](https://github.com/usuario1) |
| _Integrante 2 (placeholder)_ | [@usuario2](https://github.com/usuario2) |
| _Integrante 3 (placeholder)_ | [@usuario3](https://github.com/usuario3) |
