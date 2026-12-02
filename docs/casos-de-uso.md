# 🎯 Diagrama de Casos de Uso — Sistema de Matrículas

Atores: **Aluno**, **Professor**, **Secretaria** e o sistema externo **Sistema de Cobrança**.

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

## Descrição dos casos de uso

| Ator | Caso de uso | Descrição |
| :--- | :--- | :--- |
| Todos | Realizar login | Autenticação obrigatória antes de qualquer operação no sistema. |
| Secretaria | Gerar currículo do semestre | Montar a grade de disciplinas ofertadas no semestre. |
| Secretaria | Gerenciar cursos, disciplinas, professores e alunos | CRUD das entidades acadêmicas. |
| Secretaria | Definir período de matrículas | Abrir a janela em que alunos podem se matricular. |
| Secretaria | Encerrar período de matrículas | Fechar o período e cancelar disciplinas com menos de 3 inscritos. |
| Aluno | Matricular-se | Inscrever-se em 4 disciplinas obrigatórias + 2 optativas. |
| Aluno | Cancelar matrícula | Remover uma inscrição em disciplina. |
| Aluno | Consultar matrículas | Visualizar as disciplinas em que está inscrito. |
| Professor | Consultar alunos matriculados por disciplina | Listar os alunos inscritos em cada disciplina que leciona. |
| Sistema de Cobrança | Ser notificado após a matrícula | Recebe notificação sempre que um aluno conclui a matrícula. |
