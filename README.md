# Sistema de Livraria

AED (Atividade Externa da Disciplina): CMP2304 - Tecnologia de Construção de Software I, PUC Goiás.
Aluno: Renato Morais Mundim Filho

## 1. Sistema definido

Sistema desktop para uma livraria pequena controlar o acervo, os clientes e as vendas no balcão.

Requisitos funcionais:

- RF01: cadastrar, editar e excluir produtos de dois tipos: livro (autor e ano) e revista (editora e edição).
- RF02: repor estoque de um produto.
- RF03: cadastrar, editar e excluir clientes, marcando se o cliente é estudante.
- RF04: montar uma venda com um ou mais itens e ver o subtotal, o desconto e o total antes de fechar.
- RF05: aplicar desconto automático: estudante tem 15%; os outros clientes têm 5% a partir de R$ 100 e 10% a partir de R$ 300.
- RF06: ao finalizar, conferir e baixar o estoque. Se faltar estoque de um item, nenhum item é baixado.
- RF07: consultar o histórico de vendas.
- RF08: manter os dados entre execuções, gravados em `dados/livraria.dat`.

Requisitos não funcionais: interface gráfica em Java Swing, sem bibliotecas externas, rodando em Java 17 ou mais novo.

## 2. Como executar

O Java instalado precisa ser o JDK completo; o pacote "headless" não abre janelas. Rode na pasta do projeto.

Com Java 22 ou mais novo, não é preciso compilar antes:

```bash
java src/livraria/Main.java              # abre o sistema
java src/livraria/teste/Testes.java      # roda os testes automatizados
```

Com Java 17 a 21:

```bash
javac -d out $(find src -name "*.java")
java -cp out livraria.Main
java -cp out livraria.teste.Testes
```

Na primeira execução o sistema já traz alguns livros e clientes de exemplo. Para voltar ao estado inicial, apague a pasta `dados/`.

## 3. Modelagem UML

### Diagrama de casos de uso (resumo)

Ator: atendente da livraria.

| Caso de uso | Requisitos |
|---|---|
| Manter produtos | RF01, RF02 |
| Manter clientes | RF03 |
| Registrar venda (inclui "calcular desconto" e "baixar estoque") | RF04, RF05, RF06 |
| Consultar histórico de vendas | RF07 |

### Diagrama de classes

```mermaid
classDiagram
    direction LR

    class Identificavel {
        <<interface>>
        +getCodigo() int
        +definirCodigo(int)
    }
    class Produto {
        <<abstract>>
        -codigo: int
        -titulo: String
        -preco: double
        -estoque: int
        +baixarEstoque(int)
        +reporEstoque(int)
        +getTipo()* TipoProduto
        +getDetalhes()* String
    }
    class Livro {
        -autor: String
        -ano: int
    }
    class Revista {
        -editora: String
        -edicao: int
    }
    class Cliente {
        -nome: String
        -cpf: String
        -estudante: boolean
    }
    class Venda {
        -data: LocalDateTime
        -politicaDesconto: String
        -desconto: double
        +getSubtotal() double
        +getTotal() double
    }
    class ItemVenda {
        -titulo: String
        -precoUnitario: double
        -quantidade: int
        +getSubtotal() double
    }
    class ProdutoFactory {
        +criar(TipoProduto, Map)$ Produto
    }
    class PoliticaDesconto {
        <<interface>>
        +getNome() String
        +calcularDesconto(double) double
    }
    class SemDesconto
    class DescontoEstudante
    class DescontoProgressivo
    class PoliticaDescontoFactory {
        +paraCliente(Cliente)$ PoliticaDesconto
    }
    class OuvinteRepositorio {
        <<interface>>
        +dadosAlterados()
    }
    class Repositorio~T~ {
        -itens: List~T~
        -proximoCodigo: int
        +adicionar(T) T
        +substituir(T, T) T
        +remover(T)
        +listar() List~T~
        +adicionarOuvinte(OuvinteRepositorio)
        +notificar()
    }
    class Banco {
        <<singleton>>
        -instancia: Banco$
        +getInstancia()$ Banco
        +salvar()
    }
    class VendaService {
        +simularDesconto(Cliente, List) double
        +finalizar(Cliente, List) Venda
    }
    class JanelaPrincipal
    class PainelProdutos
    class PainelClientes
    class PainelVendas

    Identificavel <|.. Produto
    Identificavel <|.. Cliente
    Identificavel <|.. Venda
    Produto <|-- Livro
    Produto <|-- Revista
    Venda "1" *-- "1..*" ItemVenda
    Venda --> "1" Cliente
    ItemVenda --> "1" Produto
    ProdutoFactory ..> Produto : cria
    PoliticaDesconto <|.. SemDesconto
    PoliticaDesconto <|.. DescontoEstudante
    PoliticaDesconto <|.. DescontoProgressivo
    PoliticaDescontoFactory ..> PoliticaDesconto : escolhe
    Repositorio --> "*" OuvinteRepositorio : avisa
    Banco *-- "3" Repositorio
    Banco ..|> OuvinteRepositorio : grava ao mudar
    VendaService --> Repositorio
    VendaService ..> PoliticaDescontoFactory
    JanelaPrincipal *-- PainelProdutos
    JanelaPrincipal *-- PainelClientes
    JanelaPrincipal *-- PainelVendas
    PainelProdutos ..|> OuvinteRepositorio
    PainelClientes ..|> OuvinteRepositorio
    PainelVendas --> VendaService
```

### Diagrama de sequência: finalizar venda

```mermaid
sequenceDiagram
    actor A as Atendente
    participant T as PainelVendas
    participant S as VendaService
    participant F as PoliticaDescontoFactory
    participant P as Produto
    participant R as Repositorio<Venda>
    participant B as Banco
    A->>T: clica "Finalizar venda"
    T->>S: finalizar(cliente, itens)
    S->>S: soma quantidades por produto e valida estoque
    alt falta estoque
        S-->>T: IllegalStateException
        T-->>A: mensagem de erro, nada é baixado
    else estoque suficiente
        S->>P: baixarEstoque(qtd)
        S->>F: paraCliente(cliente)
        F-->>S: estratégia de desconto
        S->>R: adicionar(venda)
        R->>B: dadosAlterados() (grava o arquivo)
        R->>T: dadosAlterados() (atualiza o histórico)
        S-->>T: venda
        T-->>A: "Venda registrada"
    end
```

## 4. Padrões de projeto aplicados

| Padrão | Onde | Para quê |
|---|---|---|
| Singleton | `repositorio/Banco` | Uma única fonte dos dados para todas as telas, carregada e gravada num lugar só. |
| Factory Method | `modelo/ProdutoFactory`, `desconto/PoliticaDescontoFactory` | A tela não sabe qual subclasse de produto ou de desconto instanciar; a fábrica decide pelo tipo ou pelo cliente. |
| Strategy | `desconto/PoliticaDesconto` e implementações | Regras de desconto trocáveis sem `if` espalhado. Nova regra = nova classe. |
| Observer | `Repositorio` (sujeito) e `OuvinteRepositorio` (painéis e `Banco`) | Tabelas e combos se atualizam sozinhos, e o arquivo é gravado a cada mudança. |
| Repository | `repositorio/Repositorio<T>` | Acesso aos dados separado das regras de negócio e da tela, genérico para as três entidades. |
| Facade | `servico/VendaService` | Uma chamada fecha a venda: valida, baixa estoque, aplica o desconto e registra. |
| MVC | `modelo` / `ui` / `servico` | Modelo sem nenhuma dependência de Swing; a interface só exibe e repassa ações. |

## 5. Conceitos de orientação a objetos

| Conceito | Exemplo no código |
|---|---|
| Encapsulamento | Atributos `private`; o estoque só muda por `baixarEstoque` e `reporEstoque`, que validam. |
| Herança | `Livro` e `Revista` estendem `Produto`. |
| Classe abstrata | `Produto`, com `getTipo()`, `getDetalhes()` e `getValoresEspecificos()` abstratos. |
| Polimorfismo | A tabela de produtos chama `getDetalhes()` sem saber se é livro ou revista; `VendaService` usa qualquer `PoliticaDesconto`. |
| Interfaces | `Identificavel`, `PoliticaDesconto`, `OuvinteRepositorio`. |
| Genéricos | `Repositorio<T extends Identificavel>` serve para produto, cliente e venda. |
| Composição | `Venda` é composta de `ItemVenda`; `Banco` contém os três repositórios. |
| Tratamento de exceções | Validações lançam `IllegalArgumentException` / `IllegalStateException`, que a interface mostra ao usuário. |

## 6. Testes automatizados

`src/livraria/teste/Testes.java` tem 12 testes, escritos sem bibliotecas externas. Eles usam repositórios em memória (o `VendaService` recebe os repositórios pelo construtor), então não mexem no arquivo de dados. Cobrem:

- as fábricas;
- as validações;
- o estoque;
- as três estratégias de desconto;
- o repositório com os ouvintes;
- a venda: total com desconto, itens repetidos e falta de estoque sem baixa parcial.

```
12 passaram, 0 falharam
```

## 7. Estrutura

```
src/livraria/
  Main.java
  modelo/        Produto, Livro, Revista, Cliente, Venda, ItemVenda, TipoProduto, ProdutoFactory, Validacao
  desconto/      PoliticaDesconto, SemDesconto, DescontoEstudante, DescontoProgressivo, PoliticaDescontoFactory
  repositorio/   Repositorio, OuvinteRepositorio, Banco
  servico/       VendaService
  ui/            JanelaPrincipal, PainelProdutos, PainelClientes, PainelVendas, Formulario, Formato
  teste/         Testes
```

## Bibliografia

- ZIVIANI, Nivio. *Projeto de algoritmos com implementações em Java e C++*. São Paulo: Cengage Learning, 2006.
- SZWARCFITER, Jayme L. *Estruturas de dados e seus algoritmos*. 3. ed. Rio de Janeiro: LTC, 2010.
