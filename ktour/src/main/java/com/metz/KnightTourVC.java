package com.metz;

import java.util.ArrayList;
import java.util.Set;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;

public class KnightTourVC {

    private App app;
    private AnchorPane anchorPane;
    private Button startButton;
    private Button stepButton;
    private Label rowLabel; //Just text
    private Label colLabel;
    private TextField rowTextField;//user can input text
    private TextField colTextField;
    private Canvas canvas; //Place to draw graphics to
    private GraphicsContext gc; //Use a GC to draw to things

    public KnightTourVC(App app) {
        this.app = app;
        anchorPane = new AnchorPane();
        
        createGUI();
        attackListeners();
    }

    private void attackListeners() {
        startButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                handleButtonClicks(event);
            }
        });

        stepButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                handleButtonClicks(event);
            }
        });
    }

    /*
     * @param x x-coordinate
     * @param y y-coordinate
     * @param size size of the square in pixels
     * @param stroke size in pixels of the outline
     * @param color the color of the square
     */
    private void drawSingleSquare(int x, int y, int size, int stroke, Paint color) {
        //first draw black rectangle
        gc.setFill(Color.BLACK);
        gc.fillRect(x, y, size, size);

        //Draw slightly smaller colored rectangle on top
        gc.setFill(color);
        gc.fillRect(x+stroke, y+stroke, size-(stroke*2), size-(stroke*2));
    }

    public void drawMoves(ArrayList<Location> locs) {
        for (Location current: locs) {
            drawSingleSquare(current.getRow()*75, current.getCol()*75, 75, 3, Color.DARKBLUE);    
        }

        //remove this drawing if choosing a move is motified to be random, it will not work in that case
        //*******/
        Location nextMove = app.chooseMove(locs);
        if (nextMove != null)
            drawSingleSquare(nextMove.getRow()*75, nextMove.getCol()*75, 75, 3, Color.GREEN);    
    }
    public void draw(Location current, ArrayList<Location> possibleMoves, int board[][]) {
        for (int i = 0; i < App.NUMROWS; i++ ) {
            for (int j = 0; j < App.NUMCOLS; j++) {
                if (app.getCurrentLoc() != null && app.getCurrentLoc().equals(i,j)) {
                    drawSingleSquare(i*75, j*75, 75, 3, Color.CORNFLOWERBLUE);    
                }
                else if ((i+j) % 2 == 0) {
                    drawSingleSquare(i*75, j*75, 75, 3, Color.BISQUE);    
                }
                else {
                    drawSingleSquare(i*75, j*75, 75, 3, Color.DARKGREY);    
                }

                int boardVal = app.getBoardvalue(i, j);
                if (boardVal != 0) {
                    gc.setFill(Color.BLACK);
                    gc.setFont(new Font(30));
                    gc.fillText(app.getBoardvalue(i, j) + "", i * 75 + 26, j * 75 + 50);
                }
            }
        }

        drawMoves(possibleMoves);
    }

    private void handleButtonClicks(ActionEvent actionEvent) {
        if(actionEvent.getSource() == startButton) {
            String buttonText = startButton.getText();

            //If tour not currently running
            if (buttonText.equals("Start") || buttonText.equals("Continue")) {
                startButton.setText("Pause");
                app.setIsRunning(true);

                //if this is the first click, begin new tour
                if(app.getCurrentLoc() == null) {
                    try {
                        //This can crash
                        int row = Integer.parseInt(rowTextField.getText());
                        int col = Integer.parseInt(colTextField.getText());
                        Location loc = new Location(row, col);
                        app.setCurrentLoc(loc);
                        app.setStartBoardvalue(row, col);
                    }
                    catch (Exception e) {
                        rowTextField.setText("");
                        colTextField.setText("");
                        startButton.setText("Start");
                    }
                }
            }
            else {
                startButton.setText("Continue");
                app.setIsRunning(false);
            }
        } //end of start button

        if (actionEvent.getSource() == stepButton) {
            if (app.getCurrentLoc() == null) {
                try {
                    //This can crash
                    int row = Integer.parseInt(rowTextField.getText());
                    int col = Integer.parseInt(colTextField.getText());
                    Location loc = new Location(row, col);
                    app.setCurrentLoc(loc);
                    app.setStartBoardvalue(row, col);
                }
                catch (Exception e) {
                    rowTextField.setText("");
                    colTextField.setText("");
                }
            }
            else {
                app.setStep(true);
            }
        }
    }

    private void createGUI() {
        //Create the GUI element
        startButton = new Button("Start");
        startButton.setPrefWidth(100);
        //Anchor element to any four sides
        AnchorPane.setTopAnchor(startButton, 170.0);
        AnchorPane.setRightAnchor(startButton, 140.0);
        //Add element to side
        anchorPane.getChildren().add(startButton);

                //Create the GUI element
        stepButton = new Button("Step");
        stepButton.setPrefWidth(100);
        //Anchor element to any four sides
        AnchorPane.setTopAnchor(stepButton, 210.0);
        AnchorPane.setRightAnchor(stepButton, 140.0);
        //Add element to side
        anchorPane.getChildren().add(stepButton);

        rowLabel = new Label("Row:");
        rowLabel.setPrefWidth(100);
        //Anchor element to any four sides
        AnchorPane.setTopAnchor(rowLabel, 90.0);
        AnchorPane.setRightAnchor(rowLabel, 140.0);
        //Add element to side
        anchorPane.getChildren().add(rowLabel);

        colLabel = new Label("Col: ");
        colLabel.setPrefWidth(100);
        //Anchor element to any four sides
        AnchorPane.setTopAnchor(colLabel, 130.0);
        AnchorPane.setRightAnchor(colLabel, 140.0);
        //Add element to side
        anchorPane.getChildren().add(colLabel);

        rowTextField = new TextField("");
        rowTextField.setPrefWidth(35);
        //Anchor element to any four sides
        AnchorPane.setTopAnchor(rowTextField, 125.0);
        AnchorPane.setRightAnchor(rowTextField, 170.0);
        //Add element to side
        anchorPane.getChildren().add(rowTextField);

        colTextField = new TextField("");
        colTextField.setPrefWidth(35);
        //Anchor element to any four sides
        AnchorPane.setTopAnchor(colTextField, 85.0);
        AnchorPane.setRightAnchor(colTextField, 170.0);
        //Add element to side
        anchorPane.getChildren().add(colTextField);

        canvas = new Canvas(600, 600);
        gc = canvas.getGraphicsContext2D(); //draw 2D things on the canvas
        gc.setFill(Color.GREY);//Red as color
        gc.fillRect(0,0,600,600);//Fill entire area
        AnchorPane.setLeftAnchor(canvas, 50.0);
        AnchorPane.setTopAnchor(canvas, 100.0);
        anchorPane.getChildren().add(canvas);
    }

    public AnchorPane getPane() {
        return anchorPane;
    }

}
