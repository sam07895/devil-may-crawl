package com.comp301.a08dungeon.view;

import com.comp301.a08dungeon.controller.Controller;
import com.comp301.a08dungeon.controller.ControllerImpl;
import com.comp301.a08dungeon.model.Model;
import com.comp301.a08dungeon.model.ModelImpl;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AppLauncher extends Application {
  @Override
  public void start(Stage stage) {
    stage.setTitle("Samantha's Dungeon Crawler");

    Model model = new ModelImpl(6, 6);

    Controller controller = new ControllerImpl(model);

    Scene scene = new Scene(new StackPane(), 600, 600);

    View view = new View(controller, model, scene);

    scene.setRoot(view.render());
    scene.getStylesheets().add("dungeon.css");

    model.addObserver(view);

    stage.setScene(scene);
    stage.show();
  }
}
