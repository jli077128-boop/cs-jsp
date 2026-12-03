package com.lab2.dao;

import com.lab2.entity.Ticket;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** 工单 DAO：只负责和数据库打交道，使用 JDBC PreparedStatement */
public class TicketDao {

    private static final String URL = "jdbc:mysql://localhost:3307/lab_db"
            + "?useUnicode=true&characterEncoding=utf8&connectionTimeZone=%2B08:00"
            + "&forceConnectionTimeZoneToSession=true&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "lab_user";
    private static final String PASSWORD = "ChangeMe@123";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");   // 加载 MySQL 8 驱动
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** 查询全部工单，按创建时间倒序 */
    public List<Ticket> findAll() throws SQLException {
        String sql = "SELECT id, title, category, priority, content, create_time "
                   + "FROM ticket ORDER BY create_time DESC, id DESC";
        List<Ticket> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {                      // 结果集逐行映射为实体
                Ticket t = new Ticket();
                t.setId(rs.getLong("id"));
                t.setTitle(rs.getString("title"));
                t.setCategory(rs.getString("category"));
                t.setPriority(rs.getString("priority"));
                t.setContent(rs.getString("content"));
                Timestamp ts = rs.getTimestamp("create_time");
                t.setCreateTime(ts == null ? null : ts.toLocalDateTime());
                list.add(t);
            }
        } finally {                                  // 按 ResultSet → Statement → Connection 逆序关闭
            if (rs != null) try { rs.close(); } catch (SQLException ignored) { }
            if (ps != null) try { ps.close(); } catch (SQLException ignored) { }
            if (conn != null) try { conn.close(); } catch (SQLException ignored) { }
        }
        return list;
    }

    /** 新增工单，返回影响行数 */
    public int insert(Ticket t) throws SQLException {
        String sql = "INSERT INTO ticket (title, category, priority, content) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, t.getTitle());           // 占位符赋值，防止 SQL 注入
            ps.setString(2, t.getCategory());
            ps.setString(3, t.getPriority());
            ps.setString(4, t.getContent());
            return ps.executeUpdate();
        } finally {
            if (ps != null) try { ps.close(); } catch (SQLException ignored) { }
            if (conn != null) try { conn.close(); } catch (SQLException ignored) { }
        }
    }
}
