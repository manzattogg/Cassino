# Vegas de Barão

Cassino em Java com interface gráfica (Swing), feito para o Projeto Final de MC322 – Programação Orientada a Objetos (Unicamp, 2º semestre de 2026).

Nosso projeto é um cassino onde cada jogador cria uma conta, começa com 1000 fichas e aposta em quatro jogos: **Blackjack**, **Roleta**, **Dados** e **Caça-níquel**. O saldo, o histórico de jogadas e o ranking ficam salvos de uma vez para a outra.

## Integrantes

| Nome | RA |
|------|----|
| Diego Reis | 277140 |
| Giovani Manzatto | 243506 |
| Lucca Leone | 259417 |

## Requisitos

- Java 25 (JDK)
- Não precisa instalar o Gradle: o projeto já traz o `gradlew`.

## Como executar

Na pasta do projeto:

```
# Windows (PowerShell)
.\gradlew.bat run

# Linux / macOS
./gradlew run
```

## Como rodar os testes

```
# Windows (PowerShell)
.\gradlew.bat test

# Linux / macOS
./gradlew test
```

Para compilar e rodar tudo de uma vez, use `build` no lugar de `test`.

## Como jogar

1. Na tela inicial, crie uma conta ou entre com a sua. O usuário não diferencia maiúsculas de minúsculas.
2. No lobby, escolha uma mesa, digite o valor da aposta e jogue.
3. Se ficar sem fichas, use **Resgatar bônus** (500 fichas, só com saldo zero).
4. O lobby tem o ranking, o histórico de jogadas e um resumo com as estatísticas do jogador. A tela **Como jogar** explica as regras de cada mesa, e o botão de som liga e desliga os efeitos sonoros.

## Estrutura do projeto

```
src/main/java/
  apostas/            Aposta e suas variações (Blackjack, Caça-níquel, Palpite)
  controle/           CassinoController (regras de uso) e GerenciarArquivos (JSON)
  excecoes/           Exceções próprias (aposta inválida, fichas insuficientes, login, bônus, persistência)
  interface_grafica/  Telas e painéis Swing, animações, imagens e sons
  jogos/              Os jogos e as regras de cada um
  modelos/            Jogador, Carta, Baralho, Dado, Ranking, histórico e estatísticas
src/main/resources/   Imagens pixel-art e fonte
src/test/java/        Testes JUnit
```

## Como a gente organizou o código

- **Template Method:** a classe `JogoCassino` define o passo a passo de toda rodada (`iniciarJogo` e depois `executarJogo`), e cada jogo só implementa a sua parte.
- **Strategy:** na roleta e nos dados, quem decide se o palpite ganhou é um `AvaliadorPalpite`, então dá para trocar a regra sem mexer no jogo.
- **`Jogavel` e `Aposta<T>`:** todos os jogos e todas as apostas seguem o mesmo contrato, o que deixou fácil encaixar um jogo novo.
- **Exceções próprias:** aposta inválida, fichas insuficientes, login errado, bônus indisponível e erro de arquivo viram mensagens na tela, em vez de derrubar o programa.
- **Persistência:** os jogadores ficam em `jogadores.json` (usamos Gson). O arquivo é criado na primeira execução e não vai para o repositório.
- **Controller:** o `CassinoController` cuida de login, cadastro, bônus, ranking e histórico. Os painéis de cada mesa usam os jogos direto para jogar a rodada e passam pelo controller para registrar o resultado.

## Créditos

- Cartas e dados: pacote Playing Cards Pack de [Kenney](https://kenney.nl) (CC0)
- Caça-níquel: Pixel Fantasy Slot Machine de Caz ([cazwolf.itch.io](https://cazwolf.itch.io)), usado conforme a licença do pacote
- Fonte: Press Start 2P, de CodeMan38 (SIL Open Font License)
- Sons: gerados por código
