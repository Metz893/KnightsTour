package com.metz;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;
import java.util.Stack;

/* 
 * JavaFX App
 */

public class App extends Application {

    private static Scene scene;    
    public static final int NUMROWS = 5;
    public static final int NUMCOLS = 5;
    private Location currentLoc = null;
    private AnimationTimer animationTimer;

    HashMap<Location, ArrayList<Location>> exhaustedList;//Maps a location with a the visited locations
    Stack<Location> stack;//History of moves
    int board[][];//Number board that shows each move in sequence
    int moveCount = 1;
    boolean isRunning = false;
    boolean step = false;
    boolean firstStepTimePiece = true;

    @Override
    public void start(Stage stage) throws IOException {
        KnightTourVC knightTourVC = new KnightTourVC(this);
        scene = new Scene(knightTourVC.getPane(), 1024, 768);
        stage.setTitle("Knights Tour");
        stage.setScene(scene);

        //Initialize data structures
        exhaustedList = new HashMap<>();
        stack = new Stack<>();
        board = new int[NUMROWS][NUMCOLS];

        animationTimer = new AnimationTimer() {
            private long timerDelay = 1;
            private long lastUpdate = timerDelay;
            
            @Override
            public void handle(long now) {
                if (firstStepTimePiece == true && moveCount == 2) {
                    lastUpdate = now;
                    firstStepTimePiece = false;
                }
                if (isRunning || step ) { 
                    if (now - lastUpdate >= timerDelay) {
                        //get possible moves
                        ArrayList<Location> locs = getPossibleMoves(currentLoc);

                        if (locs.size() >0 ){
                            //Chose a move
                            Location nextLoc = chooseMove(locs);

                            //Move and Update Data
                            if (nextLoc != null ) {
                                board[nextLoc.getRow()][nextLoc.getCol()] = moveCount;
                                moveCount++;
                                addToExhausted(currentLoc, nextLoc);
                                currentLoc = nextLoc;
                                stack.push(currentLoc);
                            }
                        }
                        else if (stack.size() != NUMROWS * NUMCOLS) {//no movves and no† won
                            //BackTrack
                            Location removeLoc = stack.pop();
                            currentLoc = stack.peek();
                            board[removeLoc.getRow()][removeLoc.getCol()] = 0;
                            deleteFromExhausted(removeLoc);
                            moveCount--;
                        }
                        else {//We are done

                            
                        }
                        lastUpdate = now;
                        step = false;

                        System.out.println("-------------------------------------------------");
                        System.out.println("Stack: " + getStack());
                        System.out.println("Exhausted: \n" + exhaustedToString());
                        System.out.println("-------------------------------------------------");
                    } 
                }
            //draw last
            knightTourVC.draw(currentLoc, getPossibleMoves(currentLoc), board);
            }  
        };
        animationTimer.start();

        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

    public static int getNumcols() {
        return NUMCOLS;
    }

    public Location getCurrentLoc() {
        return currentLoc;
    }

    public void setCurrentLoc(Location currentLoc) {
        this.currentLoc = currentLoc;
    }

    public int getBoardvalue(int row, int col) {
        return board[row][col];
    }

    public void setStartBoardvalue(int row, int col) {
        board[row][col] = 1;
        moveCount++;
        stack.push(new Location(row, col));
    }

    public void setIsRunning(boolean bool) {
        isRunning = bool;
    }

    public void setStep(boolean bool) {
        step = bool;
    }

    public Stack getStack() {
        return stack;
    }

    public String exhaustedToString() {
        String output = "";
        Set<Location> keys = exhaustedList.keySet();

        for (Location k : keys) {
            output += k + " : " + exhaustedList.get(k) + "\n";
        }

        return output;
    }

    public void deleteFromExhausted(Location origin) {
        System.out.println("deleted from exhausted: " + origin);
        System.out.println("--------------");
        System.out.println(exhaustedList.containsKey(origin));
        exhaustedList.remove(origin);
        System.out.println(exhaustedList.containsKey(origin));
        System.out.println();
    }

    public void addToExhausted(Location origin, Location destination) {
        //System.out.println("addToExhausted");
        //System.out.println("--------------");

       //If location from is not in the exhauseted list
       if (!exhaustedList.containsKey(origin)) {
            //System.out.println("Location origin not in exhausted");
            //add it to the list
            exhaustedList.put(origin, new ArrayList<Location>());

            //add the path to the list
            exhaustedList.get(origin).add(destination);

            //System.out.println("Added to exhausted list: " + exhaustedList.get(origin));
       }
       else { //Location already in exhaustedList
            //System.out.println("Origin is already in exhausted list");
            exhaustedList.get(origin).add(destination); //add the desitination into the list
            //System.out.println("Exhausted list is know: " + exhaustedList.get(origin));
       }
       System.out.println();
    }

    //Helper method for get PossibleMoves
    private boolean isValid(Location loc) {
        if (loc.getRow() < 0 || loc.getRow() >= NUMROWS || 
            loc.getCol() < 0 || loc.getCol() >= NUMCOLS || 
            board[loc.getRow()][loc.getCol()] != 0) {
                return false;
        }
        else {
            return true;
        }
    }

    public Location chooseMove(ArrayList<Location> locs) {
        if (locs == null || locs.size() == 0) {
            return null;
        }
        return locs.get(0);
    }

    public boolean isInExhausted(Location from, Location to) {
        ArrayList<Location> list = exhaustedList.get(from);

        if (list == null) {
            return false;
        }

        for (Location loc : list) {
            if (loc.equals(to)) {
                return true;
            }
        }

        return false;
    }

    //return array list of all possible moves
    public ArrayList<Location> getPossibleMoves(Location loc) {
        ArrayList<Location> moves = new ArrayList<>(); 

        if (loc == null) {
            return moves;
        }

        int row = loc.getRow();
        int col = loc.getCol();

        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                if (Math.abs(i) != Math.abs(j) && 
                    i != 0 && j != 0 && 
                    isValid(new Location(row+i, col+j)) && !isInExhausted(loc, new Location(row+i, col+j))) 
                    {
                        moves.add(new Location(row+i, col+j));
                }
            }
        }

        return moves;
    }
}