package com.comp301.a08dungeon.model;

import com.comp301.a08dungeon.model.board.Board;
import com.comp301.a08dungeon.model.board.BoardImpl;
import com.comp301.a08dungeon.model.board.Posn;
import com.comp301.a08dungeon.model.pieces.CollisionResult;
import com.comp301.a08dungeon.model.pieces.Piece;

import java.util.ArrayList;
import java.util.List;

public class ModelImpl implements Model {
  private Board board;
  private int width;
  private int height;
  private int curScore;
  private int highScore;
  private STATUS status;
  private int level;
  private final List<Observer> observers = new ArrayList<>();
  private boolean hardMode;

  public ModelImpl(int width, int height) {
    this.width = width;
    this.height = height;
    this.board = new BoardImpl(width, height);
    this.curScore = 0;
    this.highScore = 0;
    this.status = STATUS.END_GAME;
    this.level = 0;
  }

  public ModelImpl(Board board) {
    this.board = board;
    this.width = board.getWidth();
    this.height = board.getHeight();
    this.curScore = 0;
    this.highScore = 0;
    this.status = STATUS.END_GAME;
    this.level = 0;
  }

  @Override
  public int getWidth() {
    return this.board.getWidth();
  }

  @Override
  public int getHeight() {
    return this.board.getHeight();
  }

  @Override
  public Piece get(Posn p) {
    return board.get(p);
  }

  @Override
  public int getCurScore() {
    return this.curScore;
  }

  @Override
  public int getHighScore() {
    return this.highScore;
  }

  @Override
  public int getLevel() {
    return this.level;
  }

  @Override
  public STATUS getStatus() {
    return this.status;
  }

  @Override
  public void startGame(boolean hardMode) {
    this.hardMode = hardMode;
    this.status = STATUS.IN_PROGRESS;
    this.curScore = 0;
    this.level = 1;
    callBoard();
    notifyObservers();
  }

  private void callBoard() {
    try {
      board.init(++level, 2, 2, hardMode);
    } catch (IllegalArgumentException e) {
      endGame();
    }
  }

  @Override
  public void endGame() {
    this.status = STATUS.END_GAME;
    if (curScore > highScore) {
      highScore = curScore;
    }
    notifyObservers();
  }

  private void movement(int drow, int dcol) {
    CollisionResult result = board.moveHero(drow, dcol);
    curScore += result.getPoints();

    switch (result.getResults()) {
      case GAME_OVER -> endGame();
      case NEXT_LEVEL -> callBoard();
    }
    notifyObservers();
  }

  @Override
  public void moveUp() {
    movement(-1, 0);
  }

  @Override
  public void moveDown() {
    movement(1, 0);
  }

  @Override
  public void moveLeft() {
    movement(0, -1);
  }

  @Override
  public void moveRight() {
    movement(0, 1);
  }

  @Override
  public void addObserver(Observer o) {
    observers.add(o);
  }

  private void notifyObservers() {
    for (Observer o : observers) {
      o.update();
    }
  }
}
