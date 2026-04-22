package emanuelepiemonte.Progetto_settimanale5__backend.services;

import emanuelepiemonte.Progetto_settimanale5__backend.entities.Dipendente;
import emanuelepiemonte.Progetto_settimanale5__backend.exceptions.NotFoundException;
import emanuelepiemonte.Progetto_settimanale5__backend.exceptions.UnauthorizedException;
import emanuelepiemonte.Progetto_settimanale5__backend.payloads.LoginDTO;
import emanuelepiemonte.Progetto_settimanale5__backend.security.TokenTools;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    public final DipendenteService dipendenteService;
    private final TokenTools tokenTools;
    private final PasswordEncoder bcrypt;

    public AuthService(DipendenteService dipendenteService, TokenTools tokenTools, PasswordEncoder bcrypt) {
        this.dipendenteService = dipendenteService;
        this.tokenTools = tokenTools;
        this.bcrypt = bcrypt;
    }

    public String checkCredentialsAndGenerateToker(LoginDTO body) {
        // 1. Controllo credenziali
        // 1.1 Controllo se esiste un dipendente con quell'eamil
        try {
            Dipendente found = this.dipendenteService.findByEmail(body.email());
            if (this.bcrypt.matches(body.password(), found.getPassword())) {
                // 2. Se credenziali OK -> Generiamo Token e lo ritorniamo
                return this.tokenTools.generateToken(found);
            } else { // 3. ALtrimenti -> Error
                throw new UnauthorizedException("Credenziali errate");
            }

        } catch (NotFoundException ex) {
            throw new UnauthorizedException("Credenziali errate");
        }

    }
}
