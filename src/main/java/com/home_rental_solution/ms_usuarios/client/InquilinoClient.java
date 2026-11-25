package com.home_rental_solution.ms_usuarios.client;

import com.home_rental_solution.ms_usuarios.dto.PerfilInquilinoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

// Llama a MS-Inquilinos, que se busca por su nombre en Eureka
@FeignClient(name = "ms-inquilinos")
public interface InquilinoClient {

    @PostMapping("/api/v1/inquilinos")
    void crear(@RequestBody PerfilInquilinoDTO perfil);
}
