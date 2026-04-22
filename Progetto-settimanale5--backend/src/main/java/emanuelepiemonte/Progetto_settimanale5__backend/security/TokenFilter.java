package emanuelepiemonte.Progetto_settimanale5__backend.security;

import emanuelepiemonte.Progetto_settimanale5__backend.entities.Dipendente;
import emanuelepiemonte.Progetto_settimanale5__backend.exceptions.UnauthorizedException;
import emanuelepiemonte.Progetto_settimanale5__backend.services.DipendenteService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class TokenFilter extends OncePerRequestFilter {

    private final TokenTools tokenTools;
    private final DipendenteService dipendenteService;

    public TokenFilter(TokenTools tokenTools, DipendenteService dipendenteService) {
        this.tokenTools = tokenTools;
        this.dipendenteService = dipendenteService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // 1. Verifichiamo se la richiesta contiene l'header Authorization e questo deve contenere il token nel formato "Bearer eyJhbteirtkblablabla
        // Se Auth header non c'è oppure se il suo valore non è nel formato giusto -> Errore
        String authHeder = request.getHeader("Authorization");
        if (authHeder == null || !authHeder.startsWith("Bearer "))
            throw new UnauthorizedException("Inserire il token nell'authorization header nel formato corretto");

        // 2. Estraiamo il token dall'header
        // authHeader = "Bearer eyJhbGcblabla
//        String accessToken = authHeder.substring(7); --> ci sono modi diversi per rimuovere il Bearer dal token
        String accessToken = authHeder.replace("Bearer ", "");

        // 3. Verifichiamo che il token sia OK (verifichiamo la firma e che non sia scaduto), se c'è qualche problema -> Errore
        tokenTools.verifyToken(accessToken);


        // -----------> AUTORIZZAZIONE <-------
        // 1. Cerchiamo il dipendente nel db
        // 1.1 Estraiamo l'id dal token
        UUID dipendenteId = this.tokenTools.extractIdFromToken(accessToken);

        // 1.2 FindById
        Dipendente authenticatedDipendente = this.dipendenteService.findById(dipendenteId);

        // 2. Associamo il dipendente al Security Context
        Authentication authentication = new UsernamePasswordAuthenticationToken(authenticatedDipendente, null, authenticatedDipendente.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);


        // 3. Se tutto è OK -> Andiamo avanti con la catena (o un prossimo filtro o direttamente il controller)
        filterChain.doFilter(request, response);
    }

    @Override
    // Tramite l'Override del metodo shouldNotFilter vado a specificare in quali casi non debba venir chiamato il nostro filtro custom
    // Qua posso dirgli ad esempio di non filtrare richieste di login o di registrazione
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {

//        return request.getServletPath().equals("/auth/login") || request.getServletPath().equals("/auth/register");
        // versione più potente e professionale -->
        return new AntPathMatcher().match("/auth/**", request.getServletPath());
    }
}
