package com.complaint.dao;

import com.complaint.db.DatabaseConnection;
import com.complaint.model.Category;
import com.complaint.model.Complaint;
import com.complaint.model.ComplaintResponse;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ComplaintDAO {
    private Connection getConn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // Generate unique complaint number
    public String generateComplaintNo() {
        String year = String.valueOf(LocalDate.now().getYear());
        String sql = "SELECT COUNT(*) FROM complaints WHERE complaint_no LIKE ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, "CMP-" + year + "-%");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1) + 1;
                return String.format("CMP-%s-%04d", year, count);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return "CMP-" + year + "-0001";
    }

    public int submitComplaint(Complaint c) {
        String sql = "INSERT INTO complaints (complaint_no, student_id, category_id, title, description, priority, status) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getComplaintNo());
            ps.setInt(2, c.getStudentId());
            ps.setInt(3, c.getCategoryId());
            ps.setString(4, c.getTitle());
            ps.setString(5, c.getDescription());
            ps.setString(6, c.getPriority());
            ps.setString(7, "PENDING");
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public List<Complaint> getComplaintsByStudent(int studentId) {
        List<Complaint> list = new ArrayList<>();
        String sql = "SELECT c.*, cat.name AS cat_name, u.full_name AS student_name, " +
                     "a.full_name AS assigned_name FROM complaints c " +
                     "JOIN categories cat ON c.category_id=cat.id " +
                     "JOIN users u ON c.student_id=u.id " +
                     "LEFT JOIN users a ON c.assigned_to=a.id " +
                     "WHERE c.student_id=? ORDER BY c.submitted_at DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapComplaint(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Complaint> getAllComplaints(String statusFilter, String priorityFilter, String searchText) {
        List<Complaint> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT c.*, cat.name AS cat_name, u.full_name AS student_name, " +
            "a.full_name AS assigned_name FROM complaints c " +
            "JOIN categories cat ON c.category_id=cat.id " +
            "JOIN users u ON c.student_id=u.id " +
            "LEFT JOIN users a ON c.assigned_to=a.id WHERE 1=1");

        List<Object> params = new ArrayList<>();
        if (statusFilter != null && !statusFilter.equals("ALL")) {
            sql.append(" AND c.status=?"); params.add(statusFilter);
        }
        if (priorityFilter != null && !priorityFilter.equals("ALL")) {
            sql.append(" AND c.priority=?"); params.add(priorityFilter);
        }
        if (searchText != null && !searchText.trim().isEmpty()) {
            sql.append(" AND (c.complaint_no LIKE ? OR c.title LIKE ? OR u.full_name LIKE ?)");
            String like = "%" + searchText.trim() + "%";
            params.add(like); params.add(like); params.add(like);
        }
        sql.append(" ORDER BY c.submitted_at DESC");

        try (PreparedStatement ps = getConn().prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapComplaint(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Complaint getComplaintById(int id) {
        String sql = "SELECT c.*, cat.name AS cat_name, u.full_name AS student_name, " +
                     "a.full_name AS assigned_name FROM complaints c " +
                     "JOIN categories cat ON c.category_id=cat.id " +
                     "JOIN users u ON c.student_id=u.id " +
                     "LEFT JOIN users a ON c.assigned_to=a.id WHERE c.id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapComplaint(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean updateComplaintStatus(int complaintId, String status, Integer assignedTo) {
        String resolvedSql = status.equals("RESOLVED") ? ", resolved_at=NOW()" : "";
        String sql = "UPDATE complaints SET status=?" + resolvedSql + ", assigned_to=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            if (assignedTo != null) ps.setInt(2, assignedTo); else ps.setNull(2, Types.INTEGER);
            ps.setInt(3, complaintId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateComplaintPriority(int complaintId, String priority) {
        String sql = "UPDATE complaints SET priority=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, priority);
            ps.setInt(2, complaintId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // Responses
    public boolean addResponse(ComplaintResponse resp) {
        String sql = "INSERT INTO complaint_responses (complaint_id, responder_id, message, is_internal) VALUES (?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, resp.getComplaintId());
            ps.setInt(2, resp.getResponderId());
            ps.setString(3, resp.getMessage());
            ps.setBoolean(4, resp.isInternal());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<ComplaintResponse> getResponses(int complaintId, boolean includeInternal) {
        List<ComplaintResponse> list = new ArrayList<>();
        String sql = "SELECT cr.*, u.full_name AS responder_name, u.role AS responder_role " +
                     "FROM complaint_responses cr JOIN users u ON cr.responder_id=u.id " +
                     "WHERE cr.complaint_id=?" + (includeInternal ? "" : " AND cr.is_internal=FALSE") +
                     " ORDER BY cr.created_at ASC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, complaintId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ComplaintResponse r = new ComplaintResponse();
                r.setId(rs.getInt("id"));
                r.setComplaintId(rs.getInt("complaint_id"));
                r.setResponderId(rs.getInt("responder_id"));
                r.setResponderName(rs.getString("responder_name"));
                r.setResponderRole(rs.getString("responder_role"));
                r.setMessage(rs.getString("message"));
                r.setInternal(rs.getBoolean("is_internal"));
                r.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Categories
    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT * FROM categories ORDER BY name";
        try (Statement st = getConn().createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                Category cat = new Category(rs.getInt("id"), rs.getString("name"));
                cat.setDescription(rs.getString("description"));
                list.add(cat);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Statistics for dashboard
    public int countByStatus(String status, Integer studentId) {
        String sql = studentId != null
            ? "SELECT COUNT(*) FROM complaints WHERE status=? AND student_id=?"
            : "SELECT COUNT(*) FROM complaints WHERE status=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            if (studentId != null) ps.setInt(2, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int countTotal(Integer studentId) {
        String sql = studentId != null
            ? "SELECT COUNT(*) FROM complaints WHERE student_id=?"
            : "SELECT COUNT(*) FROM complaints";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            if (studentId != null) ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // Audit log
    public void logAction(int complaintId, int userId, String action, String oldVal, String newVal) {
        String sql = "INSERT INTO audit_log (complaint_id, user_id, action, old_value, new_value) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, complaintId);
            ps.setInt(2, userId);
            ps.setString(3, action);
            ps.setString(4, oldVal);
            ps.setString(5, newVal);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private Complaint mapComplaint(ResultSet rs) throws SQLException {
        Complaint c = new Complaint();
        c.setId(rs.getInt("id"));
        c.setComplaintNo(rs.getString("complaint_no"));
        c.setStudentId(rs.getInt("student_id"));
        c.setStudentName(rs.getString("student_name"));
        c.setCategoryId(rs.getInt("category_id"));
        c.setCategoryName(rs.getString("cat_name"));
        c.setTitle(rs.getString("title"));
        c.setDescription(rs.getString("description"));
        c.setPriority(rs.getString("priority"));
        c.setStatus(rs.getString("status"));
        int assigned = rs.getInt("assigned_to");
        if (!rs.wasNull()) c.setAssignedTo(assigned);
        c.setAssignedToName(rs.getString("assigned_name"));
        c.setSubmittedAt(rs.getTimestamp("submitted_at"));
        c.setUpdatedAt(rs.getTimestamp("updated_at"));
        c.setResolvedAt(rs.getTimestamp("resolved_at"));
        return c;
    }
}
