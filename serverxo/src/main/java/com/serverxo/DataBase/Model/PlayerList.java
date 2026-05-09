package com.serverxo.DataBase.Model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;


public class PlayerList extends ArrayList<Player> {
    public PlayerList() {
        super();
    }
    public PlayerList(Collection<? extends BaseEntity> lst) {
        super(lst.stream().map(e -> (Player)e).collect(Collectors.toList()));
    }
}
