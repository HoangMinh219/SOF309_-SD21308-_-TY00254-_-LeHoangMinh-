package com.polycoffee.DAO;

import java.util.List;

/** Các thao tác cơ bản với thực thể và khóa chính. */
public interface CrudDAO<E, ID> {
    ID insert(E entity);
    int update(E entity);
    int delete(ID id);
    List<E> findAll();
    E findById(ID id);
    List<E> findBySql(String sql, Object... parameters);
}
