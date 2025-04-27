package com.comp301.a08dungeon.model.pieces;

public class CollisionResult {
  private final int points;
  private final Result res;

  public CollisionResult(int points, Result res) {
    this.points = points;
    this.res = res;
  }

  public int getPoints() {
    return this.points;
  }

  public Result getResults() {
    return this.res;
  }

  public enum Result {
    CONTINUE,
    GAME_OVER,
    NEXT_LEVEL
  }
}
