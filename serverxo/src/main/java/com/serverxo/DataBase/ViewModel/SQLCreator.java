package com.serverxo.DataBase.ViewModel;

import java.sql.PreparedStatement;

import com.serverxo.DataBase.Model.BaseEntity;

@FunctionalInterface
public interface SQLCreator {
    PreparedStatement CreateSql(BaseEntity entity);
}
