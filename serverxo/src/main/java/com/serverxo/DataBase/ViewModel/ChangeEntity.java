package com.serverxo.DataBase.ViewModel;

import com.serverxo.DataBase.Model.BaseEntity;

public class ChangeEntity {
    private final SQLCreator sqlCreator;
    private final BaseEntity entity;
    private final boolean isNew;

    public boolean isNew() {
        return isNew;
    }

    public SQLCreator getSqlCreator() {
        return sqlCreator;
    }

    public BaseEntity getEntity() {
        return entity;
    }


    public ChangeEntity(SQLCreator sqlCreator, BaseEntity entity, boolean isNew) {
        this.sqlCreator = sqlCreator;
        this.entity = entity;
        this.isNew = isNew;
    }

}
