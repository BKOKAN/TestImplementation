package VjezbaSpring2.vjezba2.controller;

import VjezbaSpring2.vjezba2.domain.RefreshToken;
import VjezbaSpring2.vjezba2.dto.AuthRequestDTO;
import VjezbaSpring2.vjezba2.dto.JwtResponseDTO;
import VjezbaSpring2.vjezba2.dto.RefreshTokenRequestDTO;
import VjezbaSpring2.vjezba2.service.JwtService;
import VjezbaSpring2.vjezba2.service.RefreshTokenService;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("auth")
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:8082")
public class AuthController {

    private AuthenticationManager authenticationManager;
    private JwtService jwtService;
    private RefreshTokenService refreshTokenService;

    @PostMapping("/api/user/login")
    public JwtResponseDTO authenticateAndGetToken(@RequestBody AuthRequestDTO authRequestDTO) {
        System.out.println("LOGIN HIT");
        System.out.println(authRequestDTO.getUsername());
        System.out.println(authRequestDTO.getPassword());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        authRequestDTO.getUsername(),
                        authRequestDTO.getPassword()
                )
        );

        RefreshToken refreshToken =
                refreshTokenService.createRefreshToken(authRequestDTO.getUsername());

        return JwtResponseDTO.builder()
                .accessToken(jwtService.generateToken(authRequestDTO.getUsername()))
                .token(refreshToken.getToken())
                .build();
    }
    @PostMapping("/api/user/refreshToken")
    public JwtResponseDTO refreshToken(@RequestBody RefreshTokenRequestDTO refreshTokenRequestDTO){
        System.out.println("TOKEN = " + refreshTokenRequestDTO.getToken());
        return refreshTokenService.findByToken(refreshTokenRequestDTO.getToken())
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUserInfo)
                .map(userInfo -> {
                    String accessToken = jwtService.generateToken(userInfo.getUsername());
                    return JwtResponseDTO.builder()
                            .accessToken(accessToken)
                            .token(refreshTokenRequestDTO.getToken()).build();
                }).orElseThrow(() ->new RuntimeException("Refresh Token is not in DB..!!"));
    }
}
