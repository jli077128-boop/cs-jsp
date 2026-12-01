package com.kmu.cs.util;

import org.apache.commons.dbcp2.BasicDataSource;
import org.apache.commons.dbcp2.BasicDataSourceFactory;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库工具类：读取 src/main/resources/dbcpconfig.properties，
 * 再用环境变量 CS_DB_URL / CS_DB_USER / CS_DB_PASSWORD（或 JVM 参数 -Dcs.db.url / -Dcs.db.user / -Dcs.db.password）覆盖，
 * 这样数据库密码不用写进仓库，部署时由 Tomcat 的 setenv.sh、systemd 或 docker-compose 注入。
 * 之后
 * 用 BasicDataSourceFactory.createDataSource(props) 创建 Apache Commons DBCP2 连接池（与课堂 02_strutsRegist 相同）。
 * 另外用 ThreadLocal 绑定连接实现简单的“手动事务”（beginTx / commit / rollback），
 * 同一个线程里的多个 DAO 调用会共用同一个连接，从而处于同一个事务中。
 */
public final class DBUtil {

    private static volatile BasicDataSource dataSource;
    private static final ThreadLocal<Connection> TX = new ThreadLocal<>();
    /** 实际生效的配置来源，健康检查页面显示用（不含密码） */
    private static volatile String configSource = "未初始化";
    private static volatile String jdbcUrl = "";
    /** 最近一次连接池初始化失败的根因（例如 Access denied），健康检查和错误提示里显示，方便排查 */
    private static volatile String lastInitError = null;

    private DBUtil() {
    }

    /** 由 AppContextListener 在应用启动时调用；第一次取连接时也会懒加载 */
    public static synchronized void init() {
        if (dataSource != null) return;
        Properties p = new Properties();
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("dbcpconfig.properties")) {
            if (in == null) throw new IllegalStateException("找不到 dbcpconfig.properties");
            p.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
        } catch (java.io.IOException e) {
            throw new IllegalStateException("读取 dbcpconfig.properties 失败", e);
        }
        StringBuilder src = new StringBuilder();
        override(p, "url", "CS_DB_URL", "cs.db.url", src);
        override(p, "username", "CS_DB_USER", "cs.db.user", src);
        override(p, "password", "CS_DB_PASSWORD", "cs.db.password", src);
        configSource = src.length() == 0 ? "dbcpconfig.properties" : "dbcpconfig.properties + 覆盖(" + src + ")";
        jdbcUrl = p.getProperty("url", "");
        System.out.println("[智服 AI] 数据库配置来源：" + configSource + "，url=" + jdbcUrl + "，user=" + p.getProperty("username"));
        try {
            // DBCP 工厂方法：按 properties 里的 driverClassName/url/username/password/initialSize/maxTotal... 创建连接池
            dataSource = BasicDataSourceFactory.createDataSource(p);
            lastInitError = null;
        } catch (Exception e) {
            // 数据库没启动时应用也能先起来，访问时再重试并报错
            dataSource = null;
            Throwable root = e;
            while (root.getCause() != null && root.getCause() != root) root = root.getCause();
            lastInitError = root.getClass().getSimpleName() + ": " + root.getMessage();
            System.err.println("[智服 AI] DBCP 连接池初始化失败（请检查 MySQL 是否启动、dbcpconfig.properties 账号密码）：" + e.getMessage());
        }
    }

    /** 环境变量优先，其次 JVM 系统属性；都没有就保留 properties 文件里的值 */
    private static void override(Properties p, String key, String env, String sysProp, StringBuilder src) {
        String v = System.getenv(env);
        String from = env;
        if (v == null || v.isEmpty()) {
            v = System.getProperty(sysProp);
            from = "-D" + sysProp;
        }
        if (v != null && !v.isEmpty()) {
            p.setProperty(key, v);
            if (src.length() > 0) src.append(", ");
            src.append(from);
        }
    }

    public static String configSource() { return configSource; }

    /** 去掉 ? 后面的参数，只显示 host:port/库名 */
    public static String jdbcUrlShort() {
        int q = jdbcUrl.indexOf('?');
        return q > 0 ? jdbcUrl.substring(0, q) : jdbcUrl;
    }

    private static BasicDataSource ds() throws SQLException {
        if (dataSource == null) init();
        if (dataSource == null) throw new SQLException("数据库连接失败，请检查 MySQL 是否启动，以及 CS_DB_URL / CS_DB_USER / CS_DB_PASSWORD 或 dbcpconfig.properties 中的账号密码"
                + (lastInitError == null ? "" : "（原因：" + lastInitError + "）"));
        return dataSource;
    }

    /** 取连接：如果当前线程开启了事务，返回事务连接 */
    public static Connection getConnection() throws SQLException {
        Connection tx = TX.get();
        if (tx != null) return tx;
        return ds().getConnection();
    }

    /** 当前连接是否是事务连接（事务连接由 commit/rollback 负责关闭） */
    public static boolean inTx(Connection c) {
        return c != null && c == TX.get();
    }

    public static void beginTx() throws SQLException {
        Connection c = ds().getConnection();
        c.setAutoCommit(false);
        TX.set(c);
    }

    public static void commit() {
        Connection c = TX.get();
        if (c == null) return;
        try {
            c.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            closeTx(c);
        }
    }

    public static void rollback() {
        Connection c = TX.get();
        if (c == null) return;
        try {
            c.rollback();
        } catch (SQLException ignored) {
        } finally {
            closeTx(c);
        }
    }

    private static void closeTx(Connection c) {
        TX.remove();
        try {
            c.setAutoCommit(true);
            c.close();
        } catch (SQLException ignored) {
        }
    }

    public static synchronized void shutdown() {
        if (dataSource != null) {
            try {
                dataSource.close();
            } catch (SQLException ignored) {
            }
            dataSource = null;
        }
    }
}
