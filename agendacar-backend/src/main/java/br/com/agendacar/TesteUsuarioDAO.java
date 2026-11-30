
package br.com.agendacar;

import br.com.agendacar.dao.UsuarioDAO;
import br.com.agendacar.models.Usuario;

/** Pequeno programa manual para testar o UsuarioDAO fora do Tomcat. */
public class TesteUsuarioDAO {

    public static void main(String[] args) {

        Usuario usuario = new Usuario();

        usuario.setNome("Igor");
        usuario.setEmail("igor@teste.com");
        usuario.setSenha("123456");
        usuario.setTelefone("41999999999");

        UsuarioDAO dao = new UsuarioDAO();

        boolean resultado = dao.cadastrar(usuario);

        if (resultado) {
            System.out.println("Usuário cadastrado com sucesso!");
        } else {
            System.out.println("Erro ao cadastrar usuário.");
        }
    }
}
