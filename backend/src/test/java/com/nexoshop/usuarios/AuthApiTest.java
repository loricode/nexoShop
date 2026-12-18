package com.nexoshop.usuarios;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.nexoshop.TestcontainersConfiguration;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

// Lección 34: RF-16 (iniciar sesión), RF-18 (catálogo sin sesión) y RNF-02 (la contraseña nunca legible)
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ExtendWith(OutputCaptureExtension.class)
class AuthApiTest {

    static final String CONTRASENA = "Cafe-de-Huila-2026";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    JwtEncoder codificador;

    @BeforeEach
    void limpiar() {
        jdbc.update("DELETE FROM usuario");
        jdbc.update("DELETE FROM existencia");
        jdbc.update("DELETE FROM producto");
        jdbc.update("DELETE FROM categoria");
    }

    ResultActions enviar(String ruta, String cuerpo) throws Exception {
        return mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    ResultActions registrar(String usuario, String contrasena) throws Exception {
        return enviar("/api/auth/registro", "{\"usuario\":\"" + usuario + "\",\"contrasena\":\"" + contrasena + "\"}");
    }

    String token(String usuario, String contrasena) throws Exception {
        String cuerpo = enviar("/api/auth/login", "{\"usuario\":\"" + usuario + "\",\"contrasena\":\"" + contrasena + "\"}")
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(cuerpo, "$.token");
    }

    ResultActions crearCategoria(String token) throws Exception {
        var pedido = post("/api/catalogo/categorias").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Panela\"}");
        if (token != null) pedido.header("Authorization", "Bearer " + token);
        return mvc.perform(pedido);
    }

    @Test
    void registrarseResponde201ComoClienteYSinLaContrasena() throws Exception {
        registrar("ana", CONTRASENA)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario").value("ana"))
                .andExpect(jsonPath("$.rol").value("cliente"))
                .andExpect(jsonPath("$.contrasena").doesNotExist())
                .andExpect(jsonPath("$.hashContrasena").doesNotExist());
    }

    // El borrador aceptaba "rol":"administrador" del cliente
    @Test
    void elRolDelCuerpoSeIgnora() throws Exception {
        enviar("/api/auth/registro", "{\"usuario\":\"mallory\",\"contrasena\":\"Soy-la-jefa-2026\",\"rol\":\"administrador\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("cliente"));
        assertThat(jdbc.queryForObject("SELECT rol FROM usuario WHERE usuario = 'mallory'", String.class)).isEqualTo("cliente");
    }

    // RNF-02: buscar la contraseña de prueba en la base y en los registros
    @Test
    void laContrasenaNoQuedaNiEnLaBaseNiEnLosRegistros(CapturedOutput salida) throws Exception {
        registrar("ana", CONTRASENA).andExpect(status().isCreated());
        token("ana", CONTRASENA);
        String hash = jdbc.queryForObject("SELECT hash_contrasena FROM usuario WHERE usuario = 'ana'", String.class);
        assertThat(hash).startsWith("{bcrypt}$2a$10$").doesNotContain(CONTRASENA);
        assertThat(salida.getAll()).doesNotContain(CONTRASENA);
    }

    @Test
    void unaContrasenaCortaResponde400() throws Exception {
        registrar("ana", "corta")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.contrasena").value("debe tener de 12 a 64 caracteres"));
    }

    // 64 caracteres, pero 128 bytes: bcrypt no los admite. Antes de @HastaBytes, esto era un 500
    @Test
    void unaContrasenaDeMasDe72BytesResponde400() throws Exception {
        registrar("pepe", "ñ".repeat(64))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.contrasena").value("es demasiado larga para bcrypt: usa menos tildes o eñes"));
    }

    @Test
    void unUsuarioRepetidoResponde409() throws Exception {
        registrar("ana", CONTRASENA).andExpect(status().isCreated());
        registrar("ana", "Otra-contrasena-larga").andExpect(status().isConflict());
    }

    @Test
    void iniciarSesionDevuelveUnTokenQueVenceEn30Minutos() throws Exception {
        registrar("ana", CONTRASENA);
        String cuerpo = enviar("/api/auth/login", "{\"usuario\":\"ana\",\"contrasena\":\"" + CONTRASENA + "\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.expiraEn").value(1800))
                .andReturn().getResponse().getContentAsString();
        String datos = new String(Base64.getUrlDecoder().decode(JsonPath.<String>read(cuerpo, "$.token").split("\\.")[1]));
        long iat = ((Number) JsonPath.read(datos, "$.iat")).longValue();
        long exp = ((Number) JsonPath.read(datos, "$.exp")).longValue();
        assertThat(exp - iat).isEqualTo(1800);
        assertThat((String) JsonPath.read(datos, "$.rol")).isEqualTo("cliente");
        assertThat((String) JsonPath.read(datos, "$.iss")).isEqualTo("nexoshop");
    }

    // El borrador decía "El usuario no existe" (404) o "Contraseña incorrecta" (401): así se averigua quién tiene cuenta
    @Test
    void usuarioInexistenteYContrasenaMalaRespondenIgual() throws Exception {
        registrar("ana", CONTRASENA);
        String malaContrasena = enviar("/api/auth/login", "{\"usuario\":\"ana\",\"contrasena\":\"otra-cosa-larga\"}")
                .andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString();
        String noExiste = enviar("/api/auth/login", "{\"usuario\":\"nadie\",\"contrasena\":\"otra-cosa-larga\"}")
                .andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString();
        assertThat(noExiste).isEqualTo(malaContrasena).contains("Usuario o contraseña incorrectos");
    }

    @Test
    void sinTokenEs401YConTokenDeClienteEs403() throws Exception {
        registrar("ana", CONTRASENA);
        crearCategoria(null).andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", startsWith("Bearer")))
                .andExpect(jsonPath("$.detail").value("Inicia sesión para continuar"));
        crearCategoria(token("ana", CONTRASENA)).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("No tienes permiso"));
    }

    // RF-18: el catálogo se consulta sin iniciar sesión
    @Test
    void elCatalogoSeConsultaSinSesion() throws Exception {
        mvc.perform(get("/api/catalogo/productos")).andExpect(status().isOk());
        mvc.perform(get("/api/catalogo/productos").param("nombre", "cafe")).andExpect(status().isOk());
        mvc.perform(get("/api/catalogo/categorias")).andExpect(status().isOk());
    }

    @Test
    void unTokenVencidoNoSirve() throws Exception {
        Instant hace2Horas = Instant.now().minusSeconds(7200);
        var datos = JwtClaimsSet.builder().issuer("nexoshop").subject("ana").claim("rol", "cliente")
                .issuedAt(hace2Horas).expiresAt(hace2Horas.plusSeconds(1800)).build();
        String vencido = codificador.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), datos))
                .getTokenValue();
        crearCategoria(vencido).andExpect(status().isUnauthorized());
    }

    // Cambiar el rol dentro del token rompe la firma
    @Test
    void unTokenCambiadoNoSirve() throws Exception {
        registrar("ana", CONTRASENA);
        String[] partes = token("ana", CONTRASENA).split("\\.");
        String datos = new String(Base64.getUrlDecoder().decode(partes[1])).replace("\"cliente\"", "\"administrador\"");
        String cambiado = partes[0] + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(datos.getBytes()) + "." + partes[2];
        crearCategoria(cambiado).andExpect(status().isUnauthorized());
    }

    // Un token firmado con otro secreto (por ejemplo, el que estaba en el borrador) no sirve
    @Test
    void unTokenFirmadoConOtroSecretoNoSirve() throws Exception {
        var otraClave = new SecretKeySpec("nexoshop-clave-secreta-para-firmar-tokens-2026".getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        var falsificador = NimbusJwtEncoder.withSecretKey(otraClave).algorithm(MacAlgorithm.HS256).build();
        var datos = JwtClaimsSet.builder().issuer("nexoshop").subject("cualquiera").claim("rol", "administrador")
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(1800)).build();
        String falso = falsificador.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), datos))
                .getTokenValue();
        crearCategoria(falso).andExpect(status().isUnauthorized());
    }
}
