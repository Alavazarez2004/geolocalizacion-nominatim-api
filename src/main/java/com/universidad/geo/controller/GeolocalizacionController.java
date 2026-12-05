package com.universidad.geo.controller;
import com.universidad.geo.dto.UbicacionResponseDTO;
import com.universidad.geo.service.GeolocalizacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/v1/geolocalizacion")
public class GeolocalizacionController {
private final GeolocalizacionService service;
public GeolocalizacionController(GeolocalizacionService service) {
this.service = service;
}
@GetMapping("/buscar")
public ResponseEntity<List<UbicacionResponseDTO>> buscar(@RequestParam String
direccion) {
return ResponseEntity.ok(service.buscarPorDireccion(direccion));
}
@GetMapping("/reversa")
public ResponseEntity<UbicacionResponseDTO> reversa(
@RequestParam Double latitud,
@RequestParam Double longitud) {
return ResponseEntity.ok(service.buscarPorCoordenadas(latitud, longitud));

}
}