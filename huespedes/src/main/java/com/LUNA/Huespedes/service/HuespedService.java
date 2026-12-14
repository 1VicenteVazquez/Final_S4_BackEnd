package com.LUNA.Huespedes.service;

import com.LUNA.commons.dto.huespedes.HuespedRequest;
import com.LUNA.commons.dto.huespedes.HuespedResponse;
import com.LUNA.commons.service.CrudService;

public interface HuespedService extends CrudService<HuespedRequest, HuespedResponse> {

    HuespedResponse obtenerHuespedPorIdSinEstado(Long id);

}