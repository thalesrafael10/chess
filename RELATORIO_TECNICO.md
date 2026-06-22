# Relatório Técnico — Sistema de Xadrez em Java

## 1. Visão Geral

Este projeto implementa um motor de xadrez completo em Java com suporte a:
- Regras oficiais de xadrez (FIDE)
- Movimentos especiais (roque, en passant, promoção)
- Detecção de xeque e xeque-mate
- Duas interfaces: console e gráfica (Swing)
- Arquitetura em camadas para separação de responsabilidades

---

## 2. Decisões Arquiteturais

### 2.1 Arquitetura em Camadas

O projeto foi dividido em três camadas principais:

```
┌─────────────────────────────────────┐
│  Camada de Apresentação             │
│  (application: Program, UI, GuiProgram, ChessFrame) │
├─────────────────────────────────────┤
│  Camada de Xadrez                   │
│  (chess: ChessMatch, ChessPiece, peças) │
├─────────────────────────────────────┤
│  Camada de Tabuleiro (Genérica)     │
│  (board: Board, Piece, Position)    │
└─────────────────────────────────────┘
```

**Motivação:**
- Separação de responsabilidades
- Facilita testes unitários
- Permite trocar interfaces sem alterar o motor
- Reutilizar `board` em outros jogos

### 2.2 Padrões de Design Utilizados

#### **Strategy Pattern**
- `Piece` é abstrata; cada peça (`King`, `Queen`, `Rook`, etc.) define sua própria `possibleMoves()`
- Cada peça é responsável por calcular seus movimentos válidos

#### **State Pattern**
- `ChessMatch` gerencia estados: turno, jogador atual, xeque, xeque-mate, en passant, promoção
- A lógica de transição de estados está centralizada em `performChessMove(...)`

#### **Template Method Pattern**
- `ChessPiece` define estrutura comum (`getColor()`, `isThereOpponentPiece()`)
- Subclasses implementam `possibleMoves()` específico

#### **Exception Handling**
- Exceções específicas (`ChessException`, `BoardException`) para tratamento granular de erros
- Validação antecipada para evitar estados inválidos

---

## 3. Estrutura de Pacotes

### 3.1 `application`

**Responsabilidade:** Interface do usuário (console e GUI)

| Classe | Função |
|--------|--------|
| `Program.java` | Ponto de entrada; redireciona para interface gráfica |
| `GuiProgram.java` | Inicializador da GUI Swing |
| `ChessFrame.java` | Janela principal do jogo com tabuleiro clicável |
| `UI.java` | Utilitários de console (impressão, leitura de posições) |

**Decisões:**
- GUI usa Swing (biblioteca padrão Java, sem dependências externas)
- Console mantido como alternativa leve
- Separação clara entre entrada/saída e lógica do jogo

### 3.2 `chess`

**Responsabilidade:** Regras e lógica específica de xadrez

| Classe | Função |
|--------|--------|
| `ChessMatch.java` | Motor do jogo; gerencia estado, validação e transições |
| `ChessPiece.java` | Classe abstrata para peças de xadrez |
| `ChessPosition.java` | Converter entre notação `a1-h8` e coordenadas internas |
| `Color.java` | Enum para cores das peças |
| Peças (`King`, `Queen`, `Rook`, `Bishop`, `Knight`, `Pawn`) | Implementações específicas de movimentos |

**Estrutura de Herança:**

```
Piece (genérica)
  └── ChessPiece (específica de xadrez)
      ├── King
      ├── Queen
      ├── Rook
      ├── Bishop
      ├── Knight
      └── Pawn
```

### 3.3 `board`

**Responsabilidade:** Tabuleiro genérico, independente do jogo

| Classe | Função |
|--------|--------|
| `Board.java` | Matriz de peças; validação de posições |
| `Piece.java` | Abstração base de peça |
| `Position.java` | Coordenada interna (linha, coluna) |

**Vantagem:** Pode ser reaproveitado para damas, go, xadrez 3D, etc.

### 3.4 `chess.exceptions`

| Exceção | Quando lançada |
|---------|----------------|
| `ChessException` | Erro de regra do xadrez (movimento ilegal, peça inválida) |
| `BoardException` | Erro de operação no tabuleiro (posição inválida, remoção de vazio) |

---

## 4. Detalhamento das Regras Implementadas

### 4.1 Movimentos Básicos

#### **Peão (Pawn)**
```
Branco:
  - Avança 1 casa para cima (row - 1)
  - Avança 2 casas na primeira jogada (row == 6)
  - Captura na diagonal para cima-esquerda e cima-direita

Preto:
  - Avança 1 casa para baixo (row + 1)
  - Avança 2 casas na primeira jogada (row == 1)
  - Captura na diagonal para baixo-esquerda e baixo-direita
```

**Implementação em `Pawn.java`:**
- Matriz `boolean[][]` de 8x8 marca casas válidas
- Valida intermediária quando avanço duplo
- Separa lógica branco/preto com `if (getColor() == Color.WHITE)`

#### **Torre (Rook)**
```
Movimentos: Horizontal e Vertical (até 8 casas)
Parada: ao encontrar peça adversária ou própria
```

**Implementação em `Rook.java`:**
```java
int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
for (int[] dir : directions) {
  // avança enquanto existe posição válida e sem peça própria
  while (positionExists && !isThereOwnPiece) {
    marks[row][col] = true;
    if (thereIsAPiece) break; // captura adversário
    advance(dir);
  }
}
```

#### **Bispo (Bishop)**
```
Movimentos: Diagonais (até 8 casas)
Parada: ao encontrar peça adversária ou própria
```

#### **Cavalo (Knight)**
```
Movimentos: Em L (2+1 ou 1+2 casas)
Especial: Ignora peças intermediárias (pode pular)
```

**Implementação em `Knight.java`:**
```java
int[][] directions = {
  {-2, -1}, {-2, 1}, {-1, 2}, {1, 2},
  {2, 1}, {2, -1}, {1, -2}, {-1, -2}
};
// Sem loop while — apenas testa cada posição do salto
```

#### **Rainha (Queen)**
```
Movimentos: Combina Torre + Bispo
(horizontal, vertical e diagonal)
```

#### **Rei (King)**
```
Movimentos: Uma casa em qualquer direção (8 casas ao redor)
Especial: Não pode mover para casa atacada
```

### 4.2 Movimentos Especiais

#### **Roque (Castling)**

**Condições (todas devem ser verdadeiras):**
1. Rei não se moveu antes (`moveCount == 0`)
2. Torre não se moveu antes (`moveCount == 0`)
3. Caminho entre eles está livre (sem peças)
4. Rei não está em xeque
5. Rei não passa por casa atacada
6. Rei não termina em xeque

**Implementação em `King.java`:**
```java
// Roque curto (lado rei)
if (getMoveCount() == 0 && !getChessMatch().getCheck()) {
  Position rookPos = new Position(row, col + 3);
  if (testRookForCastling(rookPos)) {
    Position p1 = new Position(row, col + 1); // intermediária
    Position p2 = new Position(row, col + 2); // destino
    if (!board.thereIsAPiece(p1) && !board.thereIsAPiece(p2)
        && !squareUnderAttack(p1, color) 
        && !squareUnderAttack(p2, color)) {
      moves[p2.row][p2.col] = true;
    }
  }
}
```

**Execução em `ChessMatch.makeMove(...)`:**
```java
if (piece instanceof King && target.col == source.col + 2) {
  // Move a torre para a esquerda do rei
  Piece rook = board.removePiece(new Position(row, col + 3));
  board.placePiece(rook, new Position(row, col + 1));
  rook.increaseMoveCount();
}
```

#### **En Passant (Captura ao Passar)**

**Condições:**
1. Peão adversário avançou 2 casas na jogada anterior
2. Seu peão está na linha apropriada:
   - Linha 4 (para peão branco)
   - Linha 5 (para peão preto)
3. Peão adversário está ao lado (não adiante)

**Implementação em `Pawn.java`:**
```java
if (getPosition().getRow() == 3) { // peão branco na linha 4
  Position left = new Position(row, col - 1);
  if (board.thereIsAPiece(left)
      && board.piece(left) == getChessMatch().getEnPassantVulnerable()) {
    moves[left.row - 1][left.col] = true; // move para diagonal
  }
}
```

**Rastreamento em `ChessMatch.performChessMove(...)`:**
```java
if (movedPiece instanceof Pawn && Math.abs(target.row - source.row) == 2) {
  enPassantVulnerable = movedPiece; // marca para próxima jogada
} else {
  enPassantVulnerable = null; // limpa se jogada anterior ou outro movimento
}
```

**Captura em `ChessMatch.makeMove(...)`:**
```java
if (piece instanceof Pawn && source.col != target.col && capturedPiece == null) {
  // En passant: peão moveu diagonal mas não capturou algo normal
  Position pawnPos = new Position(
    movingPiece.getColor() == Color.WHITE ? target.row + 1 : target.row - 1,
    target.col
  );
  capturedPiece = board.removePiece(pawnPos);
  capturedPieces.add(capturedPiece);
}
```

#### **Promoção (Pawn Promotion)**

**Condições:**
- Peão branco atinge linha 8 (row == 0 após conversão)
- Peão preto atinge linha 1 (row == 7 após conversão)

**Implementação em `ChessMatch.performChessMove(...)`:**
```java
if (movedPiece instanceof Pawn && (target.row == 0 || target.row == 7)) {
  promoted = movedPiece; // marca para interface solicitar tipo
}
```

**Substituição em `ChessMatch.replacePromotedPiece(String type)`:**
```java
ChessPiece newPiece = switch (type.toUpperCase()) {
  case "B" -> new Bishop(board, color, this);
  case "N" -> new Knight(board, color, this);
  case "R" -> new Rook(board, color, this);
  case "Q" -> new Queen(board, color, this);
  default -> throw new ChessException("Invalid type");
};
// Remove peão, adiciona nova peça
board.removePiece(position);
board.placePiece(newPiece, position);
```

### 4.3 Xeque e Xeque-Mate

#### **Xeque (Check)**

**Definição:** Rei está sob ataque de peça adversária.

**Detecção em `ChessMatch.testCheck(Color color)`:**
```java
Position kingPos = kingPosition(color);
for (ChessPiece piece : piecesOnTheBoard) {
  if (piece.getColor() == opponent(color)) {
    boolean[][] moves = piece.possibleMoves();
    if (moves[kingPos.row][kingPos.col]) {
      return true; // Rei está atacado
    }
  }
}
return false;
```

#### **Xeque-Mate (Checkmate)**

**Definição:** Rei está em xeque E não existe nenhum movimento legal para sair.

**Detecção em `ChessMatch.testCheckmate(Color color)`:**
```java
if (!testCheck(color)) return false; // Não está em xeque

// Testa TODOS os movimentos do jogador
for (ChessPiece piece : piecesOnTheBoard) {
  if (piece.getColor() == color) {
    boolean[][] moves = piece.possibleMoves();
    for (int i = 0; i < 8; i++) {
      for (int j = 0; j < 8; j++) {
        if (moves[i][j]) {
          // Simula movimento
          Piece captured = makeMove(piece, new Position(i, j));
          boolean stillInCheck = testCheck(color);
          undoMove(piece.getPosition(), new Position(i, j), captured);
          
          if (!stillInCheck) {
            return false; // Encontrou escape legal
          }
        }
      }
    }
  }
}
return true; // Nenhum movimento legal, é xeque-mate
```

#### **Validação de Auto-Xeque**

Antes de aceitar movimento, verifica se o rei do jogador entra em xeque:

```java
Piece capturedPiece = makeMove(board.piece(source), target);

if (testCheck(currentPlayer)) {
  undoMove(source, target, capturedPiece);
  throw new ChessException("You cannot put yourself in check.");
}
```

---

## 5. Fluxo de Execução

### 5.1 Inicialização do Jogo

```
ChessMatch() constructor
  ├── Board board = new Board(8, 8)
  ├── turn = 1
  ├── currentPlayer = Color.WHITE
  ├── piecesOnTheBoard = ArrayList
  ├── capturedPieces = ArrayList
  └── initialSetup()
       ├── Posiciona brancas: Rook, Knight, Bishop, Queen, King, Bishop, Knight, Rook (linha 1)
       ├── Posiciona peões brancos (linha 2)
       ├── Posiciona pretas: Rook, Knight, Bishop, Queen, King, Bishop, Knight, Rook (linha 8)
       └── Posiciona peões pretos (linha 7)
```

### 5.2 Execução de Movimento

```
Interface solicita origem
  ↓
possibleMoves(source)
  ├── validateSourcePosition(source)
  │    ├── Verifica se há peça
  │    ├── Verifica se é do jogador atual
  │    └── Verifica se tem movimento disponível
  └── Retorna matriz boolean[][] para GUI desenhar
  ↓
Interface exibe opções
  ↓
Interface solicita destino
  ↓
performChessMove(source, target)
  ├── validateSourcePosition(source)
  ├── validateTargetPosition(source, target)
  │    └── Verifica se destino está na matriz de movimentos
  ├── makeMove(piece, target)
  │    ├── Remove peça do destino (se houver)
  │    ├── Move peça
  │    ├── Atualiza moveCount
  │    ├── Registra captura
  │    ├── Executa roque (se aplicável)
  │    └── Executa en passant (se aplicável)
  ├── testCheck(currentPlayer)
  │    └── Se verdade, desfaz movimento e lança exceção
  ├── Detecta promoção
  ├── Calcula xeque do adversário
  ├── Testa xeque-mate
  ├── Atualiza en passant vulnerable
  └── Retorna peça capturada
  ↓
Se houver promoção, interface solicita tipo
  ↓
replacePromotedPiece(type)
  ├── Valida tipo
  ├── Cria nova peça
  ├── Substitui no tabuleiro
  └── Retorna nova peça
  ↓
Interface atualiza tabuleiro com refreshView()
```

---

## 6. Detalhes de Implementação

### 6.1 Matriz de Movimentos Possíveis

Cada peça retorna uma matriz `boolean[][]` onde:
- `true` = casa válida para movimento
- `false` = casa inválida

**Vantagens:**
- Rápida consulta O(1)
- Fácil destacar na GUI
- Evita cálculos repetidos durante validação

### 6.2 Contagem de Movimentos

```java
// Em Piece.java
protected int moveCount;

public void increaseMoveCount() {
  moveCount++;
}

public void decreaseMoveCount() {
  moveCount--;
}

public int getMoveCount() {
  return moveCount;
}
```

**Uso:**
- Roque: verifica `getMoveCount() == 0` para rei e torre
- En passant: rastreado por `ChessMatch.enPassantVulnerable`

### 6.3 Desfazimento de Movimento (Undo)

```java
private void undoMove(Position source, Position target, Piece capturedPiece) {
  Piece piece = board.removePiece(target);
  piece.decreaseMoveCount(); // Importante para roque/en passant
  board.placePiece(piece, source);
  
  if (capturedPiece != null) {
    board.placePiece(capturedPiece, target);
    capturedPieces.remove(capturedPiece);
    piecesOnTheBoard.add(capturedPiece);
  }
  
  // Desfaz roque se foi executado
  if (piece instanceof King && target.col == source.col + 2) {
    // Move torre de volta
  }
  
  // Desfaz en passant se foi executado
  if (piece instanceof Pawn && source.col != target.col 
      && capturedPiece == enPassantVulnerable) {
    // Restaura peão capturado na posição original
  }
}
```

---

## 7. Detecção de Casas Atacadas

Usada para validar roque (rei não pode passar por casa atacada).

```java
boolean squareUnderAttack(Position position, Color color) {
  for (ChessPiece piece : piecesOnTheBoard) {
    if (piece.getColor() != color) {
      if (piece instanceof King) {
        // Rei ataca adjacente
        int rowDiff = Math.abs(king.row - position.row);
        int colDiff = Math.abs(king.col - position.col);
        if (rowDiff <= 1 && colDiff <= 1) return true;
      } else if (piece instanceof Pawn) {
        // Peão ataca diagonal-adiante
        if (color == Color.WHITE && rowDiff == -1 && colDiff == 1) return true;
        if (color == Color.BLACK && rowDiff == 1 && colDiff == 1) return true;
      } else {
        // Outras peças: consulta possibleMoves()
        if (piece.possibleMoves()[position.row][position.col]) return true;
      }
    }
  }
  return false;
}
```

---

## 8. Conversão de Coordenadas

### ChessPosition para Position

```java
public Position toPosition() {
  return new Position(8 - row, column - 'a');
}
```

**Exemplo:**
- `a1` → `(7, 0)` (canto inferior esquerdo)
- `h8` → `(0, 7)` (canto superior direito)

**Inversão de linha:** `8 - row` porque GUI usa linha 0 no topo, enquanto notação de xadrez usa linha 1 na base.

---

## 9. Exceções e Tratamento de Erros

### Fluxo de Validação

```
performChessMove(source, target)
  ├── validateSourcePosition(source)
  │    ├── !thereIsAPiece → ChessException
  │    ├── pieceColor != currentPlayer → ChessException
  │    └── !hasAnyPossibleMove → ChessException
  │
  ├── validateTargetPosition(source, target)
  │    └── !possibleMove(target) → ChessException
  │
  ├── makeMove(...)
  │    └── Board.removePiece(...) → BoardException (nunca deve ocorrer)
  │
  └── testCheck(currentPlayer)
       └── If true: undoMove + ChessException
```

### Recuperação em GUI

```java
try {
  // Executa movimento
  chessMatch.performChessMove(source, target);
} catch (ChessException e) {
  statusArea.append("Erro: " + e.getMessage());
  selectedSource = null; // Reseta seleção
  refreshView();
}
```

---

## 10. Considerações de Performance

### O(1) — Acesso ao tabuleiro
```java
board.piece(row, col);
```

### O(64) — Cálculo de movimentos possíveis
Matriz 8x8, cada peça calcula no máximo 64 casas.

### O(32 × 64) — Teste de xeque-mate
- 32 peças máximo (raramente)
- Para cada peça: até 64 casas possíveis
- Para cada movimento: simula + desfaz
- Total: aceitável para interface interativa

### Otimização: Early Exit
```java
if (!testCheck(color)) return false; // Xeque-mate requer xeque
```

---

## 11. Decisões de Design Críticas

### 11.1 Por que `Board` é genérica?
- Permite reutilização em outros jogos (damas, go, xadrez 3D)
- Separação de responsabilidades
- Facilita testes

### 11.2 Por que cada peça calcula próprios movimentos?
- **Strategy Pattern** natural
- Mudanças em uma peça não afetam outras
- Fácil adicionar variantes de regras (xadrez Crazyhouse, etc.)

### 11.3 Por que estado centralizado em ChessMatch?
- Transições de estado bem definidas
- Fácil depuração (breakpoint em performChessMove)
- Consistência garantida

### 11.4 Por que GUI em Swing?
- Sem dependências externas
- Simples e rápido de implementar
- Funciona em qualquer JVM

---

## 12. Possíveis Extensões Futuras

1. **Partidas salvas:** Serializar `ChessMatch`
2. **Replay:** Registrar movimentos em List<Move>
3. **IA:** Minimax com alpha-beta pruning
4. **Variantes:** Xadrez 960, 3-Check, etc.
5. **Rede:** Multiplayer com sockets
6. **Banco de aberturas:** Consultar banco de dados
7. **Interface Web:** REST + React/Vue

---

## 13. Testes Manual Recomendados

| Cenário | Como Testar |
|---------|------------|
| Movimento básico | Mover peão `e2` para `e4` |
| Captura | Mover peão para capturar peça adversária |
| Roque curto | Mover rei para `g1` (branco) |
| Roque longo | Mover rei para `c1` (branco) |
| En passant | Peão adversário avança 2, capturar ao passar |
| Promoção | Mover peão até a última linha |
| Xeque | Movimento que ataca o rei adversário |
| Xeque-mate | Reproduzir xeque-mate de Fool's Mate ou Scholar's Mate |
| Auto-xeque | Tentar mover para posição que deixa rei em xeque |

---

## 14. Conclusão

O projeto implementa um motor de xadrez robusto e bem estruturado, separando:
- **Lógica de jogo** (chess) de **interface** (application)
- **Específico de xadrez** de **genérico** (board)
- **Comportamento de peça** (polimorfismo) de **tabuleiro** (composição)

A arquitetura permite manutenção, testes e extensão com baixo acoplamento e alta coesão.

