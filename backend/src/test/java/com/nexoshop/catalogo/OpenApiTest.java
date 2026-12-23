package com.nexoshop.catalogo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import com.nexoshop.TestcontainersConfiguration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

// Lección 33: la carta (OpenAPI) se compara con lo que la API hace. Si alguien cambia un código, esto falla.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OpenApiTest {

    static final String PRODUCTOS = "$.paths['/api/catalogo/productos']";
    static final String UNO = "$.paths['/api/catalogo/productos/{id}']";

    @Autowired
    MockMvc mvc;

    @Test
    void laCartaDiceLosCodigosQueLaApiResponde() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("API de NexoShop"))
                .andExpect(jsonPath(PRODUCTOS + ".post.responses['201']").exists())
                .andExpect(jsonPath(PRODUCTOS + ".post.responses['200']").doesNotExist())
                .andExpect(jsonPath(PRODUCTOS + ".post.responses['400']").exists())
                .andExpect(jsonPath(UNO + ".get.responses['404']").exists())
                .andExpect(jsonPath(UNO + ".delete.responses['204']").exists())
                .andExpect(jsonPath(UNO + ".delete.responses['409']").exists())
                .andExpect(jsonPath(UNO + ".delete.responses['401']").exists())
                .andExpect(jsonPath(UNO + ".delete.responses['403']").exists())
                .andExpect(jsonPath(UNO + ".delete.security[0].bearer").exists())
                .andExpect(jsonPath(UNO + ".get.responses['403']").doesNotExist());
    }

    // Cada operación dice qué responde cuando sale bien. Agregar un @ApiResponse de error borraba el 200.
    @Test
    void cadaOperacionTieneSuRespuestaExitosa() throws Exception {
        String carta = mvc.perform(get("/v3/api-docs")).andReturn().getResponse().getContentAsString();
        List<Map<String, Object>> operaciones = JsonPath.read(carta, "$.paths.*.*");
        assertThat(operaciones).hasSize(18).allSatisfy(op -> assertThat(((Map<?, ?>) op.get("responses")).keySet())
                .as(String.valueOf(op.get("summary")))
                .anySatisfy(codigo -> assertThat(codigo.toString()).startsWith("2")));
    }

    // Las mismas reglas de Bean Validation aparecen en el esquema
    @Test
    void laCartaMuestraLasValidaciones() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(jsonPath("$.components.schemas.ProductoSolicitud.required[0]").value("nombre"))
                .andExpect(jsonPath("$.components.schemas.ProductoSolicitud.properties.nombre.maxLength").value(200))
                .andExpect(jsonPath("$.components.schemas.ProductoSolicitud.properties.precio.minimum").value(0));
    }

    // Listar no exige ?nombre= y las páginas son page, size y sort (no un objeto "pagina")
    @Test
    void listarSeDocumentaSinExigirLaBusqueda() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(jsonPath(PRODUCTOS + ".get.parameters[?(@.name == 'nombre')].required").value(false))
                .andExpect(jsonPath(PRODUCTOS + ".get.parameters[?(@.name == 'size')]").exists())
                .andExpect(jsonPath(PRODUCTOS + ".get.parameters[?(@.name == 'pagina')]").doesNotExist());
    }
}
