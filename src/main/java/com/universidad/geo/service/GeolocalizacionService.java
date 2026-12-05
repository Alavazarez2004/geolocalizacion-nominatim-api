package com.universidad.geo.service;
import com.universidad.geo.dto.UbicacionResponseDTO;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.List;
@Service
public class GeolocalizacionService {
private final RestClient restClient;
public GeolocalizacionService(RestClient restClient) {
this.restClient = restClient;
}
public List<UbicacionResponseDTO> buscarPorDireccion(String direccion) {
return restClient.get()
.uri(uriBuilder -> uriBuilder
.path("/search")
.queryParam("q", direccion)
.queryParam("format", "json")
.queryParam("limit", 5)
.build())
.retrieve()
.body(new ParameterizedTypeReference<List<UbicacionResponseDTO>>() {});
}

public UbicacionResponseDTO buscarPorCoordenadas(Double latitud, Double longitud) {
return restClient.get()
.uri(uriBuilder -> uriBuilder
.path("/reverse")
.queryParam("lat", latitud)
.queryParam("lon", longitud)
.queryParam("format", "json")
.build())
.retrieve()
.body(UbicacionResponseDTO.class);
}
}