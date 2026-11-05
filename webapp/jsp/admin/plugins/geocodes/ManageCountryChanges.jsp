<jsp:useBean id="managegeocodesCountryChanges" scope="session" class="fr.paris.lutece.plugins.geocodes.web.CountryChangesJspBean" />
<% String strContent = managegeocodesCountryChanges.processController ( request , response ); %>

<%@ page errorPage="../../ErrorPage.jsp" %>
<jsp:include page="../../AdminHeader.jsp" />

<%= strContent %>

<%@ include file="../../AdminFooter.jsp" %>
