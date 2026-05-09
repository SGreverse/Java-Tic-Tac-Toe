package com.xo;

public enum Level {
    EASY(3),
    MEDIUM(4),
    HARD(5);
    
    private final int size;
    
    Level(int size) {
        this.size = size;
    }
    
    public int getSize() {
        return size;
    }
}