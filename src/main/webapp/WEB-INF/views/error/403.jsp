<%-- #4 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>접근 거부</title>
</head>
<body>
<h1>403 - 접근이 거부되었습니다</h1>

<p>이 페이지에 접근할 권한이 없습니다.</p>

<p>
    <a href="<c:url value="/" />">홈으로 돌아가기</a> |
    <a href="javascript:history.back();">이전 페이지로</a>
</p>
</body>
</html>
