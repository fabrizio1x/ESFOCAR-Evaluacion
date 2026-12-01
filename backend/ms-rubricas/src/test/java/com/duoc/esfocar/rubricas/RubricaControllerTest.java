package com.duoc.esfocar.rubricas;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RubricaController.class)
class RubricaControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    RubricaService service;

    private static final String JSON_VALIDO = """
            {"codigo":"RUB-X-01","nombre":"Prueba","materia":"Materia","descripcion":"Texto","version":"2025.1",
             "criterios":[{"descripcion":"Uno","ponderacion":1.0,"orden":1}]}""";

    @Test
    void listarDevuelveRubricas() throws Exception {
        when(service.listarActivas()).thenReturn(List.of(new Rubrica("RUB-X-01", "Prueba", "M", "D", "1")));
        mvc.perform(get("/api/rubricas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("RUB-X-01"));
    }

    @Test
    void crearDevuelve201() throws Exception {
        when(service.crear(any())).thenReturn(new Rubrica("RUB-X-01", "Prueba", "M", "D", "1"));
        mvc.perform(post("/api/rubricas").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated());
    }

    @Test
    void crearSinNombreDevuelve400() throws Exception {
        String json = JSON_VALIDO.replace("\"nombre\":\"Prueba\"", "\"nombre\":\"\"");
        mvc.perform(post("/api/rubricas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reglaIncumplidaDevuelve400() throws Exception {
        when(service.crear(any())).thenThrow(new IllegalArgumentException("Las ponderaciones deben sumar 1.0"));
        mvc.perform(post("/api/rubricas").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Las ponderaciones deben sumar 1.0"));
    }

    @Test
    void obtenerInexistenteDevuelve404() throws Exception {
        when(service.obtener(8L)).thenThrow(new RubricaNoEncontradaException(8L));
        mvc.perform(get("/api/rubricas/8")).andExpect(status().isNotFound());
    }

    @Test
    void eliminarDevuelve204() throws Exception {
        mvc.perform(delete("/api/rubricas/1")).andExpect(status().isNoContent());
    }
}
