package com.comp301.a08dungeon.view;

import com.comp301.a08dungeon.controller.Controller;
import com.comp301.a08dungeon.model.Model;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class TitleScreenView implements FXComponent {
  private final Controller controller;
  private final Model model;
  private boolean hardMode = false;

  public TitleScreenView(Controller controller, Model model) {
    this.controller = controller;
    this.model = model;
  }

  @Override
  public Parent render() {
    StackPane titleScreen = new StackPane();
    titleScreen.getStyleClass().add("titleScreen");

    ImageView background = new ImageView(new Image("images/background.png"));
    background.setFitWidth(800);
    background.setFitHeight(600);
    background.setPreserveRatio(false);
    titleScreen.getChildren().add(background);

    VBox content = new VBox(20);
    content.setAlignment(Pos.CENTER);

    Label title = new Label("DEVIL MAY CRAWL");
    title.getStyleClass().add("titleScreen-title");

    Label highestScore = new Label("Highest Score: " + model.getHighScore());
    highestScore.getStyleClass().add("scores");

    Label lastScore = new Label("Last Score: " + model.getCurScore());
    lastScore.getStyleClass().add("scores");

    Label name = new Label("By Samantha Espinosa");
    name.getStyleClass().add("titleScreen-name");

    CheckBox hardModeToggle = new CheckBox("Hard Mode");
    hardModeToggle.getStyleClass().add("check-box");
    hardModeToggle.setOnAction(
        e -> {
          hardMode = hardModeToggle.isSelected();
        });

    Button button = new Button("Start Game");
    button.getStyleClass().add("titleScreen-button");
    button.setOnAction(e -> controller.startGame(hardMode));

    VBox difficulty = new VBox(10);
    difficulty.getChildren().addAll(button, hardModeToggle);
    difficulty.setAlignment(Pos.CENTER);

    content.getChildren().addAll(title, highestScore, lastScore, name, difficulty);

    titleScreen.getChildren().add(content);

    return titleScreen;
  }
}
