package cl.huertohogar;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import cl.huertohogar.dto.UsuarioRequest;
import cl.huertohogar.entity.Rol;
import cl.huertohogar.service.UsuarioService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiSecurityIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UsuarioService usuarioService;

    @Test
    void catalogIsPublicAndSeeded() throws Exception {
        mockMvc.perform(get("/v1/products"))
                .andExpect(status().isOk());
    }

    @Test
    void healthAndOpenApiAreAvailable() throws Exception {
        mockMvc.perform(get("/v1/health"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api-docs"))
                .andExpect(status().isOk());
    }

    @Test
    void registeredClientCanLoginAndReadOwnProfileWithJwt() throws Exception {
        String suffix = UUID.randomUUID().toString();
        String correo = "cliente-" + suffix + "@example.com";
        String registro = objectMapper.writeValueAsString(Map.of(
                "run", "RUN-" + suffix.substring(0, 8),
                "nombre", "Ana",
                "apellido", "Cliente",
                "correo", correo,
                "contrasena", "Clave-segura-123",
                "telefono", "",
                "region", "Región",
                "comuna", "Comuna",
                "direccion", "Calle 1"));
        mockMvc.perform(post("/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro))
                .andExpect(status().isCreated());

        String login = objectMapper.writeValueAsString(Map.of(
                "correo", correo,
                "contrasena", "Clave-segura-123"));
        String token = objectMapper.readTree(mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()).get("accessToken").asText();

        mockMvc.perform(get("/v1/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mockMvc.perform(get("/v1/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        String order = """
                {"lineas":[{"productoId":"FR001","cantidad":2}],
                 "entrega":{"calle":"Calle 1","departamento":"","region":"Región",
                 "comuna":"Comuna","indicaciones":""}}
                """;
        String orderId = objectMapper.readTree(mockMvc.perform(post("/v1/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(order))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).get("id").asText();
        mockMvc.perform(get("/v1/orders/" + orderId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        String insufficientStock = """
                {"lineas":[{"productoId":"FR001","cantidad":9999}],
                 "entrega":{"calle":"Calle 1","region":"Región","comuna":"Comuna"}}
                """;
        mockMvc.perform(post("/v1/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(insufficientStock))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/v1/products/FR001"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .jsonPath("$.stock").value(148));
    }

    @Test
    void administratorCanCreateCategories() throws Exception {
        String correo = "admin-" + UUID.randomUUID() + "@example.com";
        usuarioService.crear(new UsuarioRequest(
                "ADM-" + UUID.randomUUID().toString().substring(0, 8),
                "Administradora", "Prueba", correo, "Clave-segura-123",
                Rol.ADMINISTRADOR, "", "", "", "", ""));
        String login = objectMapper.writeValueAsString(Map.of(
                "correo", correo,
                "contrasena", "Clave-segura-123"));
        String token = objectMapper.readTree(mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()).get("accessToken").asText();
        mockMvc.perform(post("/v1/categories")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"test-category","nombre":"Categoría temporal"}
                                """))
                .andExpect(status().isCreated());

        String correoVendedor = "vendedor-" + UUID.randomUUID() + "@example.com";
        usuarioService.crear(new UsuarioRequest(
                "VEN-" + UUID.randomUUID().toString().substring(0, 8),
                "Vendedor", "Prueba", correoVendedor, "Clave-segura-123",
                Rol.VENDEDOR, "", "", "", "", ""));
        String loginVendedor = objectMapper.writeValueAsString(Map.of(
                "correo", correoVendedor,
                "contrasena", "Clave-segura-123"));
        String tokenVendedor = objectMapper.readTree(mockMvc.perform(post("/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginVendedor))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()).get("accessToken").asText();
        mockMvc.perform(get("/v1/orders").header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isOk());
        mockMvc.perform(post("/v1/categories")
                                .header("Authorization", "Bearer " + tokenVendedor)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"id":"forbidden-category","nombre":"No permitida"}
                                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousCannotReadUserAdministration() throws Exception {
        mockMvc.perform(get("/v1/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "VENDEDOR")
    void vendorCanReadButCannotCreateProducts() throws Exception {
        mockMvc.perform(get("/v1/products"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"TEST-1","nombre":"Test","categoriaId":"frutas-frescas",
                                "precio":100,"unidadVenta":"unidad","stock":1,"unidadStock":"unidad",
                                "activo":true,"proximo":false}
                                """))
                .andExpect(status().isForbidden());
    }
}
