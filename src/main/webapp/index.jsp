<%-- Entry point of StudentHub. It sends the visitor to the HomeServlet controller (MVC):
     guests go to the login page, signed-in users go to the home page of their role. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:redirect url="/"/>
