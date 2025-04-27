package com.comp301.a08dungeon.model.pieces;

public class Enemy extends APiece implements MovablePiece {

  public Enemy() {
    super("Enemy", "images/enemy.png");
  }

  public CollisionResult collide(Piece other) {
    if (other == null) {
      return new CollisionResult(0, CollisionResult.Result.CONTINUE);
    } else if (other instanceof Treasure) {
      return new CollisionResult(0, CollisionResult.Result.CONTINUE);
    } else if (other instanceof Fragment) {
      return new CollisionResult(0, CollisionResult.Result.CONTINUE);
    } else if (other instanceof Hero) {
      return new CollisionResult(0, CollisionResult.Result.GAME_OVER);
    } else if (other instanceof Exit) {
      throw new IllegalArgumentException("Enemy cannot collide with Exit.");
    } else if (other instanceof Wall) {
      throw new IllegalArgumentException("Enemy cannot collide with walls.");
    } else {
      throw new IllegalArgumentException("Enemy collided with unknown/invalid piece!");
    }
  }
}
