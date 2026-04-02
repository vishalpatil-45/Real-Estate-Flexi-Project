package com.realestate.interfaces;

import java.util.List;

// OOPs: interface contract for CRUD/Select behavior.
public interface IDatabaseRepository<T> {
    void insert(T entity) throws Exception;
    void update(T entity) throws Exception;
    void delete(int id) throws Exception;
    T selectById(int id) throws Exception;
    List<T> selectAll() throws Exception;
}
