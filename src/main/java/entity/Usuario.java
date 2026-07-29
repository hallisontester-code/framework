package entity;

import java.util.Map;

public class Usuario
{

    private String perfil;
    private String login;
    private String password;
    private Map<String,String> dados;

    public String getPerfil() {
        return perfil;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public Map<String, String> getDados() {
        return dados;
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "perfil='" + perfil + '\'' +
                ", login='" + login + '\'' +
                ", password='" + password + '\'' +
                ", dados=" + dados +
                '}';
    }
}
