package emanuelepiemonte.Progetto_settimanale5__backend.controllers;

import emanuelepiemonte.Progetto_settimanale5__backend.entities.Dipendente;
import emanuelepiemonte.Progetto_settimanale5__backend.exceptions.ValidationException;
import emanuelepiemonte.Progetto_settimanale5__backend.payloads.DipendenteDTO;
import emanuelepiemonte.Progetto_settimanale5__backend.payloads.LoginDTO;
import emanuelepiemonte.Progetto_settimanale5__backend.payloads.LoginRespDTO;
import emanuelepiemonte.Progetto_settimanale5__backend.payloads.NewDipendenteResp;
import emanuelepiemonte.Progetto_settimanale5__backend.services.AuthService;
import emanuelepiemonte.Progetto_settimanale5__backend.services.DipendenteService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;
    private final DipendenteService dipendenteService;

    public AuthController(AuthService authService, DipendenteService dipendenteService) {
        this.authService = authService;
        this.dipendenteService = dipendenteService;
    }

    @PostMapping("/login")
    public LoginRespDTO login(@RequestBody LoginDTO body) {
        return new LoginRespDTO(this.authService.checkCredentialsAndGenerateToker(body));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public NewDipendenteResp createDipendente(@RequestBody @Validated DipendenteDTO body, BindingResult validationResult) {

        if (validationResult.hasErrors()) {
            validationResult.getFieldErrors().forEach(fieldError -> System.out.println(fieldError.getDefaultMessage()));

            List<String> errors = validationResult.getFieldErrors().stream().map(error -> error.getDefaultMessage()).toList();

            throw new ValidationException(errors);
        }
        Dipendente newDipendente = this.dipendenteService.saveDipendente(body);
        return new NewDipendenteResp(newDipendente.getDipendenteId());
    }
}
