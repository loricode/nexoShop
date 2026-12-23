package com.nexoshop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

// Lección 35 · RF-17 y RNF-02: la matriz de docs/seguridad/permisos.md se prueba contra la API, combinación por combinación.
// Si cambia un permiso, o aparece una operación que no está en la matriz, esto falla.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PermisosTest {

    static final Path MATRIZ = Path.of("../docs/seguridad/permisos.md");
    static final List<String> QUIENES = List.of("sin sesión", "cliente", "operador", "administrador");
    // | Crear un producto | `POST /api/catalogo/productos` | ❌ | ❌ | ❌ | ✅ |
    static final Pattern FILA = Pattern.compile("^\\|[^|]+\\| `([A-Z]+) (/[^`]+)` \\| (.+) \\|$");

    record Permiso(HttpMethod verbo, String ruta, String quien, boolean puede) {
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    JwtEncoder codificador;

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    RequestMappingHandlerMapping rutas;

    static List<Permiso> matriz() throws Exception {
        var permisos = new ArrayList<Permiso>();
        for (String linea : Files.readAllLines(MATRIZ)) {
            var fila = FILA.matcher(linea);
            if (!fila.matches()) continue;
            String[] celdas = fila.group(3).split(" \\| ");
            assertThat(celdas).as(linea).hasSize(QUIENES.size()).containsAnyOf("✅", "❌");
            for (int i = 0; i < celdas.length; i++)
                permisos.add(new Permiso(HttpMethod.valueOf(fila.group(1)), fila.group(2), QUIENES.get(i), celdas[i].equals("✅")));
        }
        return permisos;
    }

    @TestFactory
    Stream<DynamicTest> cadaCombinacionRespondeLoQueDiceLaMatriz() throws Exception {
        var matriz = matriz();
        assertThat(matriz).isNotEmpty();
        return matriz.stream().map(p -> DynamicTest.dynamicTest(
                p.verbo() + " " + p.ruta() + " · " + p.quien() + (p.puede() ? " puede" : " no puede"), () -> comprobar(p)));
    }

    void comprobar(Permiso p) throws Exception {
        // Un id que no existe: si el guardia deja pasar, la respuesta es 404 y no se daña nada
        var pedido = request(p.verbo(), p.ruta().replace("{id}", "999999"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Prueba de permisos\",\"rol\":\"cliente\",\"productos\":[]}");
        if (!p.quien().equals("sin sesión")) pedido.header("Authorization", "Bearer " + token(p.quien()));
        int codigo = mvc.perform(pedido).andReturn().getResponse().getStatus();
        if (p.puede()) assertThat(codigo).isNotIn(401, 403).isLessThan(500);
        else assertThat(codigo).isEqualTo(p.quien().equals("sin sesión") ? 401 : 403);
    }

    // Lección 37: el guardia revisa el rol antes de leer el cuerpo. Antes, un cuerpo inválido respondía 400 a quien no tenía permiso
    @Test
    void unCuerpoInvalidoNoAdelantaAlGuardia() throws Exception {
        for (String[] caso : new String[][] {{"POST", "/api/catalogo/productos", "cliente"}, {"POST", "/api/pedidos", "operador"}}) {
            var pedido = request(HttpMethod.valueOf(caso[0]), caso[1]).contentType(MediaType.APPLICATION_JSON).content("{}")
                    .header("Authorization", "Bearer " + token(caso[2]));
            assertThat(mvc.perform(pedido).andReturn().getResponse().getStatus()).as(caso[1] + " · " + caso[2]).isEqualTo(403);
        }
    }

    // Una puerta nueva sin guardia: cualquier operación de NexoShop debe estar en la matriz, y al revés
    @Test
    void cadaOperacionDeLaApiEstaEnLaMatriz() throws Exception {
        var enLaApi = new TreeSet<String>();
        rutas.getHandlerMethods().forEach((ruta, metodo) -> {
            if (!metodo.getBeanType().getPackageName().startsWith("com.nexoshop")) return;
            for (var verbo : ruta.getMethodsCondition().getMethods())
                ruta.getPatternValues().forEach(patron -> enLaApi.add(verbo + " " + patron));
        });
        var enLaMatriz = new TreeSet<String>();
        matriz().forEach(p -> enLaMatriz.add(p.verbo() + " " + p.ruta()));
        assertThat(enLaApi).as("operaciones de la API y de docs/seguridad/permisos.md").isEqualTo(enLaMatriz);
    }

    String token(String rol) {
        var datos = JwtClaimsSet.builder().issuer("nexoshop").subject("prueba").claim("rol", rol)
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(60)).build();
        return codificador.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), datos)).getTokenValue();
    }
}
