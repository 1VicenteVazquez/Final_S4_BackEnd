package com.LUNA.commons.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "reservas")
public interface ReservaClient {

    @GetMapping("/api/reservas/huesped/{idHuesped}/vigentes")
    Boolean tieneReservasVigentes(@PathVariable("idHuesped") Long idHuesped);

}
