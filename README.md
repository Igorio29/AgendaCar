# AgendaCar

O AgendaCar é composto por três aplicações que compartilham a mesma API e o mesmo banco de dados:

| Projeto | Pasta | Tecnologia | Endereço local |
| --- | --- | --- | --- |
| API | `agendacar-backend` | Java 17, Jakarta Servlet e MySQL | `http://localhost:8080/agendacar-backend` |
| Frontend web | `web` | JSP, JavaScript e CSS | `http://localhost:8080/agendacar-web` |
| Aplicativo | `android` | Android nativo | Emulador do Android Studio |

## Pré-requisitos

Instale antes de começar:

- JDK 17 ou mais recente;
- Maven 3.9 ou mais recente;
- Apache Tomcat 11;
- MySQL 8;
- Android Studio com Android SDK e um emulador configurado.

Confira Java, Maven e MySQL:

```powershell
java -version
mvn -version
mysql --version
```

## 1. Clonar o projeto

```powershell
git clone https://github.com/Igorio29/AgendaCar.git
cd AgendaCar
```

## 2. Preparar o MySQL

Entre no MySQL:

```powershell
mysql -u root -p
```

Crie o banco e as tabelas:

```sql
CREATE DATABASE agendacar
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE agendacar;

CREATE TABLE usuarios (
    id INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(180) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    telefone VARCHAR(30),
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuarios_email (email)
);

CREATE TABLE veiculos (
    id INT NOT NULL AUTO_INCREMENT,
    usuario_id INT NOT NULL,
    marca VARCHAR(80) NOT NULL,
    modelo VARCHAR(100) NOT NULL,
    ano INT NOT NULL,
    placa VARCHAR(10) NOT NULL,
    cor VARCHAR(50),
    PRIMARY KEY (id),
    UNIQUE KEY uk_veiculos_placa (placa),
    CONSTRAINT fk_veiculos_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON DELETE CASCADE
);

CREATE TABLE agendamentos (
    id INT NOT NULL AUTO_INCREMENT,
    usuario_id INT NOT NULL,
    veiculo_id INT NOT NULL,
    data_hora DATETIME NOT NULL,
    servico VARCHAR(150) NOT NULL,
    observacoes TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'Agendado',
    PRIMARY KEY (id),
    CONSTRAINT fk_agendamentos_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_agendamentos_veiculo
        FOREIGN KEY (veiculo_id) REFERENCES veiculos (id)
        ON DELETE CASCADE
);
```

## 3. Configurar o backend

Crie o arquivo `agendacar-backend/src/main/resources/local.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/agendacar?useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true
db.username=root
db.password=SUA_SENHA_DO_MYSQL
```

Troque usuário e senha pelos dados da sua instalação. Esse arquivo é local e não deve ser enviado ao Git.

## 4. Compilar API e frontend web

Na raiz do repositório, execute:

```powershell
cd agendacar-backend
mvn clean package
cd ..\web
mvn clean package
cd ..
```

Os seguintes arquivos serão gerados:

```text
agendacar-backend/target/agendacar-backend.war
web/target/agendacar-web.war
```

## 5. Publicar no Tomcat

Defina o caminho do seu Tomcat e copie os dois arquivos WAR. Exemplo no Windows:

```powershell
$Tomcat = "C:\apache-tomcat-11.0.26"

Copy-Item .\agendacar-backend\target\agendacar-backend.war "$Tomcat\webapps\" -Force
Copy-Item .\web\target\agendacar-web.war "$Tomcat\webapps\" -Force

& "$Tomcat\bin\startup.bat"
```

No Linux ou macOS:

```bash
export TOMCAT_HOME=/caminho/do/apache-tomcat-11
cp agendacar-backend/target/agendacar-backend.war "$TOMCAT_HOME/webapps/"
cp web/target/agendacar-web.war "$TOMCAT_HOME/webapps/"
"$TOMCAT_HOME/bin/startup.sh"
```

Após iniciar o Tomcat, abra:

- API: `http://localhost:8080/agendacar-backend/`
- Teste da API: `http://localhost:8080/agendacar-backend/api/health`
- Teste do MySQL: `http://localhost:8080/agendacar-backend/api/db-test`
- Frontend JSP: `http://localhost:8080/agendacar-web/`

## 6. Rodar o aplicativo Android

1. Abra o Android Studio.
2. Selecione **Open** e abra somente a pasta `android`.
3. Aguarde o Gradle Sync terminar.
4. Abra o **Device Manager** e inicie um emulador.
5. Confirme que o Tomcat e a API continuam ativos.
6. Selecione o emulador e clique em **Run** ou pressione `Shift + F10`.

O build de debug configura automaticamente o redirecionamento:

```text
emulador:127.0.0.1:8080 -> computador:localhost:8080
```

Por isso, não é necessário executar `adb reverse` manualmente. O emulador precisa estar iniciado antes do build.

## Ordem rápida para iniciar tudo

Depois da configuração inicial, use esta ordem:

1. Inicie o MySQL.
2. Compile API e web com `mvn clean package` quando houver alterações.
3. Copie os dois arquivos WAR para `webapps`.
4. Inicie ou reinicie o Tomcat.
5. Abra `http://localhost:8080/agendacar-web/` para usar o frontend web.
6. Inicie o emulador e clique em **Run** no Android Studio para usar o aplicativo.

## Endpoints principais

| Recurso | Método e endpoint |
| --- | --- |
| Saúde da API | `GET /api/health` |
| Teste do banco | `GET /api/db-test` |
| Cadastro | `POST /api/usuarios/cadastrar` |
| Login | `POST /api/usuarios/login` |
| Veículos | `/api/veiculos/*` |
| Agendamentos | `/api/agendamentos` |

Use o prefixo `http://localhost:8080/agendacar-backend` antes dos endpoints.

## Problemas comuns

### A API não conecta ao banco

- Confirme que o serviço MySQL está ativo.
- Confira usuário e senha em `local.properties`.
- Verifique se o banco `agendacar` existe na porta `3306`.

### O frontend retorna erro ao chamar a API

- Abra `/api/health` e `/api/db-test` no navegador.
- Confirme que os dois WARs foram publicados no mesmo Tomcat.
- Consulte os logs em `logs` dentro da instalação do Tomcat.

### O Android mostra erro de conexão

- Confirme que o emulador estava aberto antes de clicar em **Run**.
- Confirme que a API responde em `http://localhost:8080/agendacar-backend/api/health`.
- Faça uma execução completa com **Run**, em vez de usar apenas **Apply Changes**.

### O Tomcat mantém uma versão antiga

Pare o Tomcat, substitua o WAR e remova somente a pasta expandida correspondente dentro de `webapps`, como `agendacar-backend` ou `agendacar-web`. Depois inicie o Tomcat novamente.
