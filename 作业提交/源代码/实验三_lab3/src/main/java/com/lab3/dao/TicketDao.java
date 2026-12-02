package com.lab3.dao;

import com.lab3.entity.Ticket;
import com.lab3.exception.DaoException;
import com.lab3.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** 工单 DAO（重构后）：连接来自 DBUtil，资源用 try-with-resources 自动关闭 */
public class TicketDao {

    private static final String SQL_FIND_ALL =
            "SELECT id, title, category, priority, content, create_time FROM ticket ORDER BY create_time DESC, id DESC";
    private static final String SQL_INSERT =
            "INSERT INTO ticket (title, category, priority, content) VALUES (?, ?, ?, ?)";

    public List<Ticket> findAll() {
        List<Ticket> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DaoException("查询工单列表失败", e);
        }
    }

    public int insert(Ticket t) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, t.getTitle());
            ps.setString(2, t.getCategory());
            ps.setString(3, t.getPriority());
            ps.setString(4, t.getContent());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("新增工单失败", e);
        }
    }

    /** 结果集 → 实体，集中在一个方法里，新增查询方法时直接复用 */
    private Ticket mapRow(ResultSet rs) throws SQLException {
        Ticket t = new Ticket();
        t.setId(rs.getLong("id"));
        t.setTitle(rs.getString("title"));
        t.setCategory(rs.getString("category"));
        t.setPriority(rs.getString("priority"));
        t.setContent(rs.getString("content"));
        t.setCreateTime(rs.getTimestamp("create_time"));
        return t;
    }
}
