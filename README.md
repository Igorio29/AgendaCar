# AgendaCar — Backend

Este guia mostra como preparar e executar o backend do AgendaCar do zero. O backend é uma API Java baseada em Jakarta Servlet, empacotada como um arquivo WAR e executada no Apache Tomcat. Os dados são armazenados no MySQL.

## Tecnologias

- Java 17
- Maven 3.9 ou superior
- Apache Tomcat 11
- MySQL 8
- Jakarta Servlet 6.1

> O projeto não possui servidor embutido. Por isso, depois de gerar o WAR com o Maven, é necessário implantá-lo no Tomcat.

## 1. Pré-requisitos

Instale:

1. [JDK 17](https://adoptium.net/temurin/releases/?version=17)
2. [Apache Maven](https://maven.apache.org/download.cgi)
3. [MySQL Community Server](https://dev.mysql.com/downloads/mysql/)
4. [Apache Tomcat 11](https://tomcat.apache.org/download-11.cgi)

Confirme as instalações no terminal:

```bash
java -version
mvn -version
mysql --version
```

O comando `java -version` deve indicar a versão 17 ou uma versão posterior compatível.

## 2. Obter o projeto

Clone o repositório e entre na pasta do backend:

```bash
git clone <URL_DO_REPOSITORIO>
cd AgendaCar/agendacar-backend
```

Se você já possui o projeto, basta abrir um terminal na pasta `agendacar-backend`.

## 3. Criar o banco de dados

Abra o MySQL pelo terminal, MySQL Workbench ou outra ferramenta de sua preferência. No terminal:

```bash
mysql -u root -p
```

Execute o SQL abaixo:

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

## 4. Configurar a conexão com o MySQL

Na pasta `agendacar-backend/src/main/resources`, crie um arquivo chamado `local.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/agendacar?useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true
db.username=root
db.password=SUA_SENHA_DO_MYSQL
```

Substitua o usuário e a senha pelos dados da sua instalação do MySQL.

O nome precisa ser exatamente `local.properties`, pois é esse arquivo que a classe `Conexao` carrega. Ele já é ignorado pelo Git, evitando que a senha local seja enviada ao repositório. O arquivo `database.properties` existente não é lido pela implementação atual.

## 5. Gerar o backend

Ainda na pasta `agendacar-backend`, execute:

```bash
mvn clean package
```

Se a compilação terminar com `BUILD SUCCESS`, o arquivo abaixo terá sido criado:

```text
target/agendacar-backend.war
```

## 6. Implantar no Tomcat

Pare o Tomcat caso ele já esteja em execução. Copie `target/agendacar-backend.war` para a pasta `webapps` da sua instalação do Tomcat.

No Windows (PowerShell):

```powershell
Copy-Item .\target\agendacar-backend.war "C:\caminho\do\apache-tomcat-11\webapps\"
```

No Linux ou macOS:

```bash
cp target/agendacar-backend.war /caminho/do/apache-tomcat-11/webapps/
```

Inicie o Tomcat.

No Windows:

```powershell
C:\caminho\do\apache-tomcat-11\bin\startup.bat
```

No Linux ou macOS:

```bash
/caminho/do/apache-tomcat-11/bin/startup.sh
```

O Tomcat normalmente usa a porta `8080`. Como o WAR se chama `agendacar-backend.war`, a URL-base da aplicação será:

```text
http://localhost:8080/agendacar-backend
```

## 7. Verificar se está funcionando

Teste primeiro a saúde da aplicação:

```bash
curl http://localhost:8080/agendacar-backend/api/health
```

Depois, teste a conexão com o banco:

```bash
curl http://localhost:8080/agendacar-backend/api/db-test
```

Também é possível abrir essas URLs diretamente no navegador.

## Endpoints principais

| Recurso | Endpoint |
| --- | --- |
| Saúde da API | `/api/health` |
| Teste do banco | `/api/db-test` |
| Cadastro de usuário | `/api/usuarios/cadastrar` |
| Login | `/api/usuarios/login` |
| Veículos | `/api/veiculos/*` |
| Agendamentos | `/api/agendamentos` |

Use sempre o prefixo completo `http://localhost:8080/agendacar-backend` antes do endpoint.

## Alterações no código

Depois de alterar o backend, gere e implante novamente o WAR:

```bash
mvn clean package
```

Pare o Tomcat, substitua o WAR em `webapps` e inicie o servidor outra vez. Caso o Tomcat mantenha uma versão antiga, remova apenas a pasta expandida `webapps/agendacar-backend` antes de reiniciá-lo.

## Problemas comuns

### `Arquivo local.properties não encontrado`

Confirme que o arquivo está em `agendacar-backend/src/main/resources/local.properties` e execute novamente `mvn clean package`.

### `Access denied for user`

Confira `db.username` e `db.password` no `local.properties` e verifique se o usuário possui acesso ao banco `agendacar`.

### `Communications link failure`

Verifique se o MySQL está em execução, se utiliza a porta `3306` e se a URL configurada está correta.

### Erro 404

Confirme que o WAR está dentro de `webapps`, que o Tomcat iniciou sem erros e que a URL inclui `/agendacar-backend`.

### Erro de versão do Servlet

Use o Tomcat 11. O projeto depende de Jakarta Servlet 6.1 e não é compatível com versões antigas do Tomcat que utilizam o namespace `javax.servlet`.
