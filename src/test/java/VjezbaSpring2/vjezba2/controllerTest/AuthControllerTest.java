package VjezbaSpring2.vjezba2.controllerTest;

import VjezbaSpring2.vjezba2.controller.AuthController;
import VjezbaSpring2.vjezba2.domain.RefreshToken;
import VjezbaSpring2.vjezba2.domain.UserInfo;
import VjezbaSpring2.vjezba2.dto.AuthRequestDTO;
import VjezbaSpring2.vjezba2.dto.JwtResponseDTO;
import VjezbaSpring2.vjezba2.dto.RefreshTokenRequestDTO;
import VjezbaSpring2.vjezba2.service.JwtService;
import VjezbaSpring2.vjezba2.service.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AuthController authController;

    private AuthRequestDTO authRequest;

    @BeforeEach
    void setUp() {
        authRequest = new AuthRequestDTO();
        authRequest.setUsername("user");
        authRequest.setPassword("password");
    }

    @Test
    void testAuthenticateAndGetToken_Success() {

        when(jwtService.generateToken("user")).thenReturn("accessToken");

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("refreshToken");

        when(refreshTokenService.createRefreshToken("user"))
                .thenReturn(refreshToken);

        JwtResponseDTO response =
                authController.authenticateAndGetToken(authRequest);

        assertNotNull(response);
        assertEquals("accessToken", response.getAccessToken());
        assertEquals("refreshToken", response.getToken());

        verify(authenticationManager, times(1))
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        verify(jwtService, times(1))
                .generateToken("user");

        verify(refreshTokenService, times(1))
                .createRefreshToken("user");
    }

    @Test
    void testAuthenticateAndGetToken() {

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(
                BadCredentialsException.class,
                () -> authController.authenticateAndGetToken(authRequest)
        );

        verify(authenticationManager, times(1))
                .authenticate(any());

        verify(jwtService, never()).generateToken(any());

        verify(refreshTokenService, never())
                .createRefreshToken(any());
    }

    @Test
    void testRefreshToken_Success() {

        RefreshToken token = new RefreshToken();
        token.setToken("refreshToken");

        UserInfo user = new UserInfo();
        user.setUsername("user");

        token.setUserInfo(user);

        RefreshTokenRequestDTO request = new RefreshTokenRequestDTO();
        request.setToken("refreshToken");

        when(refreshTokenService.findByToken("refreshToken"))
                .thenReturn(Optional.of(token));

        when(refreshTokenService.verifyExpiration(any(RefreshToken.class)))
                .thenReturn(token);

        when(jwtService.generateToken("user"))
                .thenReturn("newAccessToken");

        JwtResponseDTO response = authController.refreshToken(request);

        assertNotNull(response);
        assertEquals("newAccessToken", response.getAccessToken());

        verify(refreshTokenService).findByToken("refreshToken");
        verify(refreshTokenService).verifyExpiration(any(RefreshToken.class));
        verify(jwtService).generateToken("user");
    }

    @Test
    void testRefreshToken_Failure() {

        RefreshTokenRequestDTO request = new RefreshTokenRequestDTO();
        request.setToken("wrongToken");

        when(refreshTokenService.findByToken("wrongToken"))
                .thenReturn(Optional.empty());

        try {
            authController.refreshToken(request);
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }

        verify(refreshTokenService, times(1))
                .findByToken("wrongToken");

        verify(jwtService, never())
                .generateToken(anyString());
    }
}