package com.mycompany.kursova;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ArticleRepository {
    private final Connection conn;

    public ArticleRepository(Connect db) {
        conn = db.getConnection();
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) AS count FROM Articles";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("count");
            }
        }
        return 0;
    }

    public List<Article> loadAll() throws SQLException {
        return loadFiltered(null, null);
    }

    public List<String> loadGroups() throws SQLException {
        String sql = """
            SELECT DISTINCT ArticleGroup
            FROM Articles
            ORDER BY ArticleGroup ASC
        """;
        List<String> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(rs.getString("ArticleGroup"));
            }
        }
        return result;
    }

    public List<Supplier> loadSuppliers() throws SQLException {
        String sql = """
            SELECT SupplierID, Name, SupplierType, City
            FROM Suppliers
            ORDER BY Name ASC
        """;
        List<Supplier> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(new Supplier(
                    rs.getString("SupplierID"),
                    rs.getString("Name"),
                    rs.getString("SupplierType"),
                    rs.getString("City")
                ));
            }
        }
        return result;
    }

    public List<Article> loadFiltered(String group, String searchText) throws SQLException {
        String sql = """
            SELECT a.ArticleID, a.ArticleGroup, a.Name, a.Barcode,
                   a.UnitPrice, a.Suppliers_SupplierID, s.Name AS SupplierName
            FROM Articles a
            LEFT JOIN Suppliers s ON a.Suppliers_SupplierID = s.SupplierID
            WHERE (? IS NULL OR a.ArticleGroup = ?)
              AND (? IS NULL OR a.Name LIKE ? OR a.Barcode LIKE ?)
            ORDER BY a.Name ASC
        """;
        List<Article> result = new ArrayList<>();
        String pattern = (searchText == null || searchText.isBlank())
                ? null : "%" + searchText.trim() + "%";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, group);
            stmt.setString(2, group);
            stmt.setString(3, pattern);
            stmt.setString(4, pattern);
            stmt.setString(5, pattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(readArticle(rs));
                }
            }
        }
        return result;
    }

    private Article readArticle(ResultSet rs) throws SQLException {
        return new Article(
            rs.getString("ArticleID"),
            rs.getString("ArticleGroup"),
            rs.getString("Name"),
            rs.getString("Barcode"),
            rs.getDouble("UnitPrice"),
            rs.getString("Suppliers_SupplierID"),
            rs.getString("SupplierName")
        );
    }

    public int insert(Article a) throws SQLException {
        String sql = """
            INSERT INTO Articles (ArticleID, ArticleGroup, Name, Barcode, UnitPrice, Suppliers_SupplierID)
            VALUES (?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, a.getArticleID());
            stmt.setString(2, a.getArticleGroup());
            stmt.setString(3, a.getName());
            stmt.setString(4, a.getBarcode());
            stmt.setDouble(5, a.getUnitPrice());
            stmt.setString(6, a.getSupplierID());
            return stmt.executeUpdate();
        }
    }

    public int updatePrice(String articleID, double newPrice) throws SQLException {
        String sql = """
            UPDATE Articles
            SET UnitPrice = ?
            WHERE ArticleID = ?
        """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, newPrice);
            stmt.setString(2, articleID);
            return stmt.executeUpdate();
        }
    }

    public int delete(String articleID) throws SQLException {
        String sql = "DELETE FROM Articles WHERE ArticleID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, articleID);
            return stmt.executeUpdate();
        }
    }
}
