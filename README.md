# 🎓 Sistema de Matrículas 👨‍💻

> [!NOTE]
> Sistema web para gestão de matrículas de uma universidade, com login obrigatório e perfis de **aluno**, **professor** e **secretaria**, integrado a um **sistema externo de cobrança**.

---

## 📚 Índice
- [Sobre o Projeto](#-sobre-o-projeto)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Como rodar o back-end](#-como-rodar-o-back-end)
- [Como rodar o front-end](#-como-rodar-o-front-end)
- [Diagramas](#-diagramas)
  - [Casos de Uso](#casos-de-uso)
  - [Diagrama de Classes](#diagrama-de-classes)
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

## ▶️ Como rodar o back-end

Pré-requisitos: JDK 25. A conexão com o MongoDB Atlas é lida da variável de ambiente `MONGODB_URI` (veja `backend/.env.example`).

```powershell
cd backend
$env:MONGODB_URI="<sua-uri-do-atlas>"
$env:JWT_SECRET="<segredo-com-no-minimo-32-caracteres>"
$env:JWT_EXPIRATION_MS="86400000"
.\mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`; verifique com `http://localhost:8080/actuator/health`. Veja `backend/.env.example` para todas as variáveis.

> [!IMPORTANT]
> A aplicação **não sobe sem conexão com o banco**: `MONGODB_URI` precisa apontar para um MongoDB acessível. Sem Atlas, use um **MongoDB local**, por exemplo:
> ```powershell
> $env:MONGODB_URI="mongodb://localhost:27017/matriculas"
> ```

Para apenas compilar (sem subir a aplicação nem conexão com o banco):

```powershell
cd backend
.\mvnw.cmd -q clean compile
```

### 🔐 Autenticação e usuários de teste

Autenticação via JWT (login em `POST /api/auth/login` com `email` + `senha`; dados do usuário em `GET /api/auth/me`). No primeiro startup, um seed cria estes usuários de desenvolvimento (senhas sobrescritíveis por `SEED_*_SENHA`):

| Perfil | E-mail | Senha (dev) |
| :--- | :--- | :--- |
| Secretaria | `secretaria@teste.com` | `secretaria123` |
| Professor | `professor@teste.com` | `professor123` |
| Aluno | `aluno@teste.com` | `aluno123` |

---

## 💻 Como rodar o front-end

Pré-requisitos: Node.js 18+ e o back-end rodando. A URL da API vem de `VITE_API_URL` (veja `frontend/.env.example`).

```powershell
cd frontend
npm install
npm run dev
```

O front sobe em `http://localhost:5173`. Faça login com um dos usuários de teste acima para acessar a home do perfil correspondente.

Para gerar o build de produção do front:

```powershell
cd frontend
npm install
npm run build
```

---

## 🔒 Encerramento do período de matrículas

Fluxo da secretaria para consolidar as turmas ao fim das inscrições:

- **Endpoint:** `POST /api/secretaria/periodos/{id}/encerrar` (perfil SECRETARIA).
- **Ação:** marca o período como `aberto = false` e, para cada disciplina do semestre, define o status:
  - `ATIVA` quando tem **≥ 3** matrículas ativas (`minimoAlunos`);
  - `CANCELADA` quando tem **< 3**. As matrículas ativas das disciplinas canceladas passam a `CANCELADA`.
- **Resposta (resumo):** `{ periodoId, disciplinasAtivas, disciplinasCanceladas, matriculasCanceladas, nomesAtivas[], nomesCanceladas[] }`.
- **Front-end:** botão **"Encerrar período"** na tela *Períodos* (com confirmação e exibição do resumo). No **AlunoHome**, matrículas cuja disciplina foi cancelada por baixa adesão exibem *"Disciplina cancelada por falta de inscritos"*.
- **Pós-encerramento:** novas matrículas e cancelamentos ficam bloqueados (não há período aberto → `400`). Encerrar um período já fechado retorna `409`.

### Testar o encerramento pela interface

1. Login como **secretaria** → cadastre um semestre, disciplinas e um **período aberto** para esse semestre.
2. Login como **aluno** → matricule-se nas disciplinas (deixe pelo menos uma com **menos de 3** inscritos ativos).
3. Volte como **secretaria** → tela *Períodos* → clique em **"Encerrar período"** e confirme. O resumo exibe disciplinas ativas/canceladas e matrículas canceladas.
4. Login como **aluno** → em *Minhas matrículas*, a disciplina cancelada mostra *"Disciplina cancelada por falta de inscritos"*.
5. Tente **encerrar de novo** (409) ou **matricular/cancelar** após o encerramento (400) — ambos são bloqueados.

---

## ⚠️ Limitações conhecidas

- **Limite de 60 não atômico sob concorrência:** a checagem de capacidade (`Disciplina.estaLotada()`, `vagasMaximas = 60`) conta as matrículas ativas e grava em seguida, sem transação distribuída. Sob requisições simultâneas pode-se ultrapassar o limite por uma pequena margem. Um índice único parcial (`uk_matricula_ativa`) impede **duplicatas** do mesmo aluno/disciplina/semestre, mas não serializa a contagem global de vagas.
- **Encerramento manual:** não há agendador. O período só é encerrado quando a secretaria aciona `POST .../encerrar`. "Disciplina do semestre" é inferida pelas disciplinas que têm matrícula no semestre.
- **Semestre/currículo:** a oferta de disciplinas por semestre é expressa via matrículas (`@DocumentReference`), não por uma lista explícita de disciplinas no semestre.

---

## ✅ Checklist modelo ↔ código

| Elemento do diagrama | Implementação | Observação |
| :--- | :--- | :--- |
| `Usuario.autenticar(senha)` | `model/Usuario.java` → usado em `AuthService.login` | Compara com hash BCrypt |
| `Aluno.matricular / cancelarMatricula / consultarMatriculas` | `model/Aluno.java` | Helpers de domínio; fluxo persistido fica em `MatriculaService` |
| `Professor.consultarAlunos(disciplina, matriculas)` | `model/Professor.java` | Lista de matrículas injetada pelo serviço |
| `Secretaria.gerarCurriculo / definirPeriodoMatricula / encerrarPeriodo` | `model/Secretaria.java` | `encerrarPeriodo` orquestrado por `PeriodoMatriculaService.encerrar` |
| `Disciplina.estaLotada / totalInscritos / avaliarAtivacao` | `model/Disciplina.java` | Usam `inscritosAtivos` (transiente) preenchido pelo serviço |
| `PeriodoMatricula.estaAberto / encerrar` | `model/PeriodoMatricula.java` | `encerrar` usado em `Secretaria.encerrarPeriodo` |
| `Matricula.cancelar` | `model/Matricula.java` | Usado no cancelamento do aluno e no encerramento |
| `NotificacaoCobranca.notificar` | `service/NotificacaoCobranca*.java` | Acionado após a matrícula |
| Status finais (`StatusDisciplina`, `StatusMatricula`) | `enums/` + `MatriculaResponse.disciplinaStatus` | Aluno vê disciplina cancelada por baixa adesão |

Sem `UnsupportedOperationException` remanescentes: `Select-String -Path backend\src -Pattern "UnsupportedOperationException" -Recurse` não retorna ocorrências.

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

### Diagrama de Classes

O diagrama de classes está disponível em [`docs/diagrama-classes.md`](docs/diagrama-classes.md) e reproduzido abaixo.

```mermaid
classDiagram
    class Usuario {
        <<abstract>>
        +String id
        +String nome
        +String email
        +String senhaHash
        +Perfil perfil
        +autenticar(senha) boolean
    }

    class Aluno {
        +String matriculaNumero
        +Curso curso
        +matricular(disciplina, tipo) Matricula
        +cancelarMatricula(matricula) void
        +consultarMatriculas() List~Matricula~
    }

    class Professor {
        +consultarAlunos(disciplina, matriculas) List~Aluno~
    }

    class Secretaria {
        +gerarCurriculo(semestre, disciplinas) void
        +definirPeriodoMatricula(inicio, fim, semestre) PeriodoMatricula
        +encerrarPeriodo(periodo, disciplinas) void
    }

    class Curso {
        +String id
        +String nome
        +int creditos
    }

    class Disciplina {
        +String id
        +String nome
        +int creditos
        +int vagasMaximas = 60
        +int minimoAlunos = 3
        +StatusDisciplina status
        +int inscritosAtivos
        +estaLotada() boolean
        +totalInscritos() int
        +avaliarAtivacao() void
    }

    class Semestre {
        +String id
        +int ano
        +int periodo
    }

    class PeriodoMatricula {
        +String id
        +Date inicio
        +Date fim
        +boolean aberto
        +estaAberto(data) boolean
        +encerrar() void
    }

    class Matricula {
        +String id
        +TipoMatricula tipo
        +StatusMatricula status
        +Date data
        +cancelar() void
    }

    class NotificacaoCobranca {
        <<interface>>
        +notificar(aluno, semestre) void
    }

    class Perfil {
        <<enumeration>>
        ALUNO
        PROFESSOR
        SECRETARIA
    }

    class StatusDisciplina {
        <<enumeration>>
        ATIVA
        CANCELADA
        EM_ANALISE
    }

    class TipoMatricula {
        <<enumeration>>
        OBRIGATORIA
        OPTATIVA
    }

    class StatusMatricula {
        <<enumeration>>
        ATIVA
        CANCELADA
    }

    %% Herança
    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria

    %% Associações
    Aluno "N" --> "1" Curso : pertence a
    Curso "1" o-- "N" Disciplina : oferece
    Disciplina "N" --> "0..1" Professor : lecionada por
    Disciplina "N" --> "1" Curso : do curso
    PeriodoMatricula "N" --> "1" Semestre : referente a
    Matricula "N" --> "1" Aluno : de
    Matricula "N" --> "1" Disciplina : em
    Matricula "N" --> "1" Semestre : no
    Matricula ..> NotificacaoCobranca : notifica após criar
    Usuario --> Perfil
    Disciplina --> StatusDisciplina
    Matricula --> TipoMatricula
    Matricula --> StatusMatricula
```

---

## 📖 Histórias de Usuário

### Todos os perfis

**Como usuário, quero fazer login com e-mail e senha, para acessar o sistema de acordo com meu perfil.**
- O acesso a qualquer funcionalidade exige autenticação prévia.
- A senha é validada contra o hash armazenado (`senhaHash`); credenciais inválidas são rejeitadas.
- Após o login, o perfil (aluno, professor ou secretaria) define quais funcionalidades ficam disponíveis.

### Secretaria

**Como secretaria, quero gerar o currículo do semestre, para definir as disciplinas ofertadas.**
- O currículo é vinculado a um semestre (ano + período).
- É possível incluir e remover disciplinas da oferta enquanto o período de matrículas não estiver aberto.
- Cada disciplina do currículo pertence a um curso.

**Como secretaria, quero gerenciar cursos, disciplinas, professores e alunos, para manter os dados acadêmicos atualizados.**
- Permite criar, consultar, editar e remover cada uma dessas entidades (CRUD).
- Uma disciplina pode ter um professor responsável associado.
- Não é permitido remover um registro que possua matrículas ativas vinculadas.

**Como secretaria, quero definir o período de matrículas, para delimitar quando os alunos podem se matricular.**
- O período possui data de início e fim e está associado a um semestre.
- Fora do período, alunos não conseguem matricular-se nem cancelar matrículas.
- Só pode haver um período de matrículas aberto por semestre.

**Como secretaria, quero encerrar o período de matrículas, para consolidar as turmas e cancelar disciplinas inviáveis.**
- Ao encerrar, o período passa a `aberto = false`.
- Disciplinas com menos de 3 inscritos têm status alterado para `CANCELADA`.
- As matrículas das disciplinas canceladas são sinalizadas para o aluno.

### Aluno

**Como aluno, quero matricular-me em 4 disciplinas obrigatórias e 2 optativas, para cursar o semestre.**
- A matrícula só é aceita dentro do período de matrículas aberto.
- É exigido o total de 4 disciplinas do tipo `OBRIGATORIA` e 2 do tipo `OPTATIVA`.
- Cada matrícula gera um registro com aluno, disciplina, semestre, tipo e data.
- A matrícula é bloqueada quando a disciplina atinge 60 inscritos.

**Como aluno, quero cancelar uma matrícula, para desistir de uma disciplina.**
- O cancelamento só é permitido dentro do período de matrículas aberto.
- A matrícula cancelada passa ao status `CANCELADA` e libera uma vaga na disciplina.
- O aluno só pode cancelar matrículas de sua própria autoria.

**Como aluno, quero consultar minhas matrículas, para acompanhar as disciplinas em que estou inscrito.**
- A consulta lista disciplina, tipo, status e semestre de cada matrícula.
- São exibidas apenas as matrículas do próprio aluno autenticado.

### Professor

**Como professor, quero consultar os alunos matriculados por disciplina, para conhecer minha turma.**
- A lista mostra os alunos com matrícula `ATIVA` na disciplina.
- O professor só visualiza disciplinas sob sua responsabilidade.

### Regras do sistema

**Como sistema, quero bloquear novas matrículas quando a disciplina atingir 60 inscritos, para respeitar a capacidade máxima.**
- `Disciplina.estaLotada()` retorna verdadeiro ao alcançar `vagasMaximas` (60).
- Tentativas de matrícula em disciplina lotada são recusadas com mensagem apropriada.
- O cancelamento de uma matrícula reabre vaga para novas inscrições.

**Como sistema, quero notificar o sistema de cobrança após a matrícula, para iniciar o faturamento do aluno.**
- A notificação (`NotificacaoCobranca.notificar(aluno, semestre)`) ocorre após a conclusão da matrícula.
- A notificação inclui a identificação do aluno e o semestre.
- Falha na notificação não desfaz a matrícula, mas é registrada para reprocessamento.

---

## 👥 Autores

| Nome | GitHub |
| :--- | :--- |
| _Integrante 1 (placeholder)_ | [@usuario1](https://github.com/usuario1) |
| _Integrante 2 (placeholder)_ | [@usuario2](https://github.com/usuario2) |
| _Integrante 3 (placeholder)_ | [@usuario3](https://github.com/usuario3) |
