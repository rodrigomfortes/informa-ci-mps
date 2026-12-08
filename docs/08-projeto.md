# Projeto detalhado — modelo C4, classes de projeto e padrões

> Diferente do diagrama de **análise** ([`05-analise.md`](05-analise.md)), que é conceitual e muda pouco, o diagrama de classes de **projeto** reflete o código e é atualizado em toda sprint (ver [cronograma](00-entregas.md)). No Projeto Final, o projeto passa a ser descrito pelo **modelo C4**, do sistema inteiro até as classes.

## 1. Divisão de pacotes

```text
src/main/java/informaci/
├── Aplicacao.java         ← ponto de entrada: pergunta o armazenamento (TipoDeArmazenamento),
│                            obtém a fábrica de repositórios e inicializa a fachada com ela
├── fronteira/             ← telas de console (TelaPrincipal, TelaDeUsuarios, TelaDePublicacoes)
├── controle/              ← fachada única (FacadeSingletonController), comandos e invocador,
│                            gerentes dos casos de uso, notificador e observadores (acessos e
│                            auditoria), estratégias de busca, gerador do relatório de acessos,
│                            contratos dos repositórios, da fábrica abstrata e do log, e
│                            exceções de regra de negócio
├── entidade/              ← Usuario e a sua situação (ativa ou bloqueada), Papel, Publicacao e o
│                            memento, Categoria, registros de acesso e de auditoria,
│                            validadores (nome, e-mail, login, senha) e exceções de validação
├── log/                   ← JulLogAdapter: adapta java.util.logging ao ServicoDeLog do controle
│                            (infra; padrão Adapter, ADR-0004)
└── persistencia/          ← repositórios de usuários, publicações, acessos e auditoria (memória e
                             arquivo binário), fábricas concretas
                             (FabricaDeRepositoriosEmMemoria/EmArquivo), TipoDeArmazenamento,
                             ArquivoBinario e PersistenciaException
src/test/java/informaci/   ← mesma estrutura; testes JUnit por cenário das specs
```

| Pacote do projeto | Camada sugerida pela disciplina |
|---|---|
| `fronteira` | `ui` |
| `controle`, `entidade` | `business` (`control`, `model`, `exception`) |
| `persistencia` | `infra` |

**Regra de dependência:** `fronteira` → `controle` → `entidade` ← `persistencia`. As interfaces dos repositórios (`UsuarioRepositorio`, `PublicacaoRepositorio`, `RegistroDeAcessoRepositorio` e `AuditoriaRepositorio`) foram declaradas em `controle`, e não em `persistencia`: assim as regras de negócio não importam nenhuma classe de armazenamento, e é a persistência que depende delas (NF-MAN-01, [ADR-0001](07-arquitetura/adr/0001-persistencia-substituivel.md)). A fronteira conversa apenas com a `FacadeSingletonController` ([ADR-0002](07-arquitetura/adr/0002-fachada-unica.md)). Só `Aplicacao` conhece todas as camadas, porque é ela que escolhe o tipo de armazenamento; quem cria os repositórios concretos são as fábricas ([ADR-0003](07-arquitetura/adr/0003-repository-e-fabrica-de-repositorios.md)).

## 2. Modelo C4

O [modelo C4](https://c4model.com/) descreve o software em quatro níveis de zoom, cada um detalhando uma caixa do nível anterior:

| Nível | Pergunta que responde | Onde |
|---|---|---|
| 1. Contexto | Quem usa o Informa CI e para quê? | [2.1](#21-nível-1--contexto) |
| 2. Contêineres | Que partes executáveis e de dados formam o sistema? | [2.2](#22-nível-2--contêineres) |
| 3. Componentes | Como a aplicação se divide por dentro? | [2.3](#23-nível-3--componentes) |
| 4. Código | Quais classes implementam cada componente e quais padrões elas formam? | [seção 3](#3-diagrama-de-classes-de-projeto) |

### 2.1 Nível 1 — Contexto

O Informa CI é um sistema único usado pelos quatro atores do [diagrama de casos de uso](04-casos-de-uso/README.md). Ele não depende de nenhum sistema externo.

```mermaid
C4Context
    title Nível 1 — Contexto do Informa CI
    Person(visitante, "Visitante", "Consulta e busca publicações, sem conta")
    Person(membro, "Membro do CI", "Aluno ou servidor do Centro de Informática")
    Person(publicador, "Publicador", "Coordenação, laboratório ou entidade estudantil")
    Person(admin, "Administrador", "Gerencia as contas dos membros")
    System(informaci, "Informa CI", "Usuários, Módulo de Notícias, auditoria e relatório de acessos")
    Rel(visitante, informaci, "Consulta o feed e busca publicações")
    Rel(membro, informaci, "Consulta o feed e busca publicações")
    Rel(publicador, informaci, "Publica, edita, remove e desfaz a última edição")
    Rel(admin, informaci, "Gerencia e bloqueia usuários, consulta a auditoria e gera relatórios")
    UpdateLayoutConfig($c4ShapeInRow="4", $c4BoundaryInRow="1")
```

### 2.2 Nível 2 — Contêineres

Uma única aplicação Java de console, que guarda os dados em memória ou em arquivos binários (escolha feita ao iniciar) e escreve o log e os relatórios em arquivos.

```mermaid
C4Container
    title Nível 2 — Contêineres do Informa CI
    Person(usuario, "Usuário", "Visitante, Membro, Publicador ou Administrador")
    System_Boundary(sistema, "Informa CI") {
        Container(app, "Aplicação de console", "Java 21", "Menus de texto, regras de negócio e padrões de projeto")
        ContainerDb(dados, "Arquivos de dados", "Serialização Java", "usuarios.bin, publicacoes.bin, acessos.bin e auditoria.bin")
        Container(log, "Arquivo de log", "java.util.logging", "informaci.log")
        Container(relatorio, "Relatório de acessos", "HTML ou PDF", "relatorio-de-acessos.html ou .pdf")
    }
    Rel(usuario, app, "Escolhe opções e digita dados", "terminal")
    Rel(app, dados, "Lê ao iniciar e grava a cada alteração", "só no armazenamento em arquivo")
    Rel(app, log, "Registra eventos e falhas")
    Rel(app, relatorio, "Gera sob demanda")
    UpdateLayoutConfig($c4ShapeInRow="2", $c4BoundaryInRow="1")
```

### 2.3 Nível 3 — Componentes

A aplicação é dividida nos pacotes da [seção 1](#1-divisão-de-pacotes), que correspondem às camadas da disciplina (`ui`, `business` e `infra`). A fronteira só conversa com a fachada, e a persistência e o log dependem dos contratos declarados no controle, nunca o contrário.

```mermaid
C4Component
    title Nível 3 — Componentes da aplicação de console
    Person(usuario, "Usuário")
    Container_Boundary(app, "Aplicação de console") {
        Component(aplicacao, "Aplicacao", "Ponto de entrada", "Escolhe o armazenamento, cria o log e inicializa a fachada")
        Component(fronteira, "fronteira", "ui", "Telas de console: principal, usuários e publicações")
        Component(controle, "controle", "business", "Fachada, comandos, gerentes, observadores, buscas e relatório")
        Component(entidade, "entidade", "business", "Usuário e situação, publicação e memento, registros e validadores")
        Component(persistencia, "persistencia", "infra", "Repositórios em memória e em arquivo e as fábricas")
        Component(logc, "log", "infra", "JulLogAdapter")
    }
    ContainerDb(dados, "Arquivos de dados", "Serialização Java")
    Container(arquivolog, "Arquivo de log", "informaci.log")
    Rel(usuario, fronteira, "Usa")
    Rel(aplicacao, fronteira, "Abre a tela principal")
    Rel(aplicacao, controle, "inicializar(fábrica, log)")
    Rel(fronteira, controle, "Chama só a fachada")
    Rel(controle, entidade, "Cria e consulta")
    Rel(persistencia, controle, "Implementa os repositórios e a fábrica")
    Rel(logc, controle, "Implementa o ServicoDeLog")
    Rel(persistencia, dados, "Lê e grava")
    Rel(logc, arquivolog, "Escreve")
    UpdateLayoutConfig($c4ShapeInRow="3", $c4BoundaryInRow="1")
```

| Componente | Responsabilidade | Padrões |
|---|---|---|
| `Aplicacao` | Raiz de composição: a única classe que conhece todas as camadas | Cliente do Factory Method e do Singleton |
| `fronteira` | Coletar dados, chamar a fachada e traduzir exceções em mensagens (NF-USA-01) | Cliente do Facade; escolhe a estratégia de busca |
| `controle` | Regras de negócio e contratos com a infra | Singleton, Facade, Command, Observer, Strategy, Template Method, Abstract Factory (contrato), Repository (contrato), Adapter (alvo), Memento (zelador) |
| `entidade` | Dados sempre válidos, validados na construção | State, Memento (originador e memento) |
| `persistencia` | Guardar e ler as entidades | Repository, Abstract Factory, Factory Method |
| `log` | Adaptar a biblioteca de log | Adapter |

## 3. Diagrama de classes de projeto

### Estado atual: Sprint 4 — camadas business e infra separadas (S4.1)

Refaz o diagrama da Sprint 3 agrupando as classes nas camadas da disciplina (`ui`, `business`, `infra`) e tornando explícita a comunicação entre **business** e **infra** para as duas entidades do projeto, `Usuario` e `Publicacao`.

**Visão por camadas**

```mermaid
flowchart LR
    subgraph ui["ui · pacote fronteira"]
        T["TelaPrincipal<br/>TelaDeUsuarios<br/>TelaDePublicacoes"]
    end
    subgraph business["business · pacotes controle + entidade"]
        F["FacadeSingletonController"]
        G["GerenciadorDeUsuarios<br/>GerenciadorDePublicacoes"]
        P["«interface»<br/>UsuarioRepositorio<br/>PublicacaoRepositorio"]
        AF["«interface»<br/>FabricaDeRepositorios"]
        E["Usuario · Publicacao"]
        F --> G --> P
        F -->|pede os repositórios| AF
        AF -.->|cria| P
        G --> E
        P -.->|armazena| E
    end
    subgraph infra["infra · pacote persistencia"]
        R["UsuarioRepositorioEmMemoria / EmArquivo<br/>PublicacaoRepositorioEmMemoria / EmArquivo<br/>ArquivoBinario · PersistenciaException"]
        FC["FabricaDeRepositoriosEmMemoria<br/>FabricaDeRepositoriosEmArquivo"]
        TA["«enum» TipoDeArmazenamento"]
        TA -->|criarFabrica| FC
        FC -->|cria| R
    end
    T --> F
    R -. "implementa" .-> P
    FC -. "implementa" .-> AF
    R -.->|usa| E
```

**Como as camadas se comunicam**

| Entidade | Business (usa) | Contrato entre as camadas | Infra (implementa) |
|---|---|---|---|
| `Usuario` | `GerenciadorDeUsuarios` | `UsuarioRepositorio` | `UsuarioRepositorioEmMemoria`, `UsuarioRepositorioEmArquivo` |
| `Publicacao` | `GerenciadorDePublicacoes` | `PublicacaoRepositorio` | `PublicacaoRepositorioEmMemoria`, `PublicacaoRepositorioEmArquivo` |

- **business → infra:** nenhuma classe de `business` referencia uma classe de `infra`. Os gerentes só enxergam a interface do repositório (que pertence a `business.controle`).
- **infra → business:** `infra` implementa as interfaces e manipula as entidades (`Usuario`, `Publicacao`); é a única direção de dependência entre as camadas (inversão de dependência, [ADR-0001](07-arquitetura/adr/0001-persistencia-substituivel.md)).
- **Detalhes de armazenamento** (`ArquivoBinario`, `IOException`, `PersistenciaException`) ficam inteiramente em `infra`; `business` não precisa conhecê-los.
- **Criação dos repositórios (Abstract Factory + Factory Method):** a fachada recebe uma `FabricaDeRepositorios` (interface de `business.controle`) e pede a ela o repositório de cada entidade. As fábricas concretas ficam em `infra`, uma por família de armazenamento, e são escolhidas pelo Factory Method `TipoDeArmazenamento.criarFabrica`.
- **`Aplicacao`** é a raiz de composição: o único ponto que conhece as três camadas. Ela só escolhe o `TipoDeArmazenamento` e entrega à fachada a fábrica correspondente, sem instanciar nenhum repositório concreto.

**Diagrama de classes**

```mermaid
classDiagram
    direction TB

    class Aplicacao {
        <<composition root>>
        +main(args)$ void
        -inicializarFachada(Scanner entrada)$ FacadeSingletonController
        -escolherArmazenamento(Scanner entrada)$ TipoDeArmazenamento
    }

    namespace ui.fronteira {
        class TelaPrincipal {
            +executar() void
            -exibirQuantidade() void
            -gerarRelatorioDeAcessos() void
        }
        class TelaDeUsuarios {
            +executar() void
            -adicionar() void
            -listar() void
        }
        class TelaDePublicacoes {
            +executar() void
            -publicar() void
            -exibirFeed() void
            -editar() void
            -remover() void
            -desfazerUltimaEdicao() void
        }
        class Console {
            ~ler(String rotulo) String
            ~escrever(String linha) void
        }
    }

    namespace business.controle {
        class FacadeSingletonController {
            <<Singleton, Facade>>
            -FacadeSingletonController instancia$
            -GerenciadorDeUsuarios usuarios
            -GerenciadorDePublicacoes publicacoes
            -GerenciadorDeAcessos acessos
            -InvocadorDeComandos invocador
            -HistoricoDeEdicaoDePublicacao historicoDeEdicao
            +inicializar(FabricaDeRepositorios fabrica, ServicoDeLog log)$ FacadeSingletonController
            +getInstancia()$ FacadeSingletonController
            +encerrar()$ void
            +adicionarUsuario(nome, email, login, senha, papel) Usuario
            +listarUsuarios() List~Usuario~
            +editarUsuario(UUID id, DadosDoUsuario dados) Usuario
            +removerUsuario(UUID id) void
            +publicar(String emailDoAutor, DadosDaPublicacao dados) Publicacao
            +listarFeed() List~Publicacao~
            +editarPublicacao(UUID id, DadosDaPublicacao dados) Publicacao
            +removerPublicacao(UUID id) void
            +desfazerUltimaEdicaoDePublicacao() Publicacao
            +quantidadeDeUsuarios() int
            +quantidadeDePublicacoes() int
            +quantidadeDeEntidadesCadastradas() int
            +gerarRelatorioDeAcessos(FormatoDeRelatorio formato) byte[]
        }
        class GerenciadorDeUsuarios {
            -UsuarioRepositorio repositorio
            +adicionar(nome, email, login, senha, papel) Usuario
            +listarTodos() List~Usuario~
            +buscarPorEmail(String email) Usuario
            +buscarPorId(UUID id) Usuario
            +editar(UUID id, DadosDoUsuario dados) Usuario
            +remover(UUID id) void
            +quantidade() int
        }
        class GerenciadorDePublicacoes {
            -PublicacaoRepositorio repositorio
            +publicar(Usuario autor, DadosDaPublicacao dados) Publicacao
            +listarFeed() List~Publicacao~
            +buscarPorId(UUID id) Publicacao
            +editar(UUID id, DadosDaPublicacao dados) Publicacao
            +restaurar(MementoDePublicacao memento) Publicacao
            +remover(UUID id) void
            +contarDoAutor(Usuario autor) int
            +atualizarAutor(Usuario autor) void
            +quantidade() int
        }
        class UsuarioRepositorio {
            <<interface · porta da persistência>>
            +salvar(Usuario usuario) void
            +buscarPorId(UUID id) Optional~Usuario~
            +buscarPorEmail(String email) Optional~Usuario~
            +existeComEmail(String email) boolean
            +listarTodos() List~Usuario~
            +remover(UUID id) void
        }
        class PublicacaoRepositorio {
            <<interface · porta da persistência>>
            +salvar(Publicacao publicacao) void
            +buscarPorId(UUID id) Optional~Publicacao~
            +listarTodas() List~Publicacao~
            +remover(UUID id) void
        }
        class FabricaDeRepositorios {
            <<interface · Abstract Factory>>
            +criarRepositorioDeUsuarios() UsuarioRepositorio
            +criarRepositorioDePublicacoes() PublicacaoRepositorio
            +criarRepositorioDeAcessos() RegistroDeAcessoRepositorio
        }
        class ServicoDeLog {
            <<interface · Adapter: Target>>
            +info(String mensagem) void
            +aviso(String mensagem) void
            +erro(String mensagem, Throwable causa) void
        }
        class NullLog {
            <<Null Object>>
        }
        class EmailJaCadastradoException
        class UsuarioNaoEncontradoException
        class UsuarioComPublicacoesException
        class PublicacaoNaoEncontradaException
    }

    namespace business.entidade {
        class Usuario {
            <<Serializable>>
            -UUID id
            -String nome
            -String email
            -String login
            -String senha
            -Papel papel
            +comDados(DadosDoUsuario novosDados) Usuario
        }
        class DadosDoUsuario {
            <<record>>
            nome
            email
            login
            senha
            papel
        }
        class Papel {
            <<enumeration>>
            MEMBRO
            ADMINISTRADOR
            PUBLICADOR
        }
        class Publicacao {
            <<Serializable>>
            -UUID id
            -Usuario autor
            -LocalDateTime dataDePublicacao
            -String titulo
            -String texto
            -Categoria categoria
            -LocalDateTime dataHora
            -String local
            +comDados(DadosDaPublicacao novosDados) Publicacao
            +comAutor(Usuario autor) Publicacao
            +salvarEstado() MementoDePublicacao
            +restaurar(MementoDePublicacao memento) Publicacao
        }
        class DadosDaPublicacao {
            <<record>>
            titulo
            texto
            categoria
            dataHora
            local
        }
        class Categoria {
            <<enumeration>>
            NOTICIA
            EVENTO
            PALESTRA
            COMUNICADO
            +exigeDataELocal() boolean
        }
        class ValidadorDeNome {
            +validar(String nome)$ String
        }
        class ValidadorDeEmail {
            +validar(String email)$ String
            +normalizar(String email)$ String
        }
        class ValidadorDeLogin {
            +validar(String login)$ String
        }
        class ValidadorDeSenha {
            +validar(String senha, String login, String email)$ String
        }
        class NomeInvalidoException
        class EmailInvalidoException
        class LoginInvalidoException
        class SenhaInvalidaException
        class PublicacaoInvalidaException
    }

    namespace infra.log {
        class JulLogAdapter {
            <<Adapter>>
            -Logger logger
            +gravandoEm(String nome, Path arquivo)$ JulLogAdapter
        }
        class Logger {
            <<java.util.logging · Adaptee>>
        }
    }

    namespace infra.persistencia {
        class UsuarioRepositorioEmMemoria
        class UsuarioRepositorioEmArquivo {
            -Path arquivo
        }
        class PublicacaoRepositorioEmMemoria
        class PublicacaoRepositorioEmArquivo {
            -Path arquivo
        }
        class ArquivoBinario {
            ~ler(Path arquivo, Class tipo)$ List
            ~gravar(Path arquivo, List objetos)$ void
        }
        class PersistenciaException
        class FabricaDeRepositoriosEmMemoria {
            +criarRepositorioDeUsuarios() UsuarioRepositorio
            +criarRepositorioDePublicacoes() PublicacaoRepositorio
            +criarRepositorioDeAcessos() RegistroDeAcessoRepositorio
        }
        class FabricaDeRepositoriosEmArquivo {
            -Path pasta
            +criarRepositorioDeUsuarios() UsuarioRepositorio
            +criarRepositorioDePublicacoes() PublicacaoRepositorio
            +criarRepositorioDeAcessos() RegistroDeAcessoRepositorio
        }
        class TipoDeArmazenamento {
            <<enumeration · Factory Method>>
            MEMORIA
            ARQUIVO
            +descricao(Path pasta) String
            +criarFabrica(Path pasta) FabricaDeRepositorios
        }
    }

    %% ── ui → business (somente pela fachada) ──
    TelaPrincipal --> TelaDeUsuarios
    TelaPrincipal --> TelaDePublicacoes
    TelaPrincipal --> FacadeSingletonController
    TelaDeUsuarios --> FacadeSingletonController
    TelaDePublicacoes --> FacadeSingletonController
    TelaDeUsuarios --> Console
    TelaDePublicacoes --> Console

    %% ── dentro de business ──
    GerenciadorDeUsuarios --> ServicoDeLog : registra eventos
    GerenciadorDePublicacoes --> ServicoDeLog : registra eventos
    ServicoDeLog <|.. NullLog
    FacadeSingletonController *-- GerenciadorDeUsuarios
    FacadeSingletonController *-- GerenciadorDePublicacoes
    GerenciadorDeUsuarios ..> Usuario : cria
    GerenciadorDePublicacoes ..> Publicacao : cria
    Usuario --> Papel
    Publicacao "*" --> "1" Usuario : autor
    Publicacao --> Categoria
    Usuario ..> DadosDoUsuario : valida
    Publicacao ..> DadosDaPublicacao : valida
    Usuario ..> ValidadorDeNome
    Usuario ..> ValidadorDeEmail
    Usuario ..> ValidadorDeLogin
    Usuario ..> ValidadorDeSenha
    GerenciadorDeUsuarios ..> ValidadorDeEmail : normalizar
    ValidadorDeNome ..> NomeInvalidoException : lança
    ValidadorDeEmail ..> EmailInvalidoException : lança
    ValidadorDeLogin ..> LoginInvalidoException : lança
    ValidadorDeSenha ..> SenhaInvalidaException : lança
    Publicacao ..> PublicacaoInvalidaException : lança
    GerenciadorDeUsuarios ..> EmailJaCadastradoException : lança
    GerenciadorDeUsuarios ..> UsuarioNaoEncontradoException : lança
    GerenciadorDePublicacoes ..> PublicacaoNaoEncontradaException : lança
    FacadeSingletonController ..> UsuarioComPublicacoesException : lança

    %% ── business → infra: SOMENTE através das interfaces (porta) ──
    GerenciadorDeUsuarios --> UsuarioRepositorio : usa
    GerenciadorDePublicacoes --> PublicacaoRepositorio : usa
    UsuarioRepositorio ..> Usuario : armazena
    PublicacaoRepositorio ..> Publicacao : armazena

    %% ── infra → business: implementa as portas (inversão de dependência) ──
    UsuarioRepositorio <|.. UsuarioRepositorioEmMemoria
    UsuarioRepositorio <|.. UsuarioRepositorioEmArquivo
    PublicacaoRepositorio <|.. PublicacaoRepositorioEmMemoria
    PublicacaoRepositorio <|.. PublicacaoRepositorioEmArquivo
    UsuarioRepositorioEmArquivo ..> ArquivoBinario
    PublicacaoRepositorioEmArquivo ..> ArquivoBinario
    UsuarioRepositorioEmArquivo ..> PersistenciaException : converte IOException
    PublicacaoRepositorioEmArquivo ..> PersistenciaException : converte IOException

    %% ── criação dos repositórios: Abstract Factory + Factory Method ──
    FacadeSingletonController ..> FabricaDeRepositorios : pede os repositórios
    FabricaDeRepositorios <|.. FabricaDeRepositoriosEmMemoria
    FabricaDeRepositorios <|.. FabricaDeRepositoriosEmArquivo
    FabricaDeRepositoriosEmMemoria ..> UsuarioRepositorioEmMemoria : cria
    FabricaDeRepositoriosEmMemoria ..> PublicacaoRepositorioEmMemoria : cria
    FabricaDeRepositoriosEmArquivo ..> UsuarioRepositorioEmArquivo : cria
    FabricaDeRepositoriosEmArquivo ..> PublicacaoRepositorioEmArquivo : cria
    TipoDeArmazenamento ..> FabricaDeRepositoriosEmMemoria : MEMORIA cria
    TipoDeArmazenamento ..> FabricaDeRepositoriosEmArquivo : ARQUIVO cria

    %% ── composition root: único ponto que conhece as três camadas ──
    Aplicacao ..> TelaPrincipal : cria
    Aplicacao ..> TipoDeArmazenamento : escolhe
    Aplicacao ..> FacadeSingletonController : inicializa com a fábrica e o log
    Aplicacao ..> JulLogAdapter : cria (gravando em informaci.log)

    %% ── Adapter: infra adapta a biblioteca de log ao contrato de business ──
    ServicoDeLog <|.. JulLogAdapter : Adapter
    JulLogAdapter --> Logger : adapta

    %% ── Relatório de acessos (RF12, RF13) e Template Method ──
    namespace business.controle {
        class GerenciadorDeAcessos {
            -RegistroDeAcessoRepositorio repositorio
            -ServicoDeLog log
            -Clock relogio
            +registrar(TipoDeOperacao operacao, String login) void
            +calcularEstatisticas() EstatisticasDeAcesso
        }
        class RegistroDeAcessoRepositorio {
            <<interface · porta da persistência>>
            +salvar(RegistroDeAcesso registro) void
            +listarTodos() List~RegistroDeAcesso~
        }
        class EstatisticasDeAcesso {
            <<record>>
            +LocalDateTime geradoEm
            +long total
            +Map porOperacao
            +SortedMap porDia
            +List usuariosMaisAtivos
            +calcular(List registros, LocalDateTime geradoEm)$ EstatisticasDeAcesso
        }
        class FormatoDeRelatorio {
            <<enumeration>>
            HTML
            PDF
            +getNome() String
            +criarGerador()* GeradorDeRelatorioDeAcessos
        }
        class GeradorDeRelatorioDeAcessos {
            <<abstract · Template Method>>
            +gerar(EstatisticasDeAcesso estatisticas) byte[]
            +extensao()* String
            #iniciarDocumento(String titulo)* void
            #escreverParagrafo(String texto)* void
            #escreverTabela(String titulo, List cabecalho, List linhas)* void
            #concluirDocumento()* byte[]
        }
        class RelatorioDeAcessosEmHtml {
            +extensao() String
            #iniciarDocumento(String titulo) void
            #escreverParagrafo(String texto) void
            #escreverTabela(String titulo, List cabecalho, List linhas) void
            #concluirDocumento() byte[]
        }
        class RelatorioDeAcessosEmPdf {
            +extensao() String
            #iniciarDocumento(String titulo) void
            #escreverParagrafo(String texto) void
            #escreverTabela(String titulo, List cabecalho, List linhas) void
            #concluirDocumento() byte[]
        }
    }

    namespace business.entidade {
        class RegistroDeAcesso {
            <<record · Serializable>>
            +LocalDateTime momento
            +TipoDeOperacao operacao
            +String login
            +usuario() Optional~String~
        }
        class TipoDeOperacao {
            <<enumeration>>
            CADASTRO_DE_USUARIO
            LISTAGEM_DE_USUARIOS
            EDICAO_DE_USUARIO
            REMOCAO_DE_USUARIO
            PUBLICACAO
            CONSULTA_AO_FEED
            EDICAO_DE_PUBLICACAO
            REMOCAO_DE_PUBLICACAO
            +getDescricao() String
        }
    }

    namespace infra.persistencia {
        class RegistroDeAcessoRepositorioEmMemoria {
            +salvar(RegistroDeAcesso registro) void
            +listarTodos() List~RegistroDeAcesso~
        }
        class RegistroDeAcessoRepositorioEmArquivo {
            -Path arquivo
            +salvar(RegistroDeAcesso registro) void
            +listarTodos() List~RegistroDeAcesso~
        }
    }

    note for GeradorDeRelatorioDeAcessos "Template Method: gerar() é final e fixa as seções e a ordem"

    FacadeSingletonController --> GerenciadorDeAcessos : registra cada operação
    FacadeSingletonController ..> FormatoDeRelatorio : escolhe o gerador
    TelaPrincipal ..> FormatoDeRelatorio : lê o formato
    GerenciadorDeAcessos --> RegistroDeAcessoRepositorio : usa
    GerenciadorDeAcessos --> ServicoDeLog : registra falhas
    GerenciadorDeAcessos ..> EstatisticasDeAcesso : calcula
    GerenciadorDeAcessos ..> RegistroDeAcesso : cria
    RegistroDeAcesso --> TipoDeOperacao
    RegistroDeAcessoRepositorio ..> RegistroDeAcesso : armazena
    RegistroDeAcessoRepositorio <|.. RegistroDeAcessoRepositorioEmMemoria
    RegistroDeAcessoRepositorio <|.. RegistroDeAcessoRepositorioEmArquivo
    RegistroDeAcessoRepositorioEmArquivo ..> ArquivoBinario
    RegistroDeAcessoRepositorioEmArquivo ..> PersistenciaException : converte IOException
    FormatoDeRelatorio ..> GeradorDeRelatorioDeAcessos : cria
    GeradorDeRelatorioDeAcessos ..> EstatisticasDeAcesso : lê
    GeradorDeRelatorioDeAcessos <|-- RelatorioDeAcessosEmHtml : Template Method
    GeradorDeRelatorioDeAcessos <|-- RelatorioDeAcessosEmPdf : Template Method

    %% ── Command: cada operação da fachada é um comando executado pelo invocador ──
    namespace business.controle {
        class Comando~R~ {
            <<interface · Command>>
            +executar() R
        }
        class InvocadorDeComandos {
            <<Invoker>>
            +executar(Comando~R~ comando) R
        }
        class AdicionarUsuarioComando {
            +executar() Usuario
        }
        class ListarUsuariosComando {
            +executar() List~Usuario~
        }
        class EditarUsuarioComando {
            +executar() Usuario
        }
        class RemoverUsuarioComando {
            +executar() Void
        }
        class PublicarComando {
            +executar() Publicacao
        }
        class ListarFeedComando {
            +executar() List~Publicacao~
        }
        class EditarPublicacaoComando {
            +executar() Publicacao
        }
        class RemoverPublicacaoComando {
            +executar() Void
        }
        class GerarRelatorioDeAcessosComando {
            +executar() byte[]
        }
        class QuantidadeDeUsuariosComando {
            +executar() Integer
        }
        class QuantidadeDePublicacoesComando {
            +executar() Integer
        }
        class QuantidadeDeEntidadesCadastradasComando {
            +executar() Integer
        }
    }

    FacadeSingletonController --> InvocadorDeComandos : entrega os comandos
    FacadeSingletonController ..> Comando : cria com os parâmetros
    InvocadorDeComandos ..> Comando : executa
    Comando <|.. AdicionarUsuarioComando
    Comando <|.. ListarUsuariosComando
    Comando <|.. EditarUsuarioComando
    Comando <|.. RemoverUsuarioComando
    Comando <|.. PublicarComando
    Comando <|.. ListarFeedComando
    Comando <|.. EditarPublicacaoComando
    Comando <|.. RemoverPublicacaoComando
    Comando <|.. GerarRelatorioDeAcessosComando
    Comando <|.. QuantidadeDeUsuariosComando
    Comando <|.. QuantidadeDePublicacoesComando
    Comando <|.. QuantidadeDeEntidadesCadastradasComando
    AdicionarUsuarioComando ..> GerenciadorDeUsuarios : receptor
    PublicarComando ..> GerenciadorDePublicacoes : receptor
    GerarRelatorioDeAcessosComando ..> FormatoDeRelatorio : escolhe o gerador
    note for InvocadorDeComandos "Command: os comandos guardam os parâmetros e chamam os gerentes (receptores)"

    %% ── Memento: desfazer a última edição de publicação ──
    namespace business.entidade {
        class MementoDePublicacao {
            <<Memento>>
            -UUID idDaPublicacao
            -DadosDaPublicacao dados
            +getIdDaPublicacao() UUID
            ~getDados() DadosDaPublicacao
        }
    }

    namespace business.controle {
        class HistoricoDeEdicaoDePublicacao {
            <<Caretaker>>
            -MementoDePublicacao ultimaEdicao
            +guardar(MementoDePublicacao memento) void
            +ultimaEdicao() Optional~MementoDePublicacao~
            +descartar() void
            +descartarSeFor(UUID idDaPublicacao) void
        }
        class DesfazerEdicaoDePublicacaoComando {
            +executar() Publicacao
        }
        class NadaParaDesfazerException
    }

    note for Publicacao "Memento: originador (salvarEstado e restaurar)"

    Publicacao ..> MementoDePublicacao : cria e restaura
    MementoDePublicacao --> DadosDaPublicacao : estado guardado
    HistoricoDeEdicaoDePublicacao o-- MementoDePublicacao : guarda a última
    FacadeSingletonController --> HistoricoDeEdicaoDePublicacao
    Comando <|.. DesfazerEdicaoDePublicacaoComando
    EditarPublicacaoComando ..> HistoricoDeEdicaoDePublicacao : guarda o estado anterior
    RemoverPublicacaoComando ..> HistoricoDeEdicaoDePublicacao : esquece a publicação removida
    DesfazerEdicaoDePublicacaoComando ..> HistoricoDeEdicaoDePublicacao : pede a última edição
    DesfazerEdicaoDePublicacaoComando ..> GerenciadorDePublicacoes : receptor
    DesfazerEdicaoDePublicacaoComando ..> NadaParaDesfazerException : lança
    GerenciadorDePublicacoes ..> MementoDePublicacao : restaura
```

> Para não poluir o diagrama, só dois comandos mostram a ligação com o receptor: cada comando usa os gerentes da operação (`GerenciadorDeUsuarios`, `GerenciadorDePublicacoes` e `GerenciadorDeAcessos`, que registra o acesso). Também foram omitidas as superclasses das exceções: `NomeInvalidoException`, `EmailInvalidoException`, `LoginInvalidoException`, `SenhaInvalidaException` e `PublicacaoInvalidaException` estendem `IllegalArgumentException`; as demais estendem `RuntimeException`.

**Tratamento das exceções** (`TelaDeUsuarios` e `TelaDePublicacoes`): cada exceção vira uma mensagem para o usuário, e o sistema continua em execução (NF-USA-01, NF-CON-01).

| Exceção | Lançada por | Mensagem exibida |
|---|---|---|
| `NomeInvalidoException` | `ValidadorDeNome` (RF01) | "Não foi possível adicionar: …" |
| `EmailInvalidoException` | `ValidadorDeEmail` (RF01) | "Não foi possível adicionar: …" |
| `LoginInvalidoException` | `ValidadorDeLogin` (RF02) | "Login inválido: …" |
| `SenhaInvalidaException` | `ValidadorDeSenha` (RF03) | "Senha inválida: …" |
| `EmailJaCadastradoException` | `GerenciadorDeUsuarios` (RF01) | "Não foi possível adicionar: …" |
| `PublicacaoInvalidaException` | `Publicacao` | "Publicação inválida: …" |
| `UsuarioNaoEncontradoException` | `GerenciadorDeUsuarios` (autor da publicação) | "Não foi possível publicar: …" |
| `UsuarioComPublicacoesException` | `FacadeSingletonController` (RF11) | "Não foi possível remover: …" |
| `PublicacaoNaoEncontradaException` | `GerenciadorDePublicacoes` | "Não foi possível editar: …" / "Não foi possível remover: …" / "Não foi possível desfazer: …" |
| `NadaParaDesfazerException` | `DesfazerEdicaoDePublicacaoComando` (RF14) | "Não há edição de publicação para desfazer." |
| `PersistenciaException` | repositórios em arquivo | Ao gravar: "Falha ao armazenar …". Ao ler, na inicialização: a mensagem é exibida e `Aplicacao` pergunta de novo o armazenamento. Se a gravação falhar, a cópia em memória volta ao estado anterior |

## 4. Padrões de projeto utilizados

Preencha uma linha por padrão aplicado. Cada padrão relevante também tem um ADR.

| Padrão | Sprint | Classes participantes (papel no padrão) | Problema que resolve no projeto | ADR |
|---|---|---|---|---|
| Singleton | S3 | `FacadeSingletonController` (Singleton: construtor privado, `instancia` estática, `inicializar` e `getInstancia`) | Garante que todas as telas usem os mesmos gerentes e os mesmos dados. Como o armazenamento só é escolhido ao iniciar, a instância é criada por `inicializar` e não de forma preguiçosa | [ADR-0002](07-arquitetura/adr/0002-fachada-unica.md) |
| Facade | S3 | `FacadeSingletonController` (fachada); `GerenciadorDeUsuarios`, `GerenciadorDePublicacoes` (subsistema); `TelaPrincipal`, `TelaDeUsuarios`, `TelaDePublicacoes` (clientes) | A fronteira depende de uma única classe da camada de negócio, que também combina gerentes quando a operação envolve duas entidades (publicar em nome de um usuário, contar as entidades cadastradas) | [ADR-0002](07-arquitetura/adr/0002-fachada-unica.md) |
| Repository | S2–S4 | `UsuarioRepositorio`, `PublicacaoRepositorio` (repositório: interface em `business.controle`); `UsuarioRepositorioEmMemoria`, `UsuarioRepositorioEmArquivo`, `PublicacaoRepositorioEmMemoria`, `PublicacaoRepositorioEmArquivo` (implementações em `infra`); `GerenciadorDeUsuarios`, `GerenciadorDePublicacoes` (clientes) | Separa a camada business da infra para as duas entidades: os gerentes salvam, buscam, listam e removem `Usuario` e `Publicacao` como se fosse uma coleção, sem saber se os dados estão em memória ou em arquivo binário | [ADR-0001](07-arquitetura/adr/0001-persistencia-substituivel.md), [ADR-0003](07-arquitetura/adr/0003-repository-e-fabrica-de-repositorios.md) |
| Abstract Factory | S4 | `FabricaDeRepositorios` (fábrica abstrata, em `business.controle`); `FabricaDeRepositoriosEmMemoria`, `FabricaDeRepositoriosEmArquivo` (fábricas concretas, em `infra`); `UsuarioRepositorio`, `PublicacaoRepositorio`, `RegistroDeAcessoRepositorio` (produtos abstratos); repositórios em memória e em arquivo (produtos concretos); `FacadeSingletonController` (cliente) | Cria juntos os repositórios de todas as entidades com o mesmo tipo de armazenamento, impedindo misturar, por exemplo, usuários em arquivo com publicações em memória. A fachada recebe a fábrica e não conhece nenhum repositório concreto | [ADR-0003](07-arquitetura/adr/0003-repository-e-fabrica-de-repositorios.md) |
| Factory Method | S4 | `TipoDeArmazenamento` (criador: método abstrato `criarFabrica`); constantes `MEMORIA` e `ARQUIVO` (criadores concretos, cada uma sobrescreve `criarFabrica`); `FabricaDeRepositorios` (produto); `Aplicacao` (cliente) | Seleciona o tipo de repositório a partir da opção escolhida no menu, sem `switch` com `new` concretos em `Aplicacao`. O menu é montado a partir das constantes do enum, então um novo armazenamento só exige uma constante e uma fábrica | [ADR-0003](07-arquitetura/adr/0003-repository-e-fabrica-de-repositorios.md) |
| Adapter | S4 | `ServicoDeLog` (Target, em `business.controle`); `JulLogAdapter` (Adapter, em `infra.log`); `java.util.logging.Logger` (Adaptee); `GerenciadorDeUsuarios`, `GerenciadorDePublicacoes`, `GerenciadorDeAcessos` (clientes); `NullLog` (implementação nula) | Os gerentes registram eventos de negócio sem conhecer a biblioteca de log: trocar o JUL por outra lib é escrever outro adapter. O log vai para o arquivo `informaci.log`, sem se misturar com os menus do console | [ADR-0004](07-arquitetura/adr/0004-adapter-servico-de-log.md) |
| Template Method | S4 | `GeradorDeRelatorioDeAcessos` (classe abstrata, em `business.controle`: método-modelo `final` `gerar` e os passos abstratos `iniciarDocumento`, `escreverParagrafo`, `escreverTabela`, `concluirDocumento`); `RelatorioDeAcessosEmHtml`, `RelatorioDeAcessosEmPdf` (classes concretas); `FormatoDeRelatorio` (escolhe o gerador); `FacadeSingletonController` (cliente) | O método-modelo fixa as seções do relatório de estatísticas de acesso e a ordem delas, e as subclasses só decidem como cada parte é escrita no seu formato. Assim HTML e PDF trazem exatamente as mesmas informações, e um formato novo é só uma subclasse nova. As estatísticas são calculadas antes, em `EstatisticasDeAcesso.calcular` | [ADR-0005](07-arquitetura/adr/0005-template-method-relatorio-de-acessos.md) |
| Command | S5 | `Comando<R>` (Command: interface com `executar()`); `AdicionarUsuarioComando`, `ListarUsuariosComando`, `EditarUsuarioComando`, `RemoverUsuarioComando`, `PublicarComando`, `ListarFeedComando`, `EditarPublicacaoComando`, `RemoverPublicacaoComando`, `GerarRelatorioDeAcessosComando` e os três comandos de quantidade (comandos concretos); `InvocadorDeComandos` (Invoker); `FacadeSingletonController` (cliente: cria cada comando com os parâmetros recebidos); `GerenciadorDeUsuarios`, `GerenciadorDePublicacoes`, `GerenciadorDeAcessos` (receptores) | Cada operação da camada de negócio vira um objeto que guarda os seus parâmetros e sabe se executar. A fachada deixa de conter a lógica das operações e só monta o comando e o entrega ao invocador; uma operação nova é um comando novo. O comando de edição de publicação é também o ponto onde o estado anterior é guardado para o "desfazer" (Memento) | [ADR-0007](07-arquitetura/adr/0007-command-na-fachada.md) |
| Memento | S5 | `Publicacao` (Originator: `salvarEstado` e `restaurar`); `MementoDePublicacao` (Memento: guarda título, texto, categoria, data e local, legíveis só no pacote `entidade`); `HistoricoDeEdicaoDePublicacao` (Caretaker: guarda só a última edição); `EditarPublicacaoComando` (pede o memento antes de editar); `DesfazerEdicaoDePublicacaoComando` e `FacadeSingletonController.desfazerUltimaEdicaoDePublicacao` (desfazer) | Permite desfazer a última edição de publicação (RF14) sem que a camada de controle conheça ou copie os campos da publicação: só a própria `Publicacao` cria e lê o estado guardado. Só a última atualização é guardada, como pede a sprint, e uma edição recusada não a substitui | [ADR-0006](07-arquitetura/adr/0006-memento-desfazer-edicao-de-publicacao.md) |

## 5. Rastreabilidade cenário → teste

Todo cenário de RF01 a RF04 é verificado por pelo menos um teste automatizado (NF-MAN-02).

| Requisito · cenário | Testes |
|---|---|
| RF01 · Cadastro válido | `GerenciadorDeUsuariosTest.deve_adicionar_usuario_quando_dados_sao_validos`, `TelaDeUsuariosTest.deve_adicionar_usuario_quando_dados_sao_validos` |
| RF01 · E-mail já cadastrado | `GerenciadorDeUsuariosTest.deve_rejeitar_email_duplicado_que_difere_apenas_por_maiusculas`, `nao_deve_persistir_usuario_quando_email_esta_duplicado`, `TelaDeUsuariosTest.deve_exibir_mensagem_quando_email_ja_esta_cadastrado` |
| RF01 · E-mail em formato inválido | `UsuarioTest.deve_rejeitar_quando_email_nao_tem_arroba`, `deve_rejeitar_quando_email_nao_tem_dominio` |
| RF01 · Nome vazio | `UsuarioTest.deve_rejeitar_quando_nome_esta_em_branco` |
| RF02 · Login vazio | `UsuarioTest.deve_rejeitar_quando_login_esta_vazio`, `deve_rejeitar_quando_login_esta_em_branco` |
| RF02 · Login com mais de 12 caracteres | `UsuarioTest.deve_rejeitar_quando_login_tem_mais_de_12_caracteres` |
| RF02 · Login com exatamente 12 caracteres | `UsuarioTest.deve_aceitar_login_com_exatamente_12_caracteres` |
| RF02 · Login com números | `UsuarioTest.deve_rejeitar_quando_login_tem_numeros`, `TelaDeUsuariosTest.deve_exibir_mensagem_quando_login_e_invalido` |
| RF03 · Senha vazia | `UsuarioTest.deve_rejeitar_quando_senha_esta_vazia` |
| RF03 · Senha curta | `UsuarioTest.deve_rejeitar_quando_senha_tem_menos_de_8_caracteres` |
| RF03 · Senha longa | `UsuarioTest.deve_rejeitar_quando_senha_tem_mais_de_128_caracteres` |
| RF03 · Senha com poucos tipos de caractere | `UsuarioTest.deve_rejeitar_quando_senha_tem_apenas_um_tipo_de_caractere`, `deve_rejeitar_quando_senha_tem_apenas_dois_tipos_de_caractere` |
| RF03 · Senha com três tipos de caractere | `UsuarioTest.deve_aceitar_senha_com_tres_tipos_de_caractere` |
| RF03 · Senha igual ao login | `UsuarioTest.deve_rejeitar_quando_senha_e_igual_ao_login` |
| RF03 · Senha igual ao e-mail | `UsuarioTest.deve_rejeitar_quando_senha_e_igual_ao_email` |
| RF04 · Listagem com usuários | `GerenciadorDeUsuariosTest.deve_listar_todos_os_usuarios_cadastrados`, `TelaDeUsuariosTest.deve_listar_os_usuarios_cadastrados` |
| RF04 · Nenhum usuário | `TelaDeUsuariosTest.deve_informar_quando_nao_ha_usuarios_cadastrados` |
| NF-SEG-01 · Senha nunca exibida | `UsuarioTest.nao_deve_expor_a_senha_na_representacao_textual` |
| NF-CON-01 · Falha de armazenamento | `UsuarioRepositorioEmArquivoTest.deve_lancar_persistencia_exception_quando_nao_consegue_gravar`, `deve_lancar_persistencia_exception_quando_arquivo_esta_corrompido` |
| NF-CON-02 · Dados preservados | `UsuarioRepositorioEmArquivoTest.deve_manter_os_usuarios_apos_reabrir_o_repositorio` |
