package com.comp301.a08dungeon.view;

import com.comp301.a08dungeon.controller.Controller;
import com.comp301.a08dungeon.model.Model;
import com.comp301.a08dungeon.model.board.Posn;
import com.comp301.a08dungeon.model.pieces.Piece;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import java.util.HashMap;
import java.util.Map;

public class GameView implements FXComponent {
  private final Controller controller;
  private final Model model;
  private final Image bgTile = new Image("images/game_background.png");
  private final Image boardBackground = new Image("images/background.png");
  private final GridPane board;
  private static final Map<String, Image> imageCache = new HashMap<>();

  public GameView(Controller controller, Model model) {
    this.controller = controller;
    this.model = model;
    this.board = new GridPane();
    this.board.getStyleClass().add("board");
  }

  @Override
  public Parent render() {
    BorderPane gameView = new BorderPane();
    gameView.getStyleClass().add("gameView");

    //Background
    ImageView background = new ImageView(boardBackground);
    background.setFitWidth(800);
    background.setFitHeight(600);
    background.setPreserveRatio(false);

    // Board
    gameView.getChildren().add(background);
    gameView.setCenter(board);

    for (int r = 0; r < model.getHeight(); r++) {
      for (int c = 0; c < model.getWidth(); c++) {
        StackPane cell = new StackPane();
        cell.getStyleClass().add("board-cell");

        ImageView tile = new ImageView(bgTile);
        tile.setFitWidth(50);
        tile.setFitHeight(50);
        cell.getChildren().add(tile);

        Piece p = model.get(new Posn(r, c));
        if (p != null) {
          Image pieceImage = getCachedImage(p.getResourcePath());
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
    up.setOnAction(e -> controller.moveUp());

    Button down = new Button("↓");
    down.setOnAction(e -> controller.moveDown());

    Button left = new Button("←");
    left.setOnAction(e -> controller.moveLeft());

    Button right = new Button("→");
    right.setOnAction(e -> controller.moveRight());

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

    // Keyboard Controls Integration
    gameView.setOnKeyPressed(this::onKey); // listen for arrow keys
    gameView.setFocusTraversable(true);    // allow pane to take focus
    up.setFocusTraversable(false);
    down.setFocusTraversable(false);
    left.setFocusTraversable(false);
    right.setFocusTraversable(false);
    Platform.runLater(gameView::requestFocus); // ensure focus after render

    return gameView;
  }

  // Handle loading and reusing images
  private Image getCachedImage(String path) {
    if (!imageCache.containsKey(path)) {
      imageCache.put(path, new Image(path)); // load once
    }
    return imageCache.get(path);
  }

  // Handle Keyboard Input
  private void onKey(KeyEvent e) {
    switch (e.getCode()) {
      case UP -> controller.moveUp();
      case DOWN -> controller.moveDown();
      case LEFT -> controller.moveLeft();
      case RIGHT -> controller.moveRight();
      default -> {}
    }
  }
}
