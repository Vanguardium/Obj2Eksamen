package com.example.objekt2eksamentest.server;

import com.example.objekt2eksamentest.server.dao.BrukerDao;
import com.example.objekt2eksamentest.server.konfigurasjon.DbUtil;
import com.example.objekt2eksamentest.server.modell.Bruker;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    // TODO: Exception handling
    public static void main(String[] args) throws SQLException {
        Connection connection = DbUtil.getConnection();
        BrukerDao brukerDao = new BrukerDao(connection);
        Bruker bruker = brukerDao.getByUsername("leder1");
        System.out.println(bruker);
        connection.close();
    }
}
