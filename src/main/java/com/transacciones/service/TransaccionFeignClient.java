package com.transacciones.service;

import com.transacciones.dto.TransaccionRequestDTO;
import com.transacciones.dto.TransaccionResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "transaccion-api", url = "${feign.transaccion.url:http://localhost:8081}")
public interface TransaccionFeignClient {
    
    @PostMapping("/transacciones/guardar")
    TransaccionResponseDTO guardarTransaccion(@RequestBody TransaccionRequestDTO request);
}
