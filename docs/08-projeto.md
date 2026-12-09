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
| 4. Código | Quais classes implementam cada componente e quais padrões elas formam? | [2.4](#24-nível-4--código-diagrama-de-classes-final) |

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

### 2.4 Nível 4 — Código (diagrama de classes final)

O nível de código do C4 mostra as classes de cada componente. Com 91 classes, um diagrama único ficaria ilegível; por isso ele foi dividido em cinco visões, uma por área do sistema. **As cores são as mesmas em todas as visões:** cada classe tem a cor do padrão em que ela tem o papel principal (o texto de cada padrão, na [seção 3](#3-padrões-de-projeto-utilizados), lista também os papéis secundários). Singleton e Facade dividem a mesma cor porque são a mesma classe, a `FacadeSingletonController`. Classes brancas não participam de um padrão como papel principal.

**Legenda de cores**

```mermaid
flowchart LR
    sf["Singleton + Facade"]:::singletonFacade
    rp["Repository"]:::repository
    af["Abstract Factory"]:::abstractFactory
    fm["Factory Method"]:::factoryMethod
    ad["Adapter"]:::adapter
    tm["Template Method"]:::templateMethod
    cm["Command"]:::command
    me["Memento"]:::memento
    ob["Observer"]:::observer
    st["State"]:::state
    sg["Strategy"]:::strategy
    nn["Sem padrão próprio"]
    classDef singletonFacade fill:#F8CECC,stroke:#B85450,stroke-width:2px,color:#000
    classDef command fill:#B0E3E6,stroke:#0E8088,stroke-width:2px,color:#000
    classDef observer fill:#D0CEE2,stroke:#56517E,stroke-width:2px,color:#000
    classDef templateMethod fill:#FFF2CC,stroke:#D6B656,stroke-width:2px,color:#000
    classDef state fill:#E6F5A8,stroke:#6B8E23,stroke-width:2px,color:#000
    classDef memento fill:#F9D1E8,stroke:#B5739D,stroke-width:2px,color:#000
    classDef strategy fill:#E8D3B9,stroke:#8B5A2B,stroke-width:2px,color:#000
    classDef repository fill:#DAE8FC,stroke:#6C8EBF,stroke-width:2px,color:#000
    classDef abstractFactory fill:#D5E8D4,stroke:#82B366,stroke-width:2px,color:#000
    classDef factoryMethod fill:#E1D5E7,stroke:#9673A6,stroke-width:2px,color:#000
    classDef adapter fill:#FFE6CC,stroke:#D79B00,stroke-width:2px,color:#000
```

| Cor | Padrão | Classes com essa cor |
|---|---|---|
| Vermelho | Singleton + Facade | `FacadeSingletonController` |
| Azul | Repository | `UsuarioRepositorio`, `PublicacaoRepositorio`, `RegistroDeAcessoRepositorio`, `AuditoriaRepositorio` e as implementações em memória e em arquivo |
| Verde | Abstract Factory | `FabricaDeRepositorios`, `FabricaDeRepositoriosEmMemoria`, `FabricaDeRepositoriosEmArquivo` |
| Roxo claro | Factory Method | `TipoDeArmazenamento` |
| Laranja | Adapter | `ServicoDeLog`, `JulLogAdapter`, `NullLog`, `Logger` |
| Amarelo | Template Method | `GeradorDeRelatorioDeAcessos`, `RelatorioDeAcessosEmHtml`, `RelatorioDeAcessosEmPdf`, `FormatoDeRelatorio` |
| Azul-piscina | Command | `Comando`, `InvocadorDeComandos` e os 17 comandos concretos |
| Rosa | Memento | `Publicacao`, `MementoDePublicacao`, `HistoricoDeEdicaoDePublicacao` |
| Lilás | Observer | `NotificadorDeOperacoes`, `ObservadorDeOperacoes`, `EventoDeOperacao`, `GerenciadorDeAcessos`, `GerenciadorDeAuditoria` |
| Verde-limão | State | `Usuario`, `SituacaoDoUsuario`, `SituacaoAtiva`, `SituacaoBloqueada` |
| Marrom claro | Strategy | `EstrategiaDeBusca`, `BuscaPorPalavraChave`, `BuscaPorCategoria`, `BuscaPorAutor` |

#### 2.4.1 Fronteira, fachada e comandos

A fronteira só conhece a fachada. Cada operação da fachada cria um comando e o entrega ao invocador; os comandos usam os gerentes (receptores) e, ao concluir, avisam o notificador (visão 2.4.2).

```mermaid
classDiagram
    direction LR
    class Aplicacao {
        +main(String[] args)$
    }
    class TelaPrincipal {
        +executar()
    }
    class TelaDeUsuarios {
        +executar()
    }
    class TelaDePublicacoes {
        +executar()
    }
    class FacadeSingletonController {
        -instancia$ FacadeSingletonController
        +inicializar(FabricaDeRepositorios, ServicoDeLog)$ FacadeSingletonController
        +getInstancia()$ FacadeSingletonController
        +encerrar()$
        +adicionarUsuario(nome, email, login, senha, papel) Usuario
        +editarUsuario(UUID, DadosDoUsuario) Usuario
        +removerUsuario(UUID)
        +bloquearUsuario(UUID) Usuario
        +desbloquearUsuario(UUID) Usuario
        +publicar(String, DadosDaPublicacao) Publicacao
        +listarFeed() List~Publicacao~
        +buscarPublicacoes(EstrategiaDeBusca) List~Publicacao~
        +editarPublicacao(UUID, DadosDaPublicacao) Publicacao
        +desfazerUltimaEdicaoDePublicacao() Publicacao
        +gerarRelatorioDeAcessos(FormatoDeRelatorio) byte[]
        +listarAuditoria() List~RegistroDeAuditoria~
    }
    class InvocadorDeComandos {
        +executar(Comando~R~) R
    }
    class Comando~R~ {
        <<interface>>
        +executar() R
    }
    class AdicionarUsuarioComando
    class ListarUsuariosComando
    class EditarUsuarioComando
    class RemoverUsuarioComando
    class BloquearUsuarioComando
    class DesbloquearUsuarioComando
    class PublicarComando
    class ListarFeedComando
    class BuscarPublicacoesComando
    class EditarPublicacaoComando
    class RemoverPublicacaoComando
    class DesfazerEdicaoDePublicacaoComando
    class GerarRelatorioDeAcessosComando
    class ListarAuditoriaComando
    class QuantidadeDeUsuariosComando
    class QuantidadeDePublicacoesComando
    class QuantidadeDeEntidadesCadastradasComando
    class GerenciadorDeUsuarios
    class GerenciadorDePublicacoes
    class GerenciadorDeAcessos
    class GerenciadorDeAuditoria
    class NotificadorDeOperacoes
    class HistoricoDeEdicaoDePublicacao

    Aplicacao ..> FacadeSingletonController : inicializar
    Aplicacao ..> TelaPrincipal : abre
    TelaPrincipal ..> TelaDeUsuarios : abre
    TelaPrincipal ..> TelaDePublicacoes : abre
    TelaPrincipal --> FacadeSingletonController
    TelaDeUsuarios --> FacadeSingletonController
    TelaDePublicacoes --> FacadeSingletonController
    FacadeSingletonController --> InvocadorDeComandos
    FacadeSingletonController ..> Comando : cria um comando por operação
    InvocadorDeComandos ..> Comando : executa
    Comando <|.. AdicionarUsuarioComando
    Comando <|.. ListarUsuariosComando
    Comando <|.. EditarUsuarioComando
    Comando <|.. RemoverUsuarioComando
    Comando <|.. BloquearUsuarioComando
    Comando <|.. DesbloquearUsuarioComando
    Comando <|.. PublicarComando
    Comando <|.. ListarFeedComando
    Comando <|.. BuscarPublicacoesComando
    Comando <|.. EditarPublicacaoComando
    Comando <|.. RemoverPublicacaoComando
    Comando <|.. DesfazerEdicaoDePublicacaoComando
    Comando <|.. GerarRelatorioDeAcessosComando
    Comando <|.. ListarAuditoriaComando
    Comando <|.. QuantidadeDeUsuariosComando
    Comando <|.. QuantidadeDePublicacoesComando
    Comando <|.. QuantidadeDeEntidadesCadastradasComando
    FacadeSingletonController --> GerenciadorDeUsuarios
    FacadeSingletonController --> GerenciadorDePublicacoes
    FacadeSingletonController --> GerenciadorDeAcessos
    FacadeSingletonController --> GerenciadorDeAuditoria
    FacadeSingletonController --> NotificadorDeOperacoes
    FacadeSingletonController --> HistoricoDeEdicaoDePublicacao

    classDef singletonFacade fill:#F8CECC,stroke:#B85450,stroke-width:2px,color:#000
    classDef command fill:#B0E3E6,stroke:#0E8088,stroke-width:2px,color:#000
    classDef observer fill:#D0CEE2,stroke:#56517E,stroke-width:2px,color:#000
    classDef templateMethod fill:#FFF2CC,stroke:#D6B656,stroke-width:2px,color:#000
    classDef state fill:#E6F5A8,stroke:#6B8E23,stroke-width:2px,color:#000
    classDef memento fill:#F9D1E8,stroke:#B5739D,stroke-width:2px,color:#000
    classDef strategy fill:#E8D3B9,stroke:#8B5A2B,stroke-width:2px,color:#000
    classDef repository fill:#DAE8FC,stroke:#6C8EBF,stroke-width:2px,color:#000
    classDef abstractFactory fill:#D5E8D4,stroke:#82B366,stroke-width:2px,color:#000
    classDef factoryMethod fill:#E1D5E7,stroke:#9673A6,stroke-width:2px,color:#000
    classDef adapter fill:#FFE6CC,stroke:#D79B00,stroke-width:2px,color:#000
    class FacadeSingletonController:::singletonFacade
    class InvocadorDeComandos:::command
    class Comando:::command
    class AdicionarUsuarioComando:::command
    class ListarUsuariosComando:::command
    class EditarUsuarioComando:::command
    class RemoverUsuarioComando:::command
    class BloquearUsuarioComando:::command
    class DesbloquearUsuarioComando:::command
    class PublicarComando:::command
    class ListarFeedComando:::command
    class BuscarPublicacoesComando:::command
    class EditarPublicacaoComando:::command
    class RemoverPublicacaoComando:::command
    class DesfazerEdicaoDePublicacaoComando:::command
    class GerarRelatorioDeAcessosComando:::command
    class ListarAuditoriaComando:::command
    class QuantidadeDeUsuariosComando:::command
    class QuantidadeDePublicacoesComando:::command
    class QuantidadeDeEntidadesCadastradasComando:::command
    class GerenciadorDeAcessos:::observer
    class GerenciadorDeAuditoria:::observer
    class NotificadorDeOperacoes:::observer
    class HistoricoDeEdicaoDePublicacao:::memento
```

#### 2.4.2 Operações observadas, auditoria e relatório de acessos

```mermaid
classDiagram
    direction TB
    class PublicarComando {
        +executar() Publicacao
    }
    class NotificadorDeOperacoes {
        -observadores List~ObservadorDeOperacoes~
        +inscrever(ObservadorDeOperacoes)
        +cancelarInscricao(ObservadorDeOperacoes)
        +notificar(EventoDeOperacao)
    }
    class ObservadorDeOperacoes {
        <<interface>>
        +operacaoConcluida(EventoDeOperacao)
    }
    class EventoDeOperacao {
        <<record>>
        +operacao TipoDeOperacao
        +login String
        +detalhe String
    }
    class GerenciadorDeAcessos {
        +operacaoConcluida(EventoDeOperacao)
        +registrar(TipoDeOperacao, String)
        +calcularEstatisticas() EstatisticasDeAcesso
    }
    class GerenciadorDeAuditoria {
        +operacaoConcluida(EventoDeOperacao)
        +listarRegistros() List~RegistroDeAuditoria~
    }
    class TipoDeOperacao {
        <<enumeration>>
        +getDescricao() String
        +alteraDados() boolean
    }
    class RegistroDeAcesso {
        <<record>>
    }
    class RegistroDeAuditoria {
        <<record>>
    }
    class EstatisticasDeAcesso {
        <<record>>
        +calcular(List~RegistroDeAcesso~, LocalDateTime)$ EstatisticasDeAcesso
    }
    class GerarRelatorioDeAcessosComando {
        +executar() byte[]
    }
    class FormatoDeRelatorio {
        <<enumeration>>
        HTML
        PDF
        +criarGerador()* GeradorDeRelatorioDeAcessos
    }
    class GeradorDeRelatorioDeAcessos {
        <<abstract>>
        +gerar(EstatisticasDeAcesso) byte[]
        +extensao()* String
        #iniciarDocumento(String)*
        #escreverParagrafo(String)*
        #escreverTabela(String, List, List)*
        #concluirDocumento()* byte[]
    }
    class RelatorioDeAcessosEmHtml
    class RelatorioDeAcessosEmPdf

    PublicarComando ..> NotificadorDeOperacoes : notificar (como todos os comandos)
    NotificadorDeOperacoes o-- ObservadorDeOperacoes : avisa na ordem de inscrição
    NotificadorDeOperacoes ..> EventoDeOperacao
    ObservadorDeOperacoes <|.. GerenciadorDeAcessos
    ObservadorDeOperacoes <|.. GerenciadorDeAuditoria
    EventoDeOperacao --> TipoDeOperacao
    GerenciadorDeAcessos ..> RegistroDeAcesso : grava todo evento
    GerenciadorDeAuditoria ..> RegistroDeAuditoria : grava se alteraDados
    GerenciadorDeAcessos ..> EstatisticasDeAcesso : calcula
    GerarRelatorioDeAcessosComando ..> GerenciadorDeAcessos : receptor
    GerarRelatorioDeAcessosComando ..> FormatoDeRelatorio
    FormatoDeRelatorio ..> GeradorDeRelatorioDeAcessos : criarGerador
    GeradorDeRelatorioDeAcessos <|-- RelatorioDeAcessosEmHtml
    GeradorDeRelatorioDeAcessos <|-- RelatorioDeAcessosEmPdf
    GeradorDeRelatorioDeAcessos ..> EstatisticasDeAcesso : lê

    classDef singletonFacade fill:#F8CECC,stroke:#B85450,stroke-width:2px,color:#000
    classDef command fill:#B0E3E6,stroke:#0E8088,stroke-width:2px,color:#000
    classDef observer fill:#D0CEE2,stroke:#56517E,stroke-width:2px,color:#000
    classDef templateMethod fill:#FFF2CC,stroke:#D6B656,stroke-width:2px,color:#000
    classDef state fill:#E6F5A8,stroke:#6B8E23,stroke-width:2px,color:#000
    classDef memento fill:#F9D1E8,stroke:#B5739D,stroke-width:2px,color:#000
    classDef strategy fill:#E8D3B9,stroke:#8B5A2B,stroke-width:2px,color:#000
    classDef repository fill:#DAE8FC,stroke:#6C8EBF,stroke-width:2px,color:#000
    classDef abstractFactory fill:#D5E8D4,stroke:#82B366,stroke-width:2px,color:#000
    classDef factoryMethod fill:#E1D5E7,stroke:#9673A6,stroke-width:2px,color:#000
    classDef adapter fill:#FFE6CC,stroke:#D79B00,stroke-width:2px,color:#000
    class PublicarComando:::command
    class GerarRelatorioDeAcessosComando:::command
    class NotificadorDeOperacoes:::observer
    class ObservadorDeOperacoes:::observer
    class EventoDeOperacao:::observer
    class GerenciadorDeAcessos:::observer
    class GerenciadorDeAuditoria:::observer
    class FormatoDeRelatorio:::templateMethod
    class GeradorDeRelatorioDeAcessos:::templateMethod
    class RelatorioDeAcessosEmHtml:::templateMethod
    class RelatorioDeAcessosEmPdf:::templateMethod
```

#### 2.4.3 Usuários e a situação da conta

```mermaid
classDiagram
    direction LR
    class Usuario {
        -id UUID
        -nome String
        -email String
        -login String
        -senha String
        -papel Papel
        -situacao SituacaoDoUsuario
        +comDados(DadosDoUsuario) Usuario
        +bloquear() Usuario
        +desbloquear() Usuario
        +podePublicar() boolean
        +getSituacao() SituacaoDoUsuario
    }
    class SituacaoDoUsuario {
        <<interface>>
        +bloquear() SituacaoDoUsuario
        +desbloquear() SituacaoDoUsuario
        +podePublicar() boolean
        +getDescricao() String
    }
    class SituacaoAtiva {
        +INSTANCIA$ SituacaoAtiva
    }
    class SituacaoBloqueada {
        +INSTANCIA$ SituacaoBloqueada
    }
    class MudancaDeSituacaoInvalidaException
    class Papel {
        <<enumeration>>
        MEMBRO
        ADMINISTRADOR
        PUBLICADOR
    }
    class DadosDoUsuario {
        <<record>>
    }
    class ValidadorDeNome {
        +validar(String)$ String
    }
    class ValidadorDeEmail {
        +validar(String)$ String
        +normalizar(String)$ String
    }
    class ValidadorDeLogin {
        +validar(String)$ String
    }
    class ValidadorDeSenha {
        +validar(String, String, String)$ String
    }
    class GerenciadorDeUsuarios {
        +adicionar(nome, email, login, senha, papel) Usuario
        +listarTodos() List~Usuario~
        +buscarPorEmail(String) Usuario
        +editar(UUID, DadosDoUsuario) Usuario
        +remover(UUID)
        +bloquear(UUID) Usuario
        +desbloquear(UUID) Usuario
    }
    class UsuarioRepositorio {
        <<interface>>
    }
    class BloquearUsuarioComando
    class DesbloquearUsuarioComando

    Usuario o-- SituacaoDoUsuario : situação atual
    SituacaoDoUsuario <|.. SituacaoAtiva
    SituacaoDoUsuario <|.. SituacaoBloqueada
    SituacaoAtiva ..> SituacaoBloqueada : bloquear()
    SituacaoBloqueada ..> SituacaoAtiva : desbloquear()
    SituacaoDoUsuario ..> MudancaDeSituacaoInvalidaException : pedido inválido
    Usuario --> Papel
    Usuario ..> DadosDoUsuario
    Usuario ..> ValidadorDeNome
    Usuario ..> ValidadorDeEmail
    Usuario ..> ValidadorDeLogin
    Usuario ..> ValidadorDeSenha
    GerenciadorDeUsuarios ..> Usuario
    GerenciadorDeUsuarios --> UsuarioRepositorio
    BloquearUsuarioComando ..> GerenciadorDeUsuarios : receptor
    DesbloquearUsuarioComando ..> GerenciadorDeUsuarios : receptor

    classDef singletonFacade fill:#F8CECC,stroke:#B85450,stroke-width:2px,color:#000
    classDef command fill:#B0E3E6,stroke:#0E8088,stroke-width:2px,color:#000
    classDef observer fill:#D0CEE2,stroke:#56517E,stroke-width:2px,color:#000
    classDef templateMethod fill:#FFF2CC,stroke:#D6B656,stroke-width:2px,color:#000
    classDef state fill:#E6F5A8,stroke:#6B8E23,stroke-width:2px,color:#000
    classDef memento fill:#F9D1E8,stroke:#B5739D,stroke-width:2px,color:#000
    classDef strategy fill:#E8D3B9,stroke:#8B5A2B,stroke-width:2px,color:#000
    classDef repository fill:#DAE8FC,stroke:#6C8EBF,stroke-width:2px,color:#000
    classDef abstractFactory fill:#D5E8D4,stroke:#82B366,stroke-width:2px,color:#000
    classDef factoryMethod fill:#E1D5E7,stroke:#9673A6,stroke-width:2px,color:#000
    classDef adapter fill:#FFE6CC,stroke:#D79B00,stroke-width:2px,color:#000
    class Usuario:::state
    class SituacaoDoUsuario:::state
    class SituacaoAtiva:::state
    class SituacaoBloqueada:::state
    class UsuarioRepositorio:::repository
    class BloquearUsuarioComando:::command
    class DesbloquearUsuarioComando:::command
```

#### 2.4.4 Publicações, desfazer edição e busca

```mermaid
classDiagram
    direction LR
    class Publicacao {
        -id UUID
        -autor Usuario
        -dataDePublicacao LocalDateTime
        -titulo String
        -texto String
        -categoria Categoria
        -dataHora LocalDateTime
        -local String
        +comDados(DadosDaPublicacao) Publicacao
        +comAutor(Usuario) Publicacao
        +salvarEstado() MementoDePublicacao
        +restaurar(MementoDePublicacao) Publicacao
    }
    class MementoDePublicacao {
        -idDaPublicacao UUID
        -dados DadosDaPublicacao
        +getIdDaPublicacao() UUID
    }
    class HistoricoDeEdicaoDePublicacao {
        +guardar(MementoDePublicacao)
        +ultimaEdicao() Optional~MementoDePublicacao~
        +descartar()
        +descartarSeFor(UUID)
    }
    class DadosDaPublicacao {
        <<record>>
    }
    class Categoria {
        <<enumeration>>
        NOTICIA
        EVENTO
        PALESTRA
        COMUNICADO
    }
    class Usuario
    class GerenciadorDePublicacoes {
        +publicar(Usuario, DadosDaPublicacao) Publicacao
        +listarFeed() List~Publicacao~
        +buscar(EstrategiaDeBusca) List~Publicacao~
        +editar(UUID, DadosDaPublicacao) Publicacao
        +restaurar(MementoDePublicacao) Publicacao
        +remover(UUID)
    }
    class PublicacaoRepositorio {
        <<interface>>
    }
    class EstrategiaDeBusca {
        <<interface>>
        +atende(Publicacao) boolean
        +getDescricao() String
    }
    class BuscaPorPalavraChave {
        -palavraChave String
    }
    class BuscaPorCategoria {
        -categoria Categoria
    }
    class BuscaPorAutor {
        -login String
    }
    class TelaDePublicacoes
    class BuscarPublicacoesComando
    class EditarPublicacaoComando
    class DesfazerEdicaoDePublicacaoComando

    Publicacao --> Usuario : autor
    Publicacao --> Categoria
    Publicacao ..> MementoDePublicacao : cria e restaura
    MementoDePublicacao --> DadosDaPublicacao : estado guardado
    HistoricoDeEdicaoDePublicacao o-- MementoDePublicacao : guarda a última
    EditarPublicacaoComando ..> HistoricoDeEdicaoDePublicacao : guarda o estado anterior
    DesfazerEdicaoDePublicacaoComando ..> HistoricoDeEdicaoDePublicacao : pede a última edição
    DesfazerEdicaoDePublicacaoComando ..> GerenciadorDePublicacoes : restaurar
    GerenciadorDePublicacoes --> PublicacaoRepositorio
    GerenciadorDePublicacoes ..> EstrategiaDeBusca : filtra o feed
    EstrategiaDeBusca <|.. BuscaPorPalavraChave
    EstrategiaDeBusca <|.. BuscaPorCategoria
    EstrategiaDeBusca <|.. BuscaPorAutor
    TelaDePublicacoes ..> EstrategiaDeBusca : escolhe e cria
    BuscarPublicacoesComando ..> GerenciadorDePublicacoes : buscar

    classDef singletonFacade fill:#F8CECC,stroke:#B85450,stroke-width:2px,color:#000
    classDef command fill:#B0E3E6,stroke:#0E8088,stroke-width:2px,color:#000
    classDef observer fill:#D0CEE2,stroke:#56517E,stroke-width:2px,color:#000
    classDef templateMethod fill:#FFF2CC,stroke:#D6B656,stroke-width:2px,color:#000
    classDef state fill:#E6F5A8,stroke:#6B8E23,stroke-width:2px,color:#000
    classDef memento fill:#F9D1E8,stroke:#B5739D,stroke-width:2px,color:#000
    classDef strategy fill:#E8D3B9,stroke:#8B5A2B,stroke-width:2px,color:#000
    classDef repository fill:#DAE8FC,stroke:#6C8EBF,stroke-width:2px,color:#000
    classDef abstractFactory fill:#D5E8D4,stroke:#82B366,stroke-width:2px,color:#000
    classDef factoryMethod fill:#E1D5E7,stroke:#9673A6,stroke-width:2px,color:#000
    classDef adapter fill:#FFE6CC,stroke:#D79B00,stroke-width:2px,color:#000
    class Publicacao:::memento
    class MementoDePublicacao:::memento
    class HistoricoDeEdicaoDePublicacao:::memento
    class Usuario:::state
    class PublicacaoRepositorio:::repository
    class EstrategiaDeBusca:::strategy
    class BuscaPorPalavraChave:::strategy
    class BuscaPorCategoria:::strategy
    class BuscaPorAutor:::strategy
    class BuscarPublicacoesComando:::command
    class EditarPublicacaoComando:::command
    class DesfazerEdicaoDePublicacaoComando:::command
```

#### 2.4.5 Persistência e log

```mermaid
classDiagram
    direction TB
    class Aplicacao
    class FacadeSingletonController
    class TipoDeArmazenamento {
        <<enumeration>>
        MEMORIA
        ARQUIVO
        +descricao(Path)* String
        +criarFabrica(Path)* FabricaDeRepositorios
    }
    class FabricaDeRepositorios {
        <<interface>>
        +criarRepositorioDeUsuarios() UsuarioRepositorio
        +criarRepositorioDePublicacoes() PublicacaoRepositorio
        +criarRepositorioDeAcessos() RegistroDeAcessoRepositorio
        +criarRepositorioDeAuditoria() AuditoriaRepositorio
    }
    class FabricaDeRepositoriosEmMemoria
    class FabricaDeRepositoriosEmArquivo {
        +FabricaDeRepositoriosEmArquivo(Path pasta)
    }
    class UsuarioRepositorio {
        <<interface>>
        +salvar(Usuario)
        +buscarPorId(UUID) Optional~Usuario~
        +buscarPorEmail(String) Optional~Usuario~
        +remover(UUID)
        +listarTodos() List~Usuario~
    }
    class PublicacaoRepositorio {
        <<interface>>
        +salvar(Publicacao)
        +buscarPorId(UUID) Optional~Publicacao~
        +remover(UUID)
        +listarTodas() List~Publicacao~
    }
    class RegistroDeAcessoRepositorio {
        <<interface>>
        +salvar(RegistroDeAcesso)
        +listarTodos() List~RegistroDeAcesso~
    }
    class AuditoriaRepositorio {
        <<interface>>
        +salvar(RegistroDeAuditoria)
        +listarTodos() List~RegistroDeAuditoria~
    }
    class UsuarioRepositorioEmMemoria
    class UsuarioRepositorioEmArquivo
    class PublicacaoRepositorioEmMemoria
    class PublicacaoRepositorioEmArquivo
    class RegistroDeAcessoRepositorioEmMemoria
    class RegistroDeAcessoRepositorioEmArquivo
    class AuditoriaRepositorioEmMemoria
    class AuditoriaRepositorioEmArquivo
    class ArquivoBinario {
        ~ler(Path, Class)$ List
        ~gravar(Path, List)$
    }
    class PersistenciaException
    class ServicoDeLog {
        <<interface>>
        +info(String)
        +aviso(String)
        +erro(String, Throwable)
    }
    class JulLogAdapter {
        -logger Logger
        +JulLogAdapter(String nome)
    }
    class NullLog
    class Logger {
        <<java.util.logging>>
    }

    Aplicacao ..> TipoDeArmazenamento : escolhe
    TipoDeArmazenamento ..> FabricaDeRepositorios : criarFabrica
    FabricaDeRepositorios <|.. FabricaDeRepositoriosEmMemoria
    FabricaDeRepositorios <|.. FabricaDeRepositoriosEmArquivo
    FacadeSingletonController ..> FabricaDeRepositorios : pede os quatro repositórios
    FabricaDeRepositoriosEmMemoria ..> UsuarioRepositorioEmMemoria : cria os quatro em memória
    FabricaDeRepositoriosEmArquivo ..> UsuarioRepositorioEmArquivo : cria os quatro em arquivo
    UsuarioRepositorio <|.. UsuarioRepositorioEmMemoria
    UsuarioRepositorio <|.. UsuarioRepositorioEmArquivo
    PublicacaoRepositorio <|.. PublicacaoRepositorioEmMemoria
    PublicacaoRepositorio <|.. PublicacaoRepositorioEmArquivo
    RegistroDeAcessoRepositorio <|.. RegistroDeAcessoRepositorioEmMemoria
    RegistroDeAcessoRepositorio <|.. RegistroDeAcessoRepositorioEmArquivo
    AuditoriaRepositorio <|.. AuditoriaRepositorioEmMemoria
    AuditoriaRepositorio <|.. AuditoriaRepositorioEmArquivo
    UsuarioRepositorioEmArquivo ..> ArquivoBinario
    PublicacaoRepositorioEmArquivo ..> ArquivoBinario
    RegistroDeAcessoRepositorioEmArquivo ..> ArquivoBinario
    AuditoriaRepositorioEmArquivo ..> ArquivoBinario
    ArquivoBinario ..> PersistenciaException : falha de leitura ou gravação
    Aplicacao ..> JulLogAdapter : cria
    ServicoDeLog <|.. JulLogAdapter
    ServicoDeLog <|.. NullLog
    JulLogAdapter --> Logger : adapta

    classDef singletonFacade fill:#F8CECC,stroke:#B85450,stroke-width:2px,color:#000
    classDef command fill:#B0E3E6,stroke:#0E8088,stroke-width:2px,color:#000
    classDef observer fill:#D0CEE2,stroke:#56517E,stroke-width:2px,color:#000
    classDef templateMethod fill:#FFF2CC,stroke:#D6B656,stroke-width:2px,color:#000
    classDef state fill:#E6F5A8,stroke:#6B8E23,stroke-width:2px,color:#000
    classDef memento fill:#F9D1E8,stroke:#B5739D,stroke-width:2px,color:#000
    classDef strategy fill:#E8D3B9,stroke:#8B5A2B,stroke-width:2px,color:#000
    classDef repository fill:#DAE8FC,stroke:#6C8EBF,stroke-width:2px,color:#000
    classDef abstractFactory fill:#D5E8D4,stroke:#82B366,stroke-width:2px,color:#000
    classDef factoryMethod fill:#E1D5E7,stroke:#9673A6,stroke-width:2px,color:#000
    classDef adapter fill:#FFE6CC,stroke:#D79B00,stroke-width:2px,color:#000
    class FacadeSingletonController:::singletonFacade
    class TipoDeArmazenamento:::factoryMethod
    class FabricaDeRepositorios:::abstractFactory
    class FabricaDeRepositoriosEmMemoria:::abstractFactory
    class FabricaDeRepositoriosEmArquivo:::abstractFactory
    class UsuarioRepositorio:::repository
    class PublicacaoRepositorio:::repository
    class RegistroDeAcessoRepositorio:::repository
    class AuditoriaRepositorio:::repository
    class UsuarioRepositorioEmMemoria:::repository
    class UsuarioRepositorioEmArquivo:::repository
    class PublicacaoRepositorioEmMemoria:::repository
    class PublicacaoRepositorioEmArquivo:::repository
    class RegistroDeAcessoRepositorioEmMemoria:::repository
    class RegistroDeAcessoRepositorioEmArquivo:::repository
    class AuditoriaRepositorioEmMemoria:::repository
    class AuditoriaRepositorioEmArquivo:::repository
    class ServicoDeLog:::adapter
    class JulLogAdapter:::adapter
    class NullLog:::adapter
    class Logger:::adapter
```

> Para não poluir as visões, foram omitidos os construtores, os getters simples, as exceções de validação (`NomeInvalidoException`, `EmailInvalidoException`, `LoginInvalidoException`, `SenhaInvalidaException` e `PublicacaoInvalidaException` estendem `IllegalArgumentException`; `MudancaDeSituacaoInvalidaException` estende `IllegalStateException`; as demais estendem `RuntimeException`) e a classe `Console`, que só lê e escreve no terminal para as telas.

## 3. Padrões de projeto utilizados

São 12 padrões, cada um com uma cor no [diagrama de classes](#24-nível-4--código-diagrama-de-classes-final) e um ADR com a decisão e as alternativas.

| Padrão | Cor | Sprint | ADR |
|---|---|---|---|
| [Singleton](#31-singleton) | Vermelho (com o Facade) | S3 | [ADR-0002](07-arquitetura/adr/0002-fachada-unica.md) |
| [Facade](#32-facade) | Vermelho (com o Singleton) | S3 | [ADR-0002](07-arquitetura/adr/0002-fachada-unica.md) |
| [Repository](#33-repository) | Azul | S2–S4 | [ADR-0001](07-arquitetura/adr/0001-persistencia-substituivel.md), [ADR-0003](07-arquitetura/adr/0003-repository-e-fabrica-de-repositorios.md) |
| [Abstract Factory](#34-abstract-factory) | Verde | S4 | [ADR-0003](07-arquitetura/adr/0003-repository-e-fabrica-de-repositorios.md) |
| [Factory Method](#35-factory-method) | Roxo claro | S4 | [ADR-0003](07-arquitetura/adr/0003-repository-e-fabrica-de-repositorios.md) |
| [Adapter](#36-adapter) | Laranja | S4 | [ADR-0004](07-arquitetura/adr/0004-adapter-servico-de-log.md) |
| [Template Method](#37-template-method) | Amarelo | S4 | [ADR-0005](07-arquitetura/adr/0005-template-method-relatorio-de-acessos.md) |
| [Command](#38-command) | Azul-piscina | S5 | [ADR-0007](07-arquitetura/adr/0007-command-na-fachada.md) |
| [Memento](#39-memento) | Rosa | S5 | [ADR-0006](07-arquitetura/adr/0006-memento-desfazer-edicao-de-publicacao.md) |
| [Observer](#310-observer) | Lilás | Projeto Final | [ADR-0008](07-arquitetura/adr/0008-observer-auditoria.md) |
| [State](#311-state) | Verde-limão | Projeto Final | [ADR-0009](07-arquitetura/adr/0009-state-situacao-do-usuario.md) |
| [Strategy](#312-strategy) | Marrom claro | Projeto Final | [ADR-0010](07-arquitetura/adr/0010-strategy-busca-de-publicacoes.md) |

### 3.1 Singleton

- **Cor no diagrama:** Vermelho (com o Facade)
- **Classes:**
  - Singleton: `FacadeSingletonController`, com construtor privado, `instancia` estática, `inicializar(fabrica, log)` cria a instância uma única vez, `getInstancia()` a devolve e `encerrar()` a descarta
  - Clientes: `Aplicacao` (inicializa) e as telas (usam a instância)
- **Objetivo:** Garantir que todas as telas usem os mesmos gerentes e os mesmos dados. Como o armazenamento só é escolhido ao iniciar, a instância é criada por `inicializar`, e não de forma preguiçosa. A ordem de uso (fábrica → `inicializar` uma vez → `getInstancia` → `encerrar`) está na documentação da classe.
- **Decisão:** [ADR-0002](07-arquitetura/adr/0002-fachada-unica.md)

### 3.2 Facade

- **Cor no diagrama:** Vermelho (com o Singleton)
- **Classes:**
  - Fachada: `FacadeSingletonController`
  - Subsistema: `GerenciadorDeUsuarios`, `GerenciadorDePublicacoes`, `GerenciadorDeAcessos`, `GerenciadorDeAuditoria`, `InvocadorDeComandos`
  - Clientes: `TelaPrincipal`, `TelaDeUsuarios`, `TelaDePublicacoes`
- **Objetivo:** Dar à fronteira um único ponto de entrada para a camada de negócio. As telas não conhecem os gerentes nem os comandos, e operações que envolvem mais de uma entidade (publicar em nome de um usuário, remover usuário sem publicações) ficam combinadas atrás da fachada.
- **Decisão:** [ADR-0002](07-arquitetura/adr/0002-fachada-unica.md)

### 3.3 Repository

- **Cor no diagrama:** Azul
- **Classes:**
  - Repositórios (interfaces, em `controle`): `UsuarioRepositorio`, `PublicacaoRepositorio`, `RegistroDeAcessoRepositorio`, `AuditoriaRepositorio`
  - Implementações (em `persistencia`): cada uma em memória e em arquivo, por exemplo `UsuarioRepositorioEmMemoria` e `UsuarioRepositorioEmArquivo`; as em arquivo usam `ArquivoBinario`
  - Clientes: os quatro gerentes
- **Objetivo:** Separar a camada de negócio do armazenamento: os gerentes salvam, buscam, listam e removem as entidades como se fosse uma coleção, sem saber se os dados estão em memória ou em arquivo binário. Trocar o armazenamento não muda nenhuma regra de negócio (NF-MAN-01).
- **Decisão:** [ADR-0001](07-arquitetura/adr/0001-persistencia-substituivel.md), [ADR-0003](07-arquitetura/adr/0003-repository-e-fabrica-de-repositorios.md)

### 3.4 Abstract Factory

- **Cor no diagrama:** Verde
- **Classes:**
  - Fábrica abstrata: `FabricaDeRepositorios`, com um método de criação por repositório
  - Fábricas concretas: `FabricaDeRepositoriosEmMemoria`, `FabricaDeRepositoriosEmArquivo`
  - Produtos: as quatro interfaces de repositório (abstratos) e as suas implementações (concretos)
  - Cliente: `FacadeSingletonController`
- **Objetivo:** Criar juntos os repositórios de todas as entidades com o mesmo tipo de armazenamento, impedindo misturar, por exemplo, usuários em arquivo com auditoria em memória. A fachada recebe a fábrica e não conhece nenhum repositório concreto.
- **Decisão:** [ADR-0003](07-arquitetura/adr/0003-repository-e-fabrica-de-repositorios.md)

### 3.5 Factory Method

- **Cor no diagrama:** Roxo claro
- **Classes:**
  - Criador: `TipoDeArmazenamento`, com o método abstrato `criarFabrica(pasta)`
  - Criadores concretos: as constantes `MEMORIA` e `ARQUIVO`, que sobrescrevem `criarFabrica`
  - Produto: `FabricaDeRepositorios`
  - Cliente: `Aplicacao`
- **Objetivo:** Escolher a família de repositórios a partir da opção do menu sem `switch` com `new` concretos em `Aplicacao`. O menu é montado a partir das constantes, então um armazenamento novo é só uma constante e uma fábrica.
- **Decisão:** [ADR-0003](07-arquitetura/adr/0003-repository-e-fabrica-de-repositorios.md)

### 3.6 Adapter

- **Cor no diagrama:** Laranja
- **Classes:**
  - Alvo: `ServicoDeLog` (em `controle`), com `info`, `aviso` e `erro`
  - Adaptador: `JulLogAdapter` (em `log`)
  - Adaptado: `java.util.logging.Logger`
  - Implementação nula: `NullLog`, usada nos testes
  - Clientes: os gerentes e o `NotificadorDeOperacoes`
- **Objetivo:** Registrar eventos de negócio sem que o controle conheça a biblioteca de log. Trocar o JUL por outra biblioteca é escrever outro adaptador. O log vai para `informaci.log`, sem se misturar com os menus.
- **Decisão:** [ADR-0004](07-arquitetura/adr/0004-adapter-servico-de-log.md)

### 3.7 Template Method

- **Cor no diagrama:** Amarelo
- **Classes:**
  - Classe abstrata: `GeradorDeRelatorioDeAcessos`, com o método-modelo `final` `gerar` e os passos abstratos `iniciarDocumento`, `escreverParagrafo`, `escreverTabela` e `concluirDocumento`
  - Classes concretas: `RelatorioDeAcessosEmHtml`, `RelatorioDeAcessosEmPdf`
  - Quem escolhe a subclasse: `FormatoDeRelatorio`
  - Cliente: `GerarRelatorioDeAcessosComando`
- **Objetivo:** Fixar as seções do relatório de acessos e a ordem delas num só lugar, deixando para as subclasses só a forma de escrever cada parte. HTML e PDF trazem exatamente as mesmas informações, e um formato novo é uma subclasse nova (RF13).
- **Decisão:** [ADR-0005](07-arquitetura/adr/0005-template-method-relatorio-de-acessos.md)

### 3.8 Command

- **Cor no diagrama:** Azul-piscina
- **Classes:**
  - Comando: `Comando<R>`, com `executar()`
  - Comandos concretos: os 17 comandos, de `AdicionarUsuarioComando` a `BuscarPublicacoesComando`, cada um guardando os seus parâmetros
  - Invocador: `InvocadorDeComandos`
  - Cliente: `FacadeSingletonController`, que cria um comando por operação
  - Receptores: os gerentes
- **Objetivo:** Transformar cada operação da camada de negócio num objeto que sabe se executar. A fachada deixa de conter a lógica das operações; uma operação nova é um comando novo. Os comandos são também onde o estado anterior é guardado para o desfazer (Memento) e onde os observadores são avisados (Observer).
- **Decisão:** [ADR-0007](07-arquitetura/adr/0007-command-na-fachada.md)

### 3.9 Memento

- **Cor no diagrama:** Rosa
- **Classes:**
  - Originador: `Publicacao`, com `salvarEstado()` e `restaurar(memento)`
  - Memento: `MementoDePublicacao`, que guarda título, texto, categoria, data e local, legíveis só no pacote `entidade`
  - Zelador: `HistoricoDeEdicaoDePublicacao`, que guarda só a última edição
  - Quem usa: `EditarPublicacaoComando` (guarda antes de editar) e `DesfazerEdicaoDePublicacaoComando` (restaura)
- **Objetivo:** Desfazer a última edição de publicação (RF14) sem que o controle conheça ou copie os campos da publicação: só a própria `Publicacao` cria e lê o estado guardado. Uma edição recusada não substitui a última edição válida.
- **Decisão:** [ADR-0006](07-arquitetura/adr/0006-memento-desfazer-edicao-de-publicacao.md)

### 3.10 Observer

- **Cor no diagrama:** Lilás
- **Classes:**
  - Sujeito: `NotificadorDeOperacoes`, com `inscrever`, `cancelarInscricao` e `notificar`
  - Observador: `ObservadorDeOperacoes`, com `operacaoConcluida(evento)`
  - Observadores concretos: `GerenciadorDeAcessos` (registra todo acesso, RF12) e `GerenciadorDeAuditoria` (registra só o que altera dados, RF15)
  - Evento: `EventoDeOperacao`, com a operação, o login e o detalhe
  - Quem avisa: cada comando, ao concluir; a fachada inscreve os dois observadores
- **Objetivo:** Avisar todos os interessados numa operação concluída sem que os comandos os conheçam. A auditoria (UC13) entrou como um segundo observador sem mudar os comandos de novo, e um interessado novo é só mais uma inscrição. A falha de um observador vai para o log e não impede os outros nem a operação.
- **Decisão:** [ADR-0008](07-arquitetura/adr/0008-observer-auditoria.md)

### 3.11 State

- **Cor no diagrama:** Verde-limão
- **Classes:**
  - Contexto: `Usuario`, que guarda a situação e repassa a ela `bloquear()`, `desbloquear()` e `podePublicar()`
  - Estado: `SituacaoDoUsuario` (interface selada)
  - Estados concretos: `SituacaoAtiva` e `SituacaoBloqueada`, cada um com uma única instância
  - Quem usa: `Publicacao` (recusa autor bloqueado), `GerenciadorDeUsuarios` e os comandos de bloquear e desbloquear
- **Objetivo:** Fazer o comportamento do usuário depender da situação da conta (UC10) sem `if` espalhados: cada situação decide se o bloqueio, o desbloqueio e a publicação são possíveis e qual é a próxima situação. Uma regra nova (como entrar no sistema, quando houver autenticação) é um método a mais nas situações.
- **Decisão:** [ADR-0009](07-arquitetura/adr/0009-state-situacao-do-usuario.md)

### 3.12 Strategy

- **Cor no diagrama:** Marrom claro
- **Classes:**
  - Estratégia: `EstrategiaDeBusca`, com `atende(publicacao)` e `getDescricao()`
  - Estratégias concretas: `BuscaPorPalavraChave`, `BuscaPorCategoria`, `BuscaPorAutor`
  - Contexto: `GerenciadorDePublicacoes.buscar(estrategia)`, que filtra o feed
  - Quem escolhe: `TelaDePublicacoes`, pela opção do usuário; a fachada só repassa
- **Objetivo:** Buscar publicações por critérios diferentes (UC18) sem um método nem um `switch` por critério. O gerenciador não sabe qual critério está usando, e um critério novo é uma classe nova, sem mudar o gerenciador, a fachada nem os outros critérios.
- **Decisão:** [ADR-0010](07-arquitetura/adr/0010-strategy-busca-de-publicacoes.md)

## 4. Tratamento das exceções

Nas telas (`TelaDeUsuarios`, `TelaDePublicacoes` e `TelaPrincipal`), cada exceção vira uma mensagem para o usuário, e o sistema continua em execução (NF-USA-01, NF-CON-01).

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
| `MudancaDeSituacaoInvalidaException` | `SituacaoAtiva`, `SituacaoBloqueada` (RF16) | "Não foi possível bloquear: …" / "Não foi possível desbloquear: …" |
| `PublicacaoInvalidaException` (autor bloqueado) | `Publicacao` (RF16) | "Publicação inválida: O usuário … está bloqueado e não pode publicar." |
| `IllegalArgumentException` (busca em branco) | `BuscaPorPalavraChave`, `BuscaPorAutor` (RF17) | "Busca inválida: …" |
| `PersistenciaException` | repositórios em arquivo | Ao gravar: "Falha ao armazenar …". Ao ler, na inicialização: a mensagem é exibida e `Aplicacao` pergunta de novo o armazenamento. Se a gravação falhar, a cópia em memória volta ao estado anterior |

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
