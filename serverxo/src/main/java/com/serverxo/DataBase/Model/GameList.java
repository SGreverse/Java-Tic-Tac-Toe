package com.serverxo.DataBase.Model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;

public class GameList extends ArrayList<GameRecord> {
    public GameList() {
        super();
    }
    public GameList(Collection<? extends BaseEntity> lst) {
        super(lst.stream().map(e -> (GameRecord)e).collect(Collectors.toList()));
    }
}
