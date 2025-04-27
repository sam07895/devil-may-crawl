package com.comp301.a08dungeon.view;

import com.comp301.a08dungeon.controller.Controller;
import com.comp301.a08dungeon.model.Model;
import com.comp301.a08dungeon.model.board.Posn;
import com.comp301.a08dungeon.model.pieces.Piece;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.control.Label;

public class GameView implements FXComponent {
  private final Controller controller;
  private final Model model;

  public GameView(Controller controller, Model model) {
    this.controller = controller;
    this.model = model;
  }

  @Override
  public Parent render() {
    BorderPane gameView = new BorderPane();
    gameView.getStyleClass().add("gameView");

    // Board
    GridPane board = new GridPane();
    board.getStyleClass().add("board");

    for (int r = 0; r < model.getHeight(); r++) {
      for (int c = 0; c < model.getWidth(); c++) {
        StackPane cell = new StackPane();
        cell.getStyleClass().add("board-cell");

        ImageView background = new ImageView(new Image("images/background.png"));
        background.setFitWidth(50);
        background.setFitHeight(50);
        cell.getChildren().add(background);

        Piece p = model.get(new Posn(r, c));
        if (p != null) {
          Image pieceImage = new Image(p.getResourcePath());
          ImageView pieceView = new ImageView(pieceImage);
          pieceView.setFitWidth(50);
          pieceView.setFitHeight(50);
          cell.getChildren().add(pieceView);
        }
        board.add(cell, c, r);
      }
    }
    gameView.setCenter(board);

    // Controls
    VBox controls = new VBox();
    controls.getStyleClass().add("controls");

    Button up = new Button("↑");
    up.setOnAction(_ -> controller.moveUp());

    Button down = new Button("↓");
    down.setOnAction(_ -> controller.moveDown());

    Button left = new Button("←");
    left.setOnAction(_ -> controller.moveLeft());

    Button right = new Button("→");
    right.setOnAction(_ -> controller.moveRight());

    HBox horizontal = new HBox(left, right);
    horizontal.getStyleClass().add("controls-horizontal");

    controls.getChildren().addAll(up, horizontal, down);
    gameView.setBottom(controls);

    // Current Score
    Label currentScore = new Label("Score: " + model.getCurScore());
    currentScore.getStyleClass().add("currentScore");

    // Power Up Mechanic
    Label fragmentMechanic = new Label("Collect Devil Trigger fragments for +50 pts!");
    fragmentMechanic.getStyleClass().add("fragmentMechanic");

    VBox topInfo = new VBox(5);
    topInfo.setAlignment(Pos.CENTER);
    topInfo.getChildren().addAll(currentScore, fragmentMechanic);

    gameView.setTop(topInfo);
    BorderPane.setAlignment(topInfo, Pos.TOP_CENTER);

    return gameView;
  }
}
