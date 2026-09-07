package com.mycompany.project;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ItemHandler {

    public static class Item {

        public int id;
        public String name;
        public int quantityAvailable;
        public String strand;

        public Item(
                int id,
                String name,
                int quantityAvailable,
                String strand
        ) {

            this.id = id;
            this.name = name;
            this.quantityAvailable = quantityAvailable;
            this.strand = strand;

        }
    }

    public static class BorrowResult {

        public boolean success;
        public String message;

        public BorrowResult(
                boolean success,
                String message
        ) {

            this.success = success;
            this.message = message;

        }

    }

    /**
     * One row of borrow_records, joined with the item's name — used for the
     * dashboard's Borrowed Items / Returned Items / All Logs views.
     */
    public static class BorrowRecord {

        public final int id;
        public final int itemId;
        public final String itemName;
        public final int quantity;
        public final String borrowDate;
        public final String expectedReturn;
        public final String actualReturn;
        public final String status;

        public BorrowRecord(
                int id,
                int itemId,
                String itemName,
                int quantity,
                String borrowDate,
                String expectedReturn,
                String actualReturn,
                String status
        ) {
            this.id = id;
            this.itemId = itemId;
            this.itemName = itemName;
            this.quantity = quantity;
            this.borrowDate = borrowDate;
            this.expectedReturn = expectedReturn;
            this.actualReturn = actualReturn;
            this.status = status;
        }
    }

    // GET ALL CLASSROOM ITEMS

    public static List<Item> getAllItems() {

        List<Item> items = new ArrayList<>();

        String sql =
                "SELECT id,item_name,quantity_available,strand "
                        + "FROM items "
                        + "ORDER BY item_name";

        try (
                Connection conn =
                        DatabaseHandler.getConnection();

                PreparedStatement ps =
                        conn.prepareStatement(sql);

                ResultSet rs =
                        ps.executeQuery()
        ) {

            while (rs.next()) {

                items.add(
                        new Item(

                                rs.getInt("id"),

                                rs.getString("item_name"),

                                rs.getInt("quantity_available"),

                                rs.getString("strand")

                        )
                );

            }

        } catch (SQLException e) {

            e.printStackTrace();

        }

        return items;

    }

    // ITEMS FOR ONE STRAND — used by the Borrow wizard's item grid.
    // strand must be exactly "ICT", "EIM", "HE", or "CAREGIVING".

    public static List<Item> getItemsByStrand(String strand) {

        List<Item> items = new ArrayList<>();

        String sql =
                "SELECT id,item_name,quantity_available,strand "
                        + "FROM items "
                        + "WHERE strand=? "
                        + "ORDER BY item_name";

        try (
                Connection conn = DatabaseHandler.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, strand);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new Item(
                            rs.getInt("id"),
                            rs.getString("item_name"),
                            rs.getInt("quantity_available"),
                            rs.getString("strand")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;

    }

    // BORROW ITEM

    public static BorrowResult borrowItem(

            int userId,

            int itemId,

            int quantity,

            String borrowDate,

            String returnDate

    ) {

        String checkSQL =
                "SELECT quantity_available "
                        + "FROM items "
                        + "WHERE id=? FOR UPDATE";

        String updateSQL =
                "UPDATE items "
                        + "SET quantity_available = quantity_available - ? "
                        + "WHERE id=?";

        String insertSQL =
                "INSERT INTO borrow_records "
                        + "(user_id,item_id,quantity,"
                        + "borrow_date,expected_return,status)"
                        + "VALUES(?,?,?,?,?,'BORROWED')";

        try (
                Connection conn =
                        DatabaseHandler.getConnection()
        ) {

            conn.setAutoCommit(false);

            int available;

            PreparedStatement check =
                    conn.prepareStatement(checkSQL);

            check.setInt(1, itemId);

            ResultSet rs =
                    check.executeQuery();

            if (!rs.next()) {

                conn.rollback();

                return new BorrowResult(
                        false,
                        "Item does not exist."
                );

            }

            available =
                    rs.getInt("quantity_available");

            if (quantity > available) {

                conn.rollback();

                return new BorrowResult(
                        false,
                        "Not enough available stock."
                );

            }

            PreparedStatement update =
                    conn.prepareStatement(updateSQL);

            update.setInt(1, quantity);

            update.setInt(2, itemId);

            update.executeUpdate();

            PreparedStatement insert =
                    conn.prepareStatement(insertSQL);

            insert.setInt(1, userId);

            insert.setInt(2, itemId);

            insert.setInt(3, quantity);

            insert.setString(4, borrowDate);

            insert.setString(5, returnDate);

            insert.executeUpdate();

            conn.commit();

            return new BorrowResult(
                    true,
                    "Borrow successful."
            );

        } catch (SQLException e) {

            e.printStackTrace();

            return new BorrowResult(
                    false,
                    "Database error."
            );

        }

    }

    // RETURN ITEM
    //
    // NOTE: requires an `actual_return` column on borrow_records:
    //   ALTER TABLE borrow_records ADD COLUMN actual_return VARCHAR(20) NULL;

    public static BorrowResult returnItem(int borrowRecordId) {

        String selectSQL =
                "SELECT item_id,quantity,status "
                        + "FROM borrow_records "
                        + "WHERE id=? FOR UPDATE";

        String updateRecordSQL =
                "UPDATE borrow_records "
                        + "SET status='RETURNED', actual_return=? "
                        + "WHERE id=?";

        String updateItemSQL =
                "UPDATE items "
                        + "SET quantity_available = quantity_available + ? "
                        + "WHERE id=?";

        try (
                Connection conn =
                        DatabaseHandler.getConnection()
        ) {

            conn.setAutoCommit(false);

            PreparedStatement select =
                    conn.prepareStatement(selectSQL);

            select.setInt(1, borrowRecordId);

            ResultSet rs =
                    select.executeQuery();

            if (!rs.next()) {

                conn.rollback();

                return new BorrowResult(
                        false,
                        "Borrow record not found."
                );

            }

            String status = rs.getString("status");

            if ("RETURNED".equalsIgnoreCase(status)) {

                conn.rollback();

                return new BorrowResult(
                        false,
                        "This item was already returned."
                );

            }

            int itemId = rs.getInt("item_id");
            int quantity = rs.getInt("quantity");

            PreparedStatement updateRecord =
                    conn.prepareStatement(updateRecordSQL);

            updateRecord.setString(1, LocalDate.now().toString());
            updateRecord.setInt(2, borrowRecordId);

            updateRecord.executeUpdate();

            PreparedStatement updateItem =
                    conn.prepareStatement(updateItemSQL);

            updateItem.setInt(1, quantity);
            updateItem.setInt(2, itemId);

            updateItem.executeUpdate();

            conn.commit();

            return new BorrowResult(
                    true,
                    "Item returned successfully."
            );

        } catch (SQLException e) {

            e.printStackTrace();

            return new BorrowResult(
                    false,
                    "Database error."
            );

        }

    }

    // BORROWED ITEMS (active) FOR A USER — dashboard "Borrowed Items" tab

    public static List<BorrowRecord> getBorrowedItems(int userId) {
        return getRecords(userId, "BORROWED");
    }

    // RETURNED ITEMS FOR A USER — dashboard "Returned Items" tab

    public static List<BorrowRecord> getReturnedItems(int userId) {
        return getRecords(userId, "RETURNED");
    }

    // ALL BORROW/RETURN ACTIVITY FOR A USER — dashboard "All Logs" tab

    public static List<BorrowRecord> getAllLogs(int userId) {
        return getRecords(userId, null);
    }

    private static List<BorrowRecord> getRecords(int userId, String statusFilter) {

        List<BorrowRecord> records = new ArrayList<>();

        String sql =
                "SELECT br.id,br.item_id,i.item_name,br.quantity,"
                        + "br.borrow_date,br.expected_return,br.actual_return,br.status "
                        + "FROM borrow_records br "
                        + "JOIN items i ON br.item_id = i.id "
                        + "WHERE br.user_id=?"
                        + (statusFilter != null ? " AND br.status=?" : "")
                        + " ORDER BY br.borrow_date DESC";

        try (
                Connection conn =
                        DatabaseHandler.getConnection();

                PreparedStatement ps =
                        conn.prepareStatement(sql)
        ) {

            ps.setInt(1, userId);

            if (statusFilter != null) {
                ps.setString(2, statusFilter);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    records.add(new BorrowRecord(
                            rs.getInt("id"),
                            rs.getInt("item_id"),
                            rs.getString("item_name"),
                            rs.getInt("quantity"),
                            rs.getString("borrow_date"),
                            rs.getString("expected_return"),
                            rs.getString("actual_return"),
                            rs.getString("status")
                    ));

                }

            }

        } catch (SQLException e) {

            e.printStackTrace();

        }

        return records;

    }

    // ---------- Admin: manage items ----------

    public static BorrowResult addItem(String name, int quantity, String strand) {

        String sql = "INSERT INTO items(item_name,quantity_available,strand) VALUES(?,?,?)";

        try (
                Connection conn = DatabaseHandler.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, name);
            ps.setInt(2, quantity);
            ps.setString(3, strand);
            ps.executeUpdate();

            return new BorrowResult(true, "Item added.");

        } catch (SQLException e) {
            e.printStackTrace();
            return new BorrowResult(false, "Database error.");
        }
    }

    public static BorrowResult updateItem(int id, String name, int quantity, String strand) {

        String sql = "UPDATE items SET item_name=?, quantity_available=?, strand=? WHERE id=?";

        try (
                Connection conn = DatabaseHandler.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, name);
            ps.setInt(2, quantity);
            ps.setString(3, strand);
            ps.setInt(4, id);
            int rows = ps.executeUpdate();

            if (rows == 0) {
                return new BorrowResult(false, "Item not found.");
            }

            return new BorrowResult(true, "Item updated.");

        } catch (SQLException e) {
            e.printStackTrace();
            return new BorrowResult(false, "Database error.");
        }
    }

    public static BorrowResult deleteItem(int id) {

        String sql = "DELETE FROM items WHERE id=?";

        try (
                Connection conn = DatabaseHandler.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setInt(1, id);
            int rows = ps.executeUpdate();

            if (rows == 0) {
                return new BorrowResult(false, "Item not found.");
            }

            return new BorrowResult(true, "Item deleted.");

        } catch (SQLException e) {
            e.printStackTrace();
            // Most likely a foreign-key conflict — the item still has borrow_records rows.
            return new BorrowResult(false,
                    "Could not delete item (it may still have borrow records).");
        }
    }

    // ---------- Admin: system-wide borrow/return activity ----------

    /** BorrowRecord plus who borrowed it — used by the admin "All Borrow Records" screen. */
    public static class AdminBorrowRecord {

        public final int id;
        public final int itemId;
        public final String itemName;
        public final int quantity;
        public final String borrowDate;
        public final String expectedReturn;
        public final String actualReturn;
        public final String status;
        public final int userId;
        public final String username;
        public final String fullName;

        public AdminBorrowRecord(
                int id, int itemId, String itemName, int quantity,
                String borrowDate, String expectedReturn, String actualReturn, String status,
                int userId, String username, String fullName
        ) {
            this.id = id;
            this.itemId = itemId;
            this.itemName = itemName;
            this.quantity = quantity;
            this.borrowDate = borrowDate;
            this.expectedReturn = expectedReturn;
            this.actualReturn = actualReturn;
            this.status = status;
            this.userId = userId;
            this.username = username;
            this.fullName = fullName;
        }
    }

    public static List<AdminBorrowRecord> getAllBorrowRecordsSystemWide() {

        List<AdminBorrowRecord> records = new ArrayList<>();

        String sql =
                "SELECT br.id,br.item_id,i.item_name,br.quantity,"
                        + "br.borrow_date,br.expected_return,br.actual_return,br.status,"
                        + "u.id AS user_id,u.username,u.full_name "
                        + "FROM borrow_records br "
                        + "JOIN items i ON br.item_id = i.id "
                        + "JOIN users u ON br.user_id = u.id "
                        + "ORDER BY br.borrow_date DESC";

        try (
                Connection conn = DatabaseHandler.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {
                records.add(new AdminBorrowRecord(
                        rs.getInt("id"),
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        rs.getInt("quantity"),
                        rs.getString("borrow_date"),
                        rs.getString("expected_return"),
                        rs.getString("actual_return"),
                        rs.getString("status"),
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("full_name")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return records;
    }

}