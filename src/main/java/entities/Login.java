package entities;

import org.mindrot.jbcrypt.BCrypt;

public class Login {
    private String username;
    private String passwordHash; // on stocke le hash, pas le mot de passe en clair

    public Login(String username, String password) {
        this.username = username;
        this.passwordHash = hashPassword(password);
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    // Hachage du mot de passe
    private String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    // Vérifier le mot de passe
    public boolean checkPassword(String password) {
        return BCrypt.checkpw(password, this.passwordHash);
    }
}
