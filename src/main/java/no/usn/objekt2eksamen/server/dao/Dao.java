package no.usn.objekt2eksamen.server.dao;

import java.util.List;

public interface Dao<T> {
    void add(T t);

    void remove(T t);

    T get(int id);

    List<T> getAll();

    void update(T t);
}
