<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="pt-BR">
<head>
  <title>Entrar | AgendaCar</title>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body class="auth-page" data-page="login">
<main class="auth-shell">
  <section class="brand-panel" aria-label="AgendaCar">
    <img src="${pageContext.request.contextPath}/assets/img/logo-agendacar.svg" alt="Logo AgendaCar">
    <div class="brand-name">AGENDA<b>CAR</b></div>
    <p class="tagline">Seu carro, nossa prioridade.</p>
  </section>
  <section>
    <div class="auth-copy">
      <h1>Bem-vindo de volta!</h1>
      <p>Acesse sua conta para continuar.</p>
    </div>
    <form id="login-form" class="card auth-form">
      <div class="field">
        <label for="email">E-mail</label>
        <input class="input" id="email" name="email" type="email" placeholder="seu@email.com" autocomplete="email" required>
      </div>
      <div class="field">
        <label for="senha">Senha</label>
        <input class="input" id="senha" name="senha" type="password" placeholder="Digite sua senha" autocomplete="current-password" required>
      </div>
      <button class="button block" type="submit">Entrar na minha conta</button>
    </form>
    <a class="text-link" href="${pageContext.request.contextPath}/cadastro.jsp">Não tem uma conta? Criar conta</a>
    <div class="footer">AGENDA CAR&nbsp; • &nbsp;© 2026</div>
  </section>
</main>
<div class="toast" role="status" aria-live="polite"></div>
<script>window.AGENDACAR_CONTEXT='${pageContext.request.contextPath}';</script>
<script charset="UTF-8" src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
