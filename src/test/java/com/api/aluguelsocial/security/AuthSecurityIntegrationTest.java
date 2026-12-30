package com.api.aluguelsocial.security;

import com.api.aluguelsocial.models.entities.RefreshToken;
import com.api.aluguelsocial.models.entities.Usuario;
import com.api.aluguelsocial.models.enums.Role;
import com.api.aluguelsocial.repositories.RefreshTokenRepository;
import com.api.aluguelsocial.repositories.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private LoginRateLimiter loginRateLimiter;

    private Usuario admin;
    private Usuario visualizador;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
        usuarioRepository.deleteAll();
        loginRateLimiter.limpar();
        admin = criarUsuario("admin.teste", "SenhaAdmin123", Role.ADMIN);
        visualizador = criarUsuario("viewer.teste", "SenhaViewer123", Role.VISUALIZADOR);
    }

    private Usuario criarUsuario(String login, String senha, Role role) {
        Usuario usuario = new Usuario();
        usuario.setLogin(login);
        usuario.setSenhaHash(passwordEncoder.encode(senha));
        usuario.setRole(role);
        usuario.setAtivo(true);
        usuario.setCriadoEm(Instant.now());
        usuario.setAtualizadoEm(Instant.now());
        return usuarioRepository.save(usuario);
    }

    private MvcResult realizarLogin(String login, String senha) throws Exception {
        return mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"" + login + "\",\"senha\":\"" + senha + "\"}"))
                .andReturn();
    }

    private JsonNode loginOk(String login, String senha) throws Exception {
        MvcResult result = realizarLogin(login, senha);
        String corpo = result.getResponse().getContentAsString();
        assertEquals(200, result.getResponse().getStatus(), "Login deveria ter sucesso: " + corpo);
        return objectMapper.readTree(result.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8));
    }

    @Test
    void loginValidoRetornaAccessERefreshTokens() throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"admin.teste\",\"senha\":\"SenhaAdmin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andReturn();

        String body = result.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertFalse(body.contains("SenhaAdmin123"));
        assertFalse(body.contains("senhaHash"));
        assertTrue(result.getResponse().getHeader(HttpHeaders.CACHE_CONTROL).contains("no-store"));
    }

    @Test
    void loginInvalidoRetorna401GenericoSemEnumeracao() throws Exception {
        MvcResult senhaErrada = realizarLogin("admin.teste", "senha-errada");
        assertEquals(401, senhaErrada.getResponse().getStatus());
        JsonNode corpoSenhaErrada = objectMapper.readTree(senhaErrada.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8));
        assertEquals(401, corpoSenhaErrada.get("code").asInt());
        assertEquals("Credenciais inválidas.", corpoSenhaErrada.get("message").asString());

        MvcResult usuarioInexistente = realizarLogin("nao.existe", "senha-errada");
        assertEquals(401, usuarioInexistente.getResponse().getStatus());
        JsonNode corpoUsuarioInexistente = objectMapper.readTree(usuarioInexistente.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8));
        assertEquals("Credenciais inválidas.", corpoUsuarioInexistente.get("message").asString());

        visualizador.setAtivo(false);
        usuarioRepository.save(visualizador);
        MvcResult inativo = realizarLogin("viewer.teste", "SenhaViewer123");
        assertEquals(401, inativo.getResponse().getStatus());
        assertEquals("Credenciais inválidas.",
                objectMapper.readTree(inativo.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8)).get("message").asString());
    }

    @Test
    void jwtValidoPermiteAcesso() throws Exception {
        JsonNode tokens = loginOk("admin.teste", "SenhaAdmin123");
        mockMvc.perform(get("/api/beneficiarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.get("accessToken").asString()))
                .andExpect(status().isOk());
    }

    @Test
    void jwtExpiradoRetorna401() throws Exception {
        JwtService.TokenAcesso expirado = jwtService.gerarAccessToken(
                admin, Instant.now().minus(1, ChronoUnit.HOURS));
        mockMvc.perform(get("/api/beneficiarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + expirado.token()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    void jwtAdulteradoRetorna401() throws Exception {
        JsonNode tokens = loginOk("admin.teste", "SenhaAdmin123");
        String token = tokens.get("accessToken").asString();
        int inicioAssinatura = token.lastIndexOf('.') + 1;
        char original = token.charAt(inicioAssinatura);
        char trocado = original == 'A' ? 'B' : 'A';
        String adulterado = token.substring(0, inicioAssinatura) + trocado
                + token.substring(inicioAssinatura + 1);

        mockMvc.perform(get("/api/beneficiarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adulterado))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void jwtComAssinaturaInvalidaRetorna401() throws Exception {
        JwtService outroEmissor = new JwtService(new JwtProperties(
                "outro-segredo-com-mais-de-32-bytes-para-teste-123456",
                "aluguel-social-test",
                "aluguel-social-test-client",
                Duration.ofMinutes(15),
                Duration.ofDays(7)));
        String tokenOutraAssinatura = outroEmissor.gerarAccessToken(admin).token();

        mockMvc.perform(get("/api/beneficiarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenOutraAssinatura))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshValidoGeraNovosTokens() throws Exception {
        JsonNode tokens = loginOk("admin.teste", "SenhaAdmin123");
        String refreshAntigo = tokens.get("refreshToken").asString();
        String accessAntigo = tokens.get("accessToken").asString();

        MvcResult renovacao = mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refreshAntigo + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andReturn();

        JsonNode novosTokens = objectMapper.readTree(renovacao.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8));
        String novoRefresh = novosTokens.get("refreshToken").asString();
        assertNotEquals(refreshAntigo, novoRefresh);
        assertNotEquals(accessAntigo, novosTokens.get("accessToken").asString());

        mockMvc.perform(get("/api/beneficiarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + novosTokens.get("accessToken").asString()))
                .andExpect(status().isOk());
    }

    @Test
    void refreshRevogadoAposLogoutRetorna401() throws Exception {
        JsonNode tokens = loginOk("admin.teste", "SenhaAdmin123");
        String refresh = tokens.get("refreshToken").asString();

        mockMvc.perform(post("/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void reutilizacaoDeRefreshTokenRevogaFamilia() throws Exception {
        JsonNode tokens = loginOk("admin.teste", "SenhaAdmin123");
        String refresh1 = tokens.get("refreshToken").asString();

        MvcResult renovacao = mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh1 + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        String refresh2 = objectMapper.readTree(renovacao.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8))
                .get("refreshToken").asString();

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh1 + "\"}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh2 + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshExpiradoRetorna401() throws Exception {
        String raw = "refresh-token-expirado-para-teste";
        RefreshToken token = new RefreshToken();
        token.setTokenHash(RefreshTokenService.hash(raw));
        token.setUsuario(admin);
        token.setFamiliaId(UUID.randomUUID());
        token.setCriadoEm(Instant.now().minus(10, ChronoUnit.DAYS));
        token.setExpiraEm(Instant.now().minus(1, ChronoUnit.DAYS));
        token.setRevogado(false);
        refreshTokenRepository.save(token);

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + raw + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutInvalidaRefreshTokenEIdempotente() throws Exception {
        JsonNode tokens = loginOk("admin.teste", "SenhaAdmin123");
        String refresh = tokens.get("refreshToken").asString();

        mockMvc.perform(post("/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void excessoDeTentativasDeLoginRetorna429() throws Exception {
        for (int i = 0; i < 5; i++) {
            MvcResult falha = realizarLogin("viewer.teste", "senha-errada");
            assertEquals(401, falha.getResponse().getStatus());
        }

        MvcResult bloqueado = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"viewer.teste\",\"senha\":\"SenhaViewer123\"}"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists(HttpHeaders.RETRY_AFTER))
                .andExpect(jsonPath("$.code").value(429))
                .andReturn();
        assertTrue(Long.parseLong(bloqueado.getResponse().getHeader(HttpHeaders.RETRY_AFTER)) > 0);
    }
}