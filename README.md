# Xadres

Sistema de xadrez em Java com interface via console e interface gráfica, controle de turnos e regras principais do jogo, incluindo xeque, xeque-mate, roque, en passant e promoção.

## Requisitos

- Java 17 ou superior
- Maven 3.x, se quiser usar o fluxo com Maven

## Como executar com Maven

Na raiz do projeto, execute:

```bash
mvn clean compile
java -cp target/classes application.Program
```

O primeiro comando compila o projeto e o segundo inicia o jogo no console.

Para abrir a interface gráfica, execute:

```bash
java -cp target/classes application.GuiProgram
```

## Como executar sem Maven

Se preferir compilar manualmente com `javac`, use:

```powershell
$sources = Get-ChildItem -Recurse -Filter *.java src/main/java | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force -Path target/classes | Out-Null
javac -d target/classes $sources
java -cp target/classes application.Program
```

Para a interface gráfica:

```powershell
java -cp target/classes application.GuiProgram
```

## Como jogar

O jogo pede duas entradas por jogada:

1. `Source`: posição da peça de origem, por exemplo `e2`
2. `Target`: posição de destino, por exemplo `e4`

Use a notação de xadrez padrão, de `a1` até `h8`.

Se um peão chegar ao fim do tabuleiro, o programa pede a peça da promoção.

## Estrutura principal

- `application`: classe `Program` e utilitários de interface em `UI`
- `board`: abstrações genéricas de tabuleiro
- `chess`: regras e peças do xadrez
- `chess.exceptions`: exceções do tabuleiro e do jogo

## Observação

O projeto também possui `pom.xml`, então você pode integrá-lo facilmente a um fluxo Maven tradicional ou a uma IDE como VS Code ou IntelliJ.