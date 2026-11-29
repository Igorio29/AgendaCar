# AgendaCar Web

Aplicação web independente, em Java 17, JSP e Jakarta Servlet 6.0, inspirada nos layouts Android do AgendaCar. O WAR é compatível com Apache Tomcat 10.1.x.

## Compilar

```bash
cd web
mvn clean package
```

O artefato será criado em `target/agendacar-web.war`.

## Executar no Tomcat

1. Inicie o backend existente no contexto `agendacar-backend`.
2. Copie `target/agendacar-web.war` para `$CATALINA_BASE/webapps/`.
3. Inicie ou reinicie o Tomcat 10.1.
4. Acesse `http://localhost:8080/agendacar-web/`.

Por padrão, o proxy da camada web chama `http://localhost:8080/agendacar-backend`. Em outro ambiente, configure antes de iniciar o Tomcat:

```bash
export AGENDACAR_API_URL="https://api.exemplo.com/agendacar-backend"
```

## Integração e limitações da API

- Integrados: cadastro, login, listagem/cadastro/edição/exclusão de veículos e listagem/cadastro/edição/detalhe/cancelamento de agendamentos.
- O proxy web apenas encaminha HTTP para os endpoints existentes; não contém regra de negócio e não acessa MySQL.
- A API não fornece token, cookie de autenticação ou outro mecanismo de autenticação segura. A resposta do login fica em `sessionStorage` apenas para manter a navegação e **não deve ser interpretada como sessão segura**.
- Não existe endpoint para consultar ou atualizar perfil. A tela exibe somente nome e e-mail retornados pelo login e informa a limitação ao usuário.
- A API de agendamento retorna `veiculoId`, mas não agrega marca/modelo/placa; por isso o detalhe identifica o veículo pelo código.
- Os tipos de serviço e horários vêm do layout Android e são opções de interface, pois a API não fornece catálogo próprio.

## Estrutura

```text
web/
├── pom.xml
├── README.md
└── src/main/
    ├── java/br/com/agendacar/web/ApiProxyServlet.java
    └── webapp/
        ├── WEB-INF/jspf/        # fragmentos JSP reutilizáveis
        ├── WEB-INF/web.xml
        ├── assets/css/main.css
        ├── assets/js/app.js
        ├── assets/img/
        └── *.jsp               # nove telas da aplicação
```
