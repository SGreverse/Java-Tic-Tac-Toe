package com.xo;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
public class XOBoard {
    public int N;
    public StringProperty[][] grid;
    public XOBoard(int N) {
        super();
        this.grid=new StringProperty[N][N];
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                grid[r][c] = new SimpleStringProperty("");
            }
        }
        this.N = N;
    }
    public boolean isSquareEmpty(int row,int col){
        
        return this.grid[row][col].get().isEmpty();
    }
    public void setSquare(int row,int col,String text){
        this.grid[row][col].set(text);
        
    }



}
