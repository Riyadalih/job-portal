package portal;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.security.*;
import java.sql.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

@WebServlet(urlPatterns = {"/home", "/register", "/login", "/logout", "/post-job", "/apply", "/schedule"})
public class PortalServlet extends HttpServlet {
    @Override
    public void init() throws ServletException {
        try { Db.createTables(); } catch (SQLException e) { throw new ServletException("Check DB_URL, DB_USER, DB_PASSWORD", e); }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession s = req.getSession();
        if (s.getAttribute("csrf") == null) s.setAttribute("csrf", UUID.randomUUID().toString());
        String user = (String) s.getAttribute("user");
        String view = "login";
        try {
            if (user != null && "company".equals(s.getAttribute("role"))) {
                req.setAttribute("apps", Db.query("SELECT a.*, j.title, u.name, u.email FROM applications a"
                    + " JOIN jobs j ON j.id=a.job_id JOIN users u ON u.username=a.applicant WHERE j.employer=?", user));
                view = "company";
            } else if (user != null) {
                String q = "%" + Objects.toString(req.getParameter("q"), "") + "%";
                req.setAttribute("jobs", Db.query("SELECT j.*, u.name AS company FROM jobs j JOIN users u ON u.username=j.employer"
                    + " WHERE j.title LIKE ? OR j.location LIKE ? ORDER BY j.id DESC", q, q));
                req.setAttribute("apps", Db.query("SELECT a.*, j.title FROM applications a JOIN jobs j ON j.id=a.job_id WHERE a.applicant=?", user));
                view = "applicant";
            }
        } catch (SQLException e) { throw new ServletException(e); }
        req.getRequestDispatcher("/WEB-INF/" + view + ".jsp").forward(req, res);
        s.removeAttribute("msg");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession s = req.getSession();
        if (!Objects.equals(s.getAttribute("csrf"), req.getParameter("csrf"))) { res.sendError(403); return; }
        String path = req.getServletPath();
        String user = (String) s.getAttribute("user");
        Object role = s.getAttribute("role");
        try {
            switch (path) {
                case "/register" -> {
                    String type = "company".equals(req.getParameter("role")) ? "company" : "applicant";
                    Db.update("INSERT INTO users VALUES(?,?,?,?,?)", p(req, "username"), hash(p(req, "password"), null),
                        type, p(req, "name"), p(req, "email"));
                    s.setAttribute("msg", "Registered. You can now log in.");
                }
                case "/login" -> {
                    var rows = Db.query("SELECT * FROM users WHERE username=?", p(req, "username"));
                    String stored = rows.isEmpty() ? null : (String) rows.get(0).get("password");
                    if (stored != null && MessageDigest.isEqual(stored.getBytes(), hash(p(req, "password"), stored.split(":")[0]).getBytes())) {
                        req.changeSessionId();
                        s.setAttribute("user", rows.get(0).get("username"));
                        s.setAttribute("role", rows.get(0).get("role"));
                    } else s.setAttribute("msg", "Wrong username or password.");
                }
                case "/logout" -> s.invalidate();
                case "/post-job" -> {
                    if ("company".equals(role)) {
                        Db.update("INSERT INTO jobs(employer,title,description,location,salary,vacancies) VALUES(?,?,?,?,?,?)",
                            user, p(req, "title"), p(req, "description"), p(req, "location"),
                            Integer.parseInt(p(req, "salary")), Integer.parseInt(p(req, "vacancies")));
                        s.setAttribute("msg", "Vacancy posted.");
                    }
                }
                case "/apply" -> {
                    if ("applicant".equals(role)) {
                        Db.update("INSERT INTO applications(job_id,applicant) VALUES(?,?)", Integer.parseInt(p(req, "job")), user);
                        s.setAttribute("msg", "Application sent.");
                    }
                }
                case "/schedule" -> {
                    if ("company".equals(role)) {
                        Db.update("UPDATE applications SET iv_date=?, iv_time=?, iv_place=? WHERE id=? AND job_id IN (SELECT id FROM jobs WHERE employer=?)",
                            java.sql.Date.valueOf(p(req, "date")), p(req, "time"), p(req, "place"), Integer.parseInt(p(req, "id")), user);
                        s.setAttribute("msg", "Interview details sent.");
                    }
                }
                default -> { }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            s.setAttribute("msg", "That username or application already exists.");
        } catch (SQLException e) {
            throw new ServletException(e);
        } catch (IllegalArgumentException e) {
            s.setAttribute("msg", "Please check the values you entered.");
        }
        res.sendRedirect(req.getContextPath() + "/home");
    }

    private static String p(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        if (v == null || v.isBlank()) throw new IllegalArgumentException(name);
        return v.trim();
    }

    private static String hash(String password, String salt) throws ServletException {
        try {
            byte[] bytes = new byte[16];
            if (salt == null) new SecureRandom().nextBytes(bytes);
            else bytes = Base64.getDecoder().decode(salt);
            var spec = new PBEKeySpec(password.toCharArray(), bytes, 210_000, 256);
            byte[] key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(bytes) + ":" + Base64.getEncoder().encodeToString(key);
        } catch (GeneralSecurityException e) { throw new ServletException(e); }
    }
}
