<%@ page contentType="text/html;charset=UTF-8" %><%@ include file="top.jspf" %>
<section><h2>Post a vacancy</h2><form method="post" action="post-job"><input type="hidden" name="csrf" value="${csrf}">
<input name="title" placeholder="Post" required><input name="description" placeholder="Eligibility and description" required>
<input name="location" placeholder="Location" required><input name="salary" type="number" min="0" placeholder="Salary" required>
<input name="vacancies" type="number" min="1" placeholder="Vacancies" required><button>Post</button></form></section>
<h2>Applicants</h2><c:forEach items="${apps}" var="a"><section><p><c:out value="${a.name}"/> (<c:out value="${a.email}"/>) for <b><c:out value="${a.title}"/></b></p>
<form method="post" action="schedule"><input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="id" value="${a.id}">
<input name="date" type="date" value="${a.iv_date}" required><input name="time" type="time" required><input name="place" placeholder="Venue" required><button>Send interview</button></form></section></c:forEach>
