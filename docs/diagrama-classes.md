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
        +consultarAlunos(disciplina) List~Aluno~
    }

    class Secretaria {
        +gerarCurriculo(semestre) void
        +definirPeriodoMatricula(inicio, fim, semestre) PeriodoMatricula
        +encerrarPeriodo(periodo) void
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

- **Usuario** é abstrata; `Aluno`, `Professor` e `Secretaria` herdam seus atributos.
- `tipo` em **Matricula** representa a opção da inscrição (OBRIGATORIA = 1ª opção, OPTATIVA = alternativa), não o tipo da disciplina.
- `Disciplina.estaLotada()` retorna verdadeiro ao atingir `vagasMaximas` (60), bloqueando novas matrículas.
- `Disciplina.avaliarAtivacao()` é usada ao encerrar o período: cancela a disciplina (status `CANCELADA`) quando há menos de `minimoAlunos` (3) inscritos.
- `NotificacaoCobranca.notificar()` é acionada após a criação de uma `Matricula`.
