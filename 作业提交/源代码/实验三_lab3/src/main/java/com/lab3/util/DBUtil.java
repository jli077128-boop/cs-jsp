package com.lab3.util;

import com.lab3.exception.DaoException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** 公共数据库工具类：统一加载驱动、读取配置、获取连接 */
public final class DBUtil {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("类路径下找不到 db.properties");
            }
            PROPS.load(in);
            Class.forName(PROPS.getProperty("jdbc.driver"));
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBUtil() { }

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(PROPS.getProperty("jdbc.url"),
                    PROPS.getProperty("jdbc.username"), PROPS.getProperty("jdbc.password"));
        } catch (SQLException e) {
            throw new DaoException("获取数据库连接失败", e);
        }
    }
}
