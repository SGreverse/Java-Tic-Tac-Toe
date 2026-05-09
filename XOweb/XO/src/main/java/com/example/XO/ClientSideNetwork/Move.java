package com.example.XO.ClientSideNetwork;

import java.io.Serializable;

public class Move implements  Serializable {
    public int PlayerId;
    public int GameId;
    public int Row;
    public int Col;
    public Move(int id, int game, int row, int col) {
        super();
        this.PlayerId = id;
        this.GameId = game;
        this.Row= row;
        this.Col = col;
    }
}

