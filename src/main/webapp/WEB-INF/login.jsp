<%@ page contentType="text/html;charset=UTF-8" %><%@ include file="top.jspf" %>
<section><h2>Log in</h2><form method="post" action="login"><input type="hidden" name="csrf" value="${csrf}">
<input name="username" placeholder="Username" required><input name="password" type="password" placeholder="Password" required><button>Log in</button></form></section>
<section><h2>Register</h2><form method="post" action="register"><input type="hidden" name="csrf" value="${csrf}">
<select name="role"><option value="applicant">Applicant</option><option value="company">Company</option></select>
<input name="name" placeholder="Full or company name" required><input name="email" type="email" placeholder="Email" required>
<input name="username" placeholder="Username" required><input name="password" type="password" placeholder="Password" minlength="8" required><button>Register</button></form></section>
