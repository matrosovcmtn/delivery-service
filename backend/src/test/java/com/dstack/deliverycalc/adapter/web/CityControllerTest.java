package com.dstack.deliverycalc.adapter.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dstack.deliverycalc.application.port.in.ListCitiesUseCase;
import com.dstack.deliverycalc.domain.model.City;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = CityController.class,
        properties = "app.cors.allowed-origins=http://localhost:5173")
class CityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ListCitiesUseCase listCities;

    @Test
    void listsActiveCitiesAsContractJson() throws Exception {
        when(listCities.activeCities()).thenReturn(List.of(
                new City(1, "Белград", 44.7866, 20.4489, true),
                new City(2, "Нови-Сад", 45.2671, 19.8335, true)));

        mockMvc.perform(get("/api/v1/cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Белград"))
                .andExpect(jsonPath("$[0].latitude").value(44.7866))
                .andExpect(jsonPath("$[0].active").doesNotExist())
                .andExpect(jsonPath("$[0].districts").doesNotExist());
    }
}
