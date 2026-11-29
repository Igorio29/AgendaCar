<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html><html lang="pt-BR"><head><title>Criar conta | AgendaCar</title><%@ include file="/WEB-INF/jspf/head.jspf" %></head>
<body class="auth-page" data-page="cadastro"><main class="auth-shell">
  <section class="brand-panel"><img src="${pageContext.request.contextPath}/assets/img/logo-agendacar.svg" alt="Logo AgendaCar"><div class="brand-name">AGENDA<b>CAR</b></div><p class="eyebrow" style="color:var(--primary)">Crie sua conta</p></section>
  <section><div class="auth-copy"><h1>Seja bem-vindo!</h1><p>Preencha seus dados para começar.</p></div><form id="cadastro-form" class="card auth-form form-grid">
    <div class="field full"><label for="nome">Nome completo</label><input class="input" id="nome" name="nome" placeholder="Seu nome completo" autocomplete="name" required></div>
    <div class="field"><label for="email">E-mail</label><input class="input" id="email" name="email" type="email" placeholder="seu@email.com" autocomplete="email" required></div>
    <div class="field"><label for="telefone">Telefone</label><input class="input" id="telefone" name="telefone" type="tel" placeholder="(00) 00000-0000" autocomplete="tel"></div>
    <div class="field"><label for="senha">Senha</label><input class="input" id="senha" name="senha" type="password" placeholder="Crie uma senha" minlength="6" required></div>
    <div class="field"><label for="confirmarSenha">Confirmar senha</label><input class="input" id="confirmarSenha" name="confirmarSenha" type="password" placeholder="Digite a senha novamente" minlength="6" required></div>
    <button class="button block full" type="submit">Criar minha conta</button></form><a class="text-link" href="${pageContext.request.contextPath}/index.jsp">Já tem uma conta? Fazer login</a>
  </section></main><div class="toast" role="status" aria-live="polite"></div><script>window.AGENDACAR_CONTEXT='${pageContext.request.contextPath}';</script><script charset="UTF-8" src="${pageContext.request.contextPath}/assets/js/app.js"></script></body></html>
