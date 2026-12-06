# Sistema de Chamados — Grau B

Aplicação desktop em **Java 17+ / Spring Boot 3.5** com banco **H2** e interface gráfica **Swing**
(JFrame, JTable, JTextField, JButton, JComboBox…). Empacotada pelo **Maven** como um `.jar` executável.

## Requisitos

- JDK 17 ou superior **com suporte gráfico** (no Linux: pacote `openjdk-XX-jre`, não só o `-headless`)
- Maven 3.9+

## Como gerar e executar

```bash
mvn clean package
java -jar target/sistema-chamados.jar
```

O banco H2 fica salvo na pasta `./data` (criada onde o `.jar` for executado).
Para zerar o sistema, basta apagar essa pasta.

## Usuários de exemplo (criados na primeira execução)

| Login      | Senha      | Perfil        | Função        |
|------------|------------|---------------|---------------|
| `admin`    | `admin`    | Administrador | Analista      |
| `operador` | `operador` | Operador      | Cliente       |
| `cliente`  | `123`      | Operador      | Cliente       |
| `analista` | `123`      | Operador      | Analista      |
| `dev`      | `123`      | Operador      | Desenvolvedor |
| `testador` | `123`      | Operador      | Testador      |

## Regras

Cada usuário tem um **perfil** (o que pode fazer no sistema) e uma **função** (onde atua no fluxo do chamado).

**Operador**: visualiza todos os chamados, filtra por situação, por criador e por usuário atribuído, e cria chamados.

**Administrador**: tudo o que o operador faz, e ainda:
- cria, altera e exclui usuários (não pode excluir a si mesmo nem usuários ligados a chamados);
- altera (título, descrição, situação, atribuído) e exclui chamados.

**Fluxo do chamado**: `Cliente → Analista → Desenvolvedor → Testador → Cliente`

- O chamado é aberto na etapa *Cliente*, atribuído ao cliente solicitante, com situação *Aberto*.
- Na tela de alteração, o botão **"Encaminhar para …"** avança a etapa. O combo "Atribuído a" passa a listar
  só os usuários com a função daquela etapa, e a situação é sugerida automaticamente
  (*Em andamento*; ao voltar ao cliente, *Aguardando validação do cliente*). O administrador pode então marcar *Fechado*.
- O serviço não permite atribuir o chamado a um usuário cuja função não corresponda à etapa.

## Estrutura

```
src/main/java/br/edu/chamados
├── SistemaChamadosApplication.java   # sobe o Spring (sem web) e abre o login
├── model/        # entidades JPA: Usuario, Chamado + enums Perfil, Funcao, Situacao
├── repository/   # Spring Data JPA (filtros dos chamados em ChamadoRepository)
├── service/      # regras de negócio e permissões
├── config/       # DadosIniciais: usuários e chamados de exemplo
└── ui/           # telas Swing: Login, Principal, Chamado, Usuários
```

As senhas são guardadas como hash SHA-256. Os testes (`mvn test`) usam um H2 em memória.
