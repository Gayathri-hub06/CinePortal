<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Movies – CinePortal</title>
  <link href="css/style.css" rel="stylesheet"/>
</head>
<body>

<%-- Include shared navigation bar --%>
<jsp:include page="/WEB-INF/views/navbar.jsp"/>

<div class="page-hero">
  <h1>Movie Catalogue</h1>
  <p>Browse all available movies</p>
</div>

<div class="container py-5">

  <%-- Display error/success messages from Servlet --%>
  <c:if test="${not empty error}">
    <div class="alert alert-danger">${error}</div>
  </c:if>

  <%-- Genre Filter Form --%>
  <form method="GET" action="movies" class="mb-4">
    <select name="genre" class="form-select" onchange="this.form.submit()">
      <option value="">All Genres</option>
      <option value="Action"  <c:if test="${selectedGenre == 'Action'}">selected</c:if>>Action</option>
      <option value="Drama"   <c:if test="${selectedGenre == 'Drama'}">selected</c:if>>Drama</option>
      <option value="Comedy"  <c:if test="${selectedGenre == 'Comedy'}">selected</c:if>>Comedy</option>
      <option value="Thriller"<c:if test="${selectedGenre == 'Thriller'}">selected</c:if>>Thriller</option>
    </select>
  </form>

  <%-- Movie Cards Grid — Dynamically rendered from List<Movie> --%>
  <div class="row g-4">
    <c:choose>
      <c:when test="${not empty movies}">
        <c:forEach var="movie" items="${movies}">
          <div class="col-6 col-md-4 col-lg-3">
            <div class="movie-card">
              <img src="${movie.posterUrl}" alt="${movie.title}" class="movie-poster"/>
              <div class="movie-card-body">
                <h5><c:out value="${movie.title}"/></h5>
                <p>${movie.genre} &middot; ${movie.language}</p>
                <div class="star-rating">&#9733; ${movie.rating}</div>
                <a href="movies?id=${movie.movieId}" class="btn-view">View Details</a>
              </div>
            </div>
          </div>
        </c:forEach>
      </c:when>
      <c:otherwise>
        <p class="text-muted text-center">No movies found.</p>
      </c:otherwise>
    </c:choose>
  </div>
</div>

<%-- Include shared footer --%>
<jsp:include page="/WEB-INF/views/footer.jsp"/>

</body>
</html>
