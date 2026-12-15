package com.LUNA.reserva.client;

import com.LUNA.commons.dto.huespedes.HuespedResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "Huespedes")
public interface HuespedClient {

    @GetMapping("/api/huespedes/id-huesped/{id}")
    HuespedResponse obtenerPorIdSinEstado(@PathVariable("id") Long id);
}
