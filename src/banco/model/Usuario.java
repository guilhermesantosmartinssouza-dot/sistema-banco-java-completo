package banco.model;

public class Usuario {
    public static final String PERFIL_ADMIN = "ADMIN";
    public static final String PERFIL_OPERADOR = "OPERADOR";

    private int id;
    private String login;
    private String senhaHash;
    private String nome;
    private String perfil;

    public Usuario() {
    }

    public Usuario(int id, String login, String senhaHash, String nome, String perfil) {
        this.id = id;
        this.login = login;
        this.senhaHash = senhaHash;
        this.nome = nome;
        this.perfil = perfil;
    }

    public Usuario(String login, String senhaHash, String nome, String perfil) {
        this(0, login, senhaHash, nome, perfil);
    }

    public boolean isAdmin() {
        return PERFIL_ADMIN.equalsIgnoreCase(perfil);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getPerfil() {
        return perfil;
    }

    public void setPerfil(String perfil) {
        this.perfil = perfil;
    }
}
