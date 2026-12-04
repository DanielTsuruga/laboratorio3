# 🧬 Diagrama de Classes — Sistema de Matrículas

Modelo de domínio do sistema. Regras-chave: disciplina lota em **60** inscritos (`vagasMaximas`), é cancelada com menos de **3** inscritos (`minimoAlunos`), e a cobrança é notificada após a matrícula.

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

## Observações

- **Usuario** é abstrata; `Aluno`, `Professor` e `Secretaria` herdam seus atributos. `Usuario.autenticar(senha)` compara a senha ao hash BCrypt e é usada por `AuthService.login`.
- `tipo` em **Matricula** representa a opção da inscrição (OBRIGATORIA = 1ª opção, OPTATIVA = alternativa), não o tipo da disciplina. `Matricula.cancelar()` muda o status para `CANCELADA` e é usada no cancelamento do aluno e no encerramento do período.
- `Disciplina.inscritosAtivos` é um campo **transiente** (não persistido): o serviço o preenche a partir da coleção de matrículas antes de chamar `estaLotada()` ou `avaliarAtivacao()`.
- `Disciplina.estaLotada()` retorna verdadeiro ao atingir `vagasMaximas` (60), bloqueando novas matrículas (usado em `MatriculaService.matricular`).
- `Disciplina.avaliarAtivacao()` é usada ao encerrar o período: cancela a disciplina (status `CANCELADA`) quando há menos de `minimoAlunos` (3) inscritos; caso contrário a marca `ATIVA`.
- `PeriodoMatricula.encerrar()` apenas marca `aberto = false`; `estaAberto(data)` indica se a data está dentro de um período aberto.
- `Secretaria.encerrarPeriodo(periodo, disciplinas)` encerra o período e avalia a ativação de cada disciplina do semestre (orquestrado por `PeriodoMatriculaService.encerrar`, que também cancela as matrículas das disciplinas canceladas).
- Métodos de domínio que precisam de dados de outras coleções recebem-nos por parâmetro (ex.: `Professor.consultarAlunos(disciplina, matriculas)`, `Secretaria.gerarCurriculo(semestre, disciplinas)`), pois o repositório é a fonte dessas coleções.
- `NotificacaoCobranca.notificar()` é acionada após a criação de uma `Matricula`.

> Nota de implementação: o back-end usa **MongoDB** (Spring Data MongoDB). As associações do diagrama correspondem a `@DocumentReference` entre documentos; não há `@ManyToOne`/tabelas relacionais.
