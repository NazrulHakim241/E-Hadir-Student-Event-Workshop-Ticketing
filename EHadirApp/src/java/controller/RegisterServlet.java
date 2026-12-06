package controller;

import dao.UserDAO;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.User;

@WebServlet(name = "RegisterServlet", urlPatterns = {"/RegisterServlet"})
public class RegisterServlet extends HttpServlet {

    private String hashPassword(String rawPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] encoded = md.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(encoded.length * 2);
            for (byte b : encoded) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 tidak tersedia", ex);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String fullName = request.getParameter("fullName");
        String studentId = request.getParameter("studentId");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        // Simpan semula nilai input supaya pengguna tidak perlu taip semula jika ada ralat
        request.setAttribute("fullName", fullName);
        request.setAttribute("studentId", studentId);
        request.setAttribute("email", email);

        // 1. Semak ruangan wajib tidak kosong
        if (fullName == null || fullName.trim().isEmpty()
                || studentId == null || studentId.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.isEmpty()
                || confirmPassword == null || confirmPassword.isEmpty()) {

            request.setAttribute("errorMessage", "Sila lengkapkan semua maklumat pendaftaran.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        // 2. Semak format e-mel asas
        String cleanEmail = email.trim();
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            request.setAttribute("errorMessage", "Sila masukkan alamat e-mel yang sah.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        // 3. Semak panjang kata laluan sekurang-kurangnya 8 aksara
        if (password.length() < 8) {
            request.setAttribute("errorMessage", "Kata laluan mestilah sekurang-kurangnya 8 aksara.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        // 4. Semak kata laluan dan pengesahan kata laluan sepadan
        if (!password.equals(confirmPassword)) {
            request.setAttribute("errorMessage", "Kata laluan dan pengesahan kata laluan tidak sepadan.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        try {
            UserDAO userDAO = new UserDAO();

            // 5. Semak sama ada e-mel sudah berdaftar
            if (userDAO.isEmailExists(cleanEmail)) {
                request.setAttribute("errorMessage", "Alamat e-mel ini sudah didaftarkan. Sila log masuk.");
                request.getRequestDispatcher("register.jsp").forward(request, response);
                return;
            }

            // 6. Cipta objek User dan simpan ke pangkalan data
            User newUser = new User();
            newUser.setFullName(fullName.trim());
            newUser.setStudentId(studentId.trim());
            newUser.setEmail(cleanEmail);
            newUser.setPasswordHash(hashPassword(password));
            newUser.setRole("STUDENT");

            boolean created = userDAO.registerUser(newUser);
            if (created) {
                request.setAttribute("successMessage", "Pendaftaran berjaya! Sila log masuk menggunakan e-mel dan kata laluan anda.");
                request.getRequestDispatcher("index.jsp").forward(request, response);
            } else {
                request.setAttribute("errorMessage", "Pendaftaran gagal. Sila cuba lagi.");
                request.getRequestDispatcher("register.jsp").forward(request, response);
            }

        } catch (SQLException ex) {
            throw new ServletException("Ralat pangkalan data semasa pendaftaran pengguna.", ex);
        }
    }
}