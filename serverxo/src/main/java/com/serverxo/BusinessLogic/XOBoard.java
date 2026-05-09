package com.serverxo.BusinessLogic;

public class XOBoard {
    public int N;
    public char[][] grid;
    public XOBoard(int N) {
        super();
        this.grid=new char[N][N];
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                grid[r][c] = ' ';
            }
        }
        this.N = N;
    }
    public void setSquare(int row,int col,char text){
        this.grid[row][col]=text;
        
    }
    public boolean  isLegalMove(int row,int col){
        return this.grid[row][col]==' ';
    }
    
    public boolean checkWin(int row, int col, String player) { //player is "X" or "O"
        boolean rowWin = true;
        for (int i = 0; i < N; i++) {
            if (!player.equals(String.valueOf(grid[row][i]))) {
                rowWin = false;
                break;
            }
        }
        if (rowWin) return true;

        boolean colWin = true;
        for (int i = 0; i < N; i++) {
            if (!player.equals(String.valueOf(grid[i][col]))) {
                colWin = false;
                break;
            }
        }
        if (colWin) return true;

        if (row == col) {
            boolean diagWin = true;
            for (int i = 0; i < N; i++) {
                if (!player.equals(String.valueOf(grid[i][i]))) {
                    diagWin = false;
                    break;
                }
            }
            if (diagWin) return true;
        }

        if (row + col == N - 1) {
            boolean antiDiagWin = true;
            for (int i = 0; i < N; i++) {
                if (!player.equals(String.valueOf(grid[i][N - 1 - i]))) {
                    antiDiagWin = false;
                    break;
                }
            }
            if (antiDiagWin) return true;
        }

        return false;
    }
    public boolean isFull() {
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                if (grid[r][c] == ' ') {
                    return false;
                }
            }
        }
        return true;
    }



}
