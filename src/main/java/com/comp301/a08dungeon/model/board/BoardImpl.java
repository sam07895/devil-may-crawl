package com.comp301.a08dungeon.model.board;

import com.comp301.a08dungeon.model.pieces.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class BoardImpl implements Board {
  private final Piece[][] board;
  private int width;
  private int height;
  private Hero hero;
  private Exit exit;
  private List<Enemy> enemies = new ArrayList<>();
  private final Random random = new Random();
  private boolean hardMode = false;

  public BoardImpl(int width, int height) {
    this.width = width;
    this.height = height;
    this.board = new Piece[height][width];
  }

  public BoardImpl(Piece[][] board) {
    this.height = board.length;
    this.width = board[0].length;
    this.board = board;
    this.enemies = new ArrayList<>();
    for (int row = 0; row < height; row++) {
      for (int col = 0; col < width; col++) {
        Piece p = board[row][col];

        if (p != null) {
          p.setPosn(new Posn(row, col));
          switch (p) {
            case Hero h -> this.hero = h;
            case Exit ex -> this.exit = ex;
            case Enemy e -> this.enemies.add(e);
            default -> {}
          }
        }
      }
    }
  }

  private void clearBoard() {
    for (int row = 0; row < height; row++) {
      for (int col = 0; col < width; col++) {
        board[row][col] = null;
      }
    }
    hero = null;
    exit = null;
    enemies.clear();
  }

  private void placeRandomly(Piece piece) {
    List<Posn> emptySpots = new ArrayList<>();
    for (int row = 0; row < height; row++) {
      for (int col = 0; col < width; col++) {
        if (board[row][col] == null) {
          emptySpots.add(new Posn(row, col));
        }
      }
    }
    int index = random.nextInt(emptySpots.size());
    Posn position = emptySpots.get(index);
    board[position.getRow()][position.getCol()] = piece;
    piece.setPosn(position);

    switch (piece) {
      case Hero hero1 -> hero = hero1;
      case Exit exit1 -> exit = exit1;
      case Enemy enemy -> enemies.add(enemy);
      default -> {}
    }
  }

  @Override
  public void init(int enemies, int treasures, int walls, boolean hardMode) {
    clearBoard();

    int totalPieces = enemies + treasures + walls + 2;
    if (totalPieces > width * height) {
      throw new IllegalArgumentException(
          "Number of required pieces exceeds the number of available spots on the board!");
    }

    placeRandomly(new Hero());
    placeRandomly(new Exit());
    placeRandomly(new Fragment());

    for (int i = 0; i < enemies; i++) {
      placeRandomly(new Enemy());
    }
    for (int i = 0; i < treasures; i++) {
      placeRandomly(new Treasure());
    }
    for (int i = 0; i < walls; i++) {
      placeRandomly(new Wall());
    }
    this.hardMode = hardMode;
  }

  @Override
  public int getWidth() {
    return this.width;
  }

  @Override
  public int getHeight() {
    return this.height;
  }

  @Override
  public Piece get(Posn posn) {
    return this.board[posn.getRow()][posn.getCol()];
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    for (int r = 0; r < height; r++) {
      for (int c = 0; c < width; c++) {
        Piece p = board[r][c];
        if (p == null) {
          sb.append(" . ");
        } else {
          sb.append(" ").append(p.getName().charAt(0)).append(" ");
        }
      }
      sb.append("\n");
    }
    return sb.toString();
  }

  @Override
  public void set(Piece p, Posn newPos) {
    if (newPos == null) {
      throw new IllegalArgumentException("Position cannot be null!");
    }
    int row = newPos.getRow();
    int col = newPos.getCol();
    if (row < 0 || row >= height || col < 0 || col >= width) {
      throw new IllegalArgumentException("Position out of bounds!");
    }

    if (p == null) {
      board[row][col] = null;
      return;
    }

    Piece existing = board[row][col];
    if (existing instanceof Exit && p instanceof Enemy) {
      throw new IllegalStateException("Enemy cannot overwrite the Exit!");
    }

    Posn oldPos = p.getPosn();
    if (oldPos != null) {
      board[oldPos.getRow()][oldPos.getCol()] = null;
    }

    board[row][col] = p;
    p.setPosn(newPos);

    if (oldPos == null) {
      switch (p) {
        case Hero h -> hero = h;
        case Exit e -> exit = e;
        case Enemy e -> {
          if (!enemies.contains(e)) {
            enemies.add(e);
          }
        }
        default -> {}
      }
    }
  }

  @Override
  public CollisionResult moveHero(int drow, int dcol) {
    if (hero == null) {
      throw new IllegalStateException("Hero is null.");
    }
    Posn position = hero.getPosn();
    int rowResult = position.getRow() + drow;
    int colResult = position.getCol() + dcol;

    if (rowResult < 0 || rowResult >= height || colResult < 0 || colResult >= width) {
      return new CollisionResult(0, CollisionResult.Result.CONTINUE);
    }

    Piece target = board[rowResult][colResult];
    if (target instanceof Wall) {
      return new CollisionResult(0, CollisionResult.Result.CONTINUE);
    }

    CollisionResult heroResult = hero.collide(target);
    if (target instanceof Treasure) {
      set(null, new Posn(rowResult, colResult));
    }

    Posn newPos = new Posn(rowResult, colResult);
    set(null, position);
    set(hero, newPos);

    if (heroResult.getResults() == CollisionResult.Result.NEXT_LEVEL
        || heroResult.getResults() == CollisionResult.Result.GAME_OVER) {
      return heroResult;
    }
    for (Enemy enemy : new ArrayList<>(enemies)) {
      moveEnemy(enemy);
      if (hero == null) {
        return new CollisionResult(heroResult.getPoints(), CollisionResult.Result.GAME_OVER);
      }
    }
    return new CollisionResult(heroResult.getPoints(), CollisionResult.Result.CONTINUE);
  }

  private void moveEnemy(Enemy enemy) {
    Posn oldPosition = enemy.getPosn();
    if (hardMode == false) {
      List<String> directions = new ArrayList<>(List.of("UP", "DOWN", "LEFT", "RIGHT"));
      Collections.shuffle(directions, random);

      for (String dir : directions) {
        int rowResult = oldPosition.getRow();
        int colResult = oldPosition.getCol();

        switch (dir) {
          case "UP" -> rowResult--;
          case "DOWN" -> rowResult++;
          case "LEFT" -> colResult--;
          case "RIGHT" -> colResult++;
        }

        if (rowResult < 0 || rowResult >= height || colResult < 0 || colResult >= width) {
          continue;
        }

        Piece target = board[rowResult][colResult];
        if ((target instanceof Wall || target instanceof Exit || target instanceof Enemy)) {
          continue;
        }

        enemy.collide(target);

        if (target instanceof Hero) {
          set(null, target.getPosn());
          hero = null;
        }

        set(null, oldPosition);
        set(enemy, new Posn(rowResult, colResult));
        break;
      }
    } else if (hardMode == true) {
      if (hero == null) {
        return;
      }
      Posn heroPos = hero.getPosn();
      int bestRow = oldPosition.getRow();
      int bestCol = oldPosition.getCol();

      int rowDiff = heroPos.getRow() - oldPosition.getRow();
      int colDiff = heroPos.getCol() - oldPosition.getCol();

      List<int[]> moves = new ArrayList<>();

      if (Math.abs(rowDiff) >= Math.abs(colDiff)) {
        if (rowDiff < 0) moves.add(new int[] {-1, 0}); // UP
        if (rowDiff > 0) moves.add(new int[] {1, 0}); // DOWN
        if (colDiff < 0) moves.add(new int[] {0, -1}); // LEFT
        if (colDiff > 0) moves.add(new int[] {0, 1}); // RIGHT
      } else {
        if (colDiff < 0) moves.add(new int[] {0, -1}); // LEFT
        if (colDiff > 0) moves.add(new int[] {0, 1}); // RIGHT
        if (rowDiff < 0) moves.add(new int[] {-1, 0}); // UP
        if (rowDiff > 0) moves.add(new int[] {1, 0}); // DOWN
      }

      for (int[] move : moves) {
        int newRow = oldPosition.getRow() + move[0];
        int newCol = oldPosition.getCol() + move[1];

        if (newRow < 0 || newRow >= height || newCol < 0 || newCol >= width) {
          continue;
        }

        Piece target = board[newRow][newCol];
        if ((target instanceof Wall || target instanceof Exit || target instanceof Enemy)) {
          continue;
        }

        enemy.collide(target);

        if (target instanceof Hero) {
          set(null, target.getPosn());
          hero = null;
        }

        set(null, oldPosition);
        set(enemy, new Posn(newRow, newCol));
        return;
      }
    }
  }
}
