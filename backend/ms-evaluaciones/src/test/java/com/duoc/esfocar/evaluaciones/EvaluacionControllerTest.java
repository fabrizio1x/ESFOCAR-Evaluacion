package com.duoc.esfocar.evaluaciones;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EvaluacionController.class)
class EvaluacionControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    EvaluacionService service;

    private static final String JSON_VALIDO = """
            {"aspirante":"Ana Rojas","rubricaId":"RUB-PP-01","rubricaTitulo":"Control",
             "nota":5.5,"observaciones":"Buen desempeño general"}""";

    @Test
    void listarDevuelveEvaluaciones() throws Exception {
        when(service.listar(null)).thenReturn(List.of(new Evaluacion("Ana", "R1", "T", 5.0, "obs")));
        mvc.perform(get("/api/evaluaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].aspirante").value("Ana"));
    }

    @Test
    void crearDevuelve201() throws Exception {
        when(service.crear(any())).thenReturn(new Evaluacion("Ana Rojas", "RUB-PP-01", "Control", 5.5, "Buen desempeño"));
        mvc.perform(post("/api/evaluaciones").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated());
    }

    @Test
    void crearConNotaFueraDeRangoDevuelve400() throws Exception {
        String json = JSON_VALIDO.replace("5.5", "9.0");
        mvc.perform(post("/api/evaluaciones").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void obtenerInexistenteDevuelve404() throws Exception {
        when(service.obtener(7L)).thenThrow(new EvaluacionNoEncontradaException(7L));
        mvc.perform(get("/api/evaluaciones/7"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No existe la evaluación con id 7"));
    }

    @Test
    void actualizarDevuelve200() throws Exception {
        when(service.actualizar(any(), any())).thenReturn(new Evaluacion("Ana Rojas", "RUB-PP-01", "Control", 5.5, "Buen"));
        mvc.perform(put("/api/evaluaciones/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isOk());
    }

    @Test
    void eliminarDevuelve204() throws Exception {
        mvc.perform(delete("/api/evaluaciones/1")).andExpect(status().isNoContent());
    }

    @Test
    void eliminarInexistenteDevuelve404() throws Exception {
        doThrow(new EvaluacionNoEncontradaException(3L)).when(service).eliminar(3L);
        mvc.perform(delete("/api/evaluaciones/3")).andExpect(status().isNotFound());
    }
}
