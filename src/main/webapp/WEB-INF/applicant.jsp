<%@ page contentType="text/html;charset=UTF-8" %><%@ include file="top.jspf" %>
<section><h2>My applications</h2><c:forEach items="${apps}" var="a"><p><b><c:out value="${a.title}"/></b>:
<c:choose><c:when test="${empty a.iv_date}">waiting</c:when><c:otherwise>interview on ${a.iv_date}, <c:out value="${a.iv_time}"/> at <c:out value="${a.iv_place}"/></c:otherwise></c:choose></p></c:forEach></section>
<form action="home"><input name="q" placeholder="Title or location"><button>Search</button></form>
<c:forEach items="${jobs}" var="j"><section><h3><c:out value="${j.title}"/> at <c:out value="${j.company}"/></h3>
<p><c:out value="${j.description}"/></p><p><c:out value="${j.location}"/> | Salary: ${j.salary} | Vacancies: ${j.vacancies}</p>
<form method="post" action="apply"><input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="job" value="${j.id}"><button>Apply</button></form></section></c:forEach>
