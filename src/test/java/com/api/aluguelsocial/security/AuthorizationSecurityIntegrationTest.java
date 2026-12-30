package com.api.aluguelsocial.security;

import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.models.entities.Usuario;
import com.api.aluguelsocial.models.enums.Role;
import com.api.aluguelsocial.repositories.BeneficiarioRepository;
import com.api.aluguelsocial.repositories.RefreshTokenRepository;
import com.api.aluguelsocial.repositories.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthorizationSecurityIntegrationTest {

    private static final String CPF_TESTE = "529.982.247-25";
    private static final String CORPO_BENEFICIARIO = """
            {
              "nomeCompleto": "Teste Seguranca",
              "cpf": "529.982.247-25",
              "contato": "82999990000",
              "endereco": {"logradouro": "Rua Teste", "numero": "10", "bairro": "CENTRO"},
              "dadosBancarios": {"banco": "Banco Teste", "agencia": "1234", "numeroConta": "123456-7"},
              "valorAutorizado": 200
            }
            """;
    private static final String CORPO_ATUALIZACAO = """
            {
              "nomeCompleto": "Teste Seguranca Atualizado",
              "cpf": "529.982.247-25",
              "contato": "82999991111",
              "endereco": {"logradouro": "Rua Teste 2", "numero": "20", "bairro": "ZONA_RURAL"},
              "dadosBancarios": {"banco": "Banco Teste", "agencia": "1234", "numeroConta": "123456-7"},
              "status": "ATIVO",
              "valorAutorizado": 250
            }
            """;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    @Autowired
    private BeneficiarioRepository beneficiarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private LoginRateLimiter loginRateLimiter;

    private Usuario admin;
    private Usuario visualizador;
    private String tokenAdmin;
    private String tokenVisualizador;
    private Long beneficiarioExistenteId;

    @BeforeEach
    void setUp() throws Exception {
        refreshTokenRepository.deleteAll();
        usuarioRepository.deleteAll();
        loginRateLimiter.limpar();

        admin = criarUsuario("admin.teste", "SenhaAdmin123", Role.ADMIN);
        visualizador = criarUsuario("viewer.teste", "SenhaViewer123", Role.VISUALIZADOR);
        tokenAdmin = login("admin.teste", "SenhaAdmin123");
        tokenVisualizador = login("viewer.teste", "SenhaViewer123");
        beneficiarioExistenteId = beneficiarioRepository.findAll().get(0).getId();
    }

    @AfterEach
    void tearDown() {
        beneficiarioRepository.findAll().stream()
                .filter(beneficiario -> CPF_TESTE.equals(beneficiario.getCpf()))
                .forEach(beneficiario -> beneficiarioRepository.deleteById(beneficiario.getId()));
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

    private String login(String login, String senha) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"" + login + "\",\"senha\":\"" + senha + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("accessToken").asString();
    }

    private Long criarBeneficiarioComoAdmin() throws Exception {
        mockMvc.perform(post("/api/beneficiarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_BENEFICIARIO))
                .andExpect(status().isCreated());

        Beneficiario criado = beneficiarioRepository.findAll().stream()
                .filter(beneficiario -> CPF_TESTE.equals(beneficiario.getCpf()))
                .findFirst()
                .orElseThrow();
        return criado.getId();
    }

    @Test
    void adminPodeExecutarTodasAsOperacoes() throws Exception {
        mockMvc.perform(get("/api/beneficiarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin))
                .andExpect(status().isOk());

        Long id = criarBeneficiarioComoAdmin();

        mockMvc.perform(put("/api/beneficiarios/" + id)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_ATUALIZACAO))
                .andExpect(status().isNoContent());

        mockMvc.perform(patch("/api/beneficiarios/" + id)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"INATIVO\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/beneficiarios/" + id)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());
    }

    @Test
    void visualizadorPodeExecutarGet() throws Exception {
        mockMvc.perform(get("/api/beneficiarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/estatistica/dashboard")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador))
                .andExpect(status().isOk());
        mockMvc.perform(get("/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("VISUALIZADOR"));
    }

    @Test
    void visualizadorNaoPodePost() throws Exception {
        mockMvc.perform(post("/api/beneficiarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_BENEFICIARIO))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.message").value("Acesso negado."));

        assertTrue(beneficiarioRepository.findAll().stream()
                .noneMatch(beneficiario -> CPF_TESTE.equals(beneficiario.getCpf())));
    }

    @Test
    void visualizadorNaoPodePut() throws Exception {
        mockMvc.perform(put("/api/beneficiarios/" + beneficiarioExistenteId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_ATUALIZACAO))
                .andExpect(status().isForbidden());
    }

    @Test
    void visualizadorNaoPodePatch() throws Exception {
        mockMvc.perform(patch("/api/beneficiarios/" + beneficiarioExistenteId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"INATIVO\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void visualizadorNaoPodeDelete() throws Exception {
        mockMvc.perform(delete("/api/beneficiarios/" + beneficiarioExistenteId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador))
                .andExpect(status().isForbidden());

        assertTrue(beneficiarioRepository.existsById(beneficiarioExistenteId));
    }

    @Test
    void requisicaoSemAutenticacaoRetorna401() throws Exception {
        mockMvc.perform(get("/api/beneficiarios"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("Autenticação necessária."));

        mockMvc.perform(post("/api/beneficiarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_BENEFICIARIO))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void visualizadorNaoAcessaEndpointsAdministrativos() throws Exception {
        mockMvc.perform(get("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/usuarios/" + admin.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"invasor\",\"senha\":\"SenhaForte123\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/usuarios/" + admin.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ativo\":false}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/usuarios/" + admin.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador))
                .andExpect(status().isForbidden());
    }

    @Test
    void visualizadorNaoPodeAlterarRoleNemElevarPrivilegios() throws Exception {
        mockMvc.perform(put("/api/usuarios/" + visualizador.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());

        Usuario recarregado = usuarioRepository.findById(visualizador.getId()).orElseThrow();
        assertEquals(Role.VISUALIZADOR, recarregado.getRole());
    }

    @Test
    void adminGerenciaUsuarios() throws Exception {
        MvcResult criacao = mockMvc.perform(post("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"novo.usuario\",\"senha\":\"SenhaForte123\",\"role\":\"VISUALIZADOR\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.login").value("novo.usuario"))
                .andExpect(jsonPath("$.role").value("VISUALIZADOR"))
                .andExpect(jsonPath("$.senhaHash").doesNotExist())
                .andReturn();

        String corpo = criacao.getResponse().getContentAsString();
        assertFalse(corpo.contains("SenhaForte123"));
        assertFalse(corpo.contains("senhaHash"));

        JsonNode usuarioCriado = objectMapper.readTree(corpo);
        long idCriado = usuarioCriado.get("id").asLong();

        mockMvc.perform(get("/api/usuarios/" + idCriado)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("novo.usuario"));

        mockMvc.perform(get("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        mockMvc.perform(put("/api/usuarios/" + idCriado)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isNoContent());

        assertEquals(Role.ADMIN, usuarioRepository.findById(idCriado).orElseThrow().getRole());

        mockMvc.perform(delete("/api/usuarios/" + idCriado)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());

        assertFalse(usuarioRepository.existsById(idCriado));
    }

    @Test
    void adminNaoPodeSeAutodemoverOuExcluir() throws Exception {
        mockMvc.perform(put("/api/usuarios/" + admin.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"VISUALIZADOR\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/api/usuarios/" + admin.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin))
                .andExpect(status().isBadRequest());

        Usuario recarregado = usuarioRepository.findById(admin.getId()).orElseThrow();
        assertEquals(Role.ADMIN, recarregado.getRole());
        assertTrue(recarregado.isAtivo());
    }

    @Test
    void metodosAlternativosSaoNegadosAoVisualizador() throws Exception {
        mockMvc.perform(head("/api/beneficiarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador))
                .andExpect(status().isForbidden());
    }

    @Test
    void corsPermiteOrigemAutorizadaNoPreflight() throws Exception {
        mockMvc.perform(options("/api/beneficiarios")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, org.hamcrest.Matchers.containsString("GET")))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, org.hamcrest.Matchers.containsString("Authorization")))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));
    }

    @Test
    void corsBloqueiaOrigemNaoAutorizada() throws Exception {
        mockMvc.perform(options("/api/beneficiarios")
                        .header(HttpHeaders.ORIGIN, "http://origem.nao.autorizada.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    @Test
    void preflightPermiteMetodosConfigurados() throws Exception {
        mockMvc.perform(options("/api/beneficiarios")
                        .header(HttpHeaders.ORIGIN, "https://frontend.exemplo.test")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Content-Type,Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "https://frontend.exemplo.test"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, org.hamcrest.Matchers.containsString("POST")));
    }

    @Test
    void corsEmRequisicaoRealAutorizadaRetornaCabecalho() throws Exception {
        mockMvc.perform(get("/api/beneficiarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador)
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"));
    }

    @Test
    void rotaAutenticadaInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/api/rota-inexistente")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    void rotasPublicasDaSpaNaoExigemAutenticacao() throws Exception {
        MvcResult result = mockMvc.perform(get("/pagina-publica")).andReturn();
        assertNotEquals(401, result.getResponse().getStatus());
    }

    @Test
    void cabecalhosDeSegurancaSaoAplicados() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/beneficiarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVisualizador))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
                .andExpect(header().string("Content-Security-Policy", org.hamcrest.Matchers.containsString("default-src 'self'")))
                .andReturn();

        String cacheControl = result.getResponse().getHeader(HttpHeaders.CACHE_CONTROL);
        assertNotNull(cacheControl);
        assertTrue(cacheControl.contains("no-store"));
    }
}