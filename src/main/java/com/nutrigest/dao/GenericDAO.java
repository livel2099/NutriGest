package com.nutrigest.dao;

import java.util.List;
import java.util.Optional;

public interface GenericDAO<T> {
    T create(T t) throws Exception;
    Optional<T> findById(int id) throws Exception;
    List<T> findAll() throws Exception;
    void update(T t) throws Exception;
    void delete(int id) throws Exception;
}
