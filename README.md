# API de Geolocalización con Spring Boot y Nominatim

Proyecto correspondiente a la actividad **U2 - Consumo de API de Geolocalización** de la materia **Aplicaciones Web Orientadas a Servicios** (Docente: José Alonso Macías Montoya).  
Implementa un servicio RESTful en **Spring Boot 4.2.0** (Java 17+) que consume la API pública de **Nominatim (OpenStreetMap)** utilizando el cliente HTTP moderno `RestClient` para realizar operaciones de geocodificación directa e inversa.

---

## Parte 1: Arquitectura y Conceptos Aplicados

### 1. Arquitectura en Capas
El proyecto separa responsabilidades en paquetes bien definidos dentro de `com.universidad.geo`:
- **`config` (`NominatimClientConfig`)**: centraliza la creación y configuración del bean `RestClient` con la URL base de Nominatim y los encabezados HTTP requeridos (`User-Agent` y `Accept`).
- **`controller` (`GeolocalizacionController`)**: expone los endpoints HTTP bajo `/api/v1/geolocalizacion`, recibe los parámetros de consulta (`@RequestParam`) y retorna respuestas HTTP estructuradas mediante `ResponseEntity`.
- **`service` (`GeolocalizacionService`)**: encapsula la lógica de consumo de la API externa (`/search` y `/reverse`), construyendo las URIs dinámicamente con `UriBuilder` y deserializando las respuestas.
- **`dto` (`UbicacionResponseDTO`)**: utiliza un `record` inmutable de Java con anotaciones `@JsonProperty` de Jackson para filtrar únicamente los campos relevantes de Nominatim (`place_id`, `display_name`, `lat`, `lon`, `type`, `importance`), desacoplando la estructura interna de la API externa.

### 2. Geocodificación Directa vs. Geocodificación Inversa
- **Geocodificación Directa (`/buscar` -> `/search`)**: convierte una dirección textual o nombre de lugar (ej. *"Palacio de Bellas Artes Mexico"*) en coordenadas geográficas (`lat` y `lon`) junto con metadatos del lugar, limitando la búsqueda a 5 coincidencias (`limit=5`).
- **Geocodificación Inversa (`/reversa` -> `/reverse`)**: recibe un par de coordenadas geográficas (`latitud` y `longitud`) y resuelve la dirección legible y el nodo cartográfico correspondiente en OpenStreetMap.

### 3. Política de Uso de Nominatim (`User-Agent`)
La API pública de Nominatim exige que toda petición incluya un encabezado `User-Agent` único e identificativo de la aplicación cliente (no genérico), además de respetar sus límites de tasa de peticiones para evitar bloqueos (`HTTP 403 Forbidden`).

---

## Parte 2: Estructura del Proyecto

```text
geolocalizacion-nominatim-api/
├── .mvn/wrapper/
├── src/
│   ├── main/
│   │   ├── java/com/universidad/geo/
│   │   │   ├── config/
│   │   │   │   └── NominatimClientConfig.java
│   │   │   ├── controller/
│   │   │   │   └── GeolocalizacionController.java
│   │   │   ├── dto/
│   │   │   │   └── UbicacionResponseDTO.java
│   │   │   ├── service/
│   │   │   │   └── GeolocalizacionService.java
│   │   │   └── GeoApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── mvnw
├── mvnw.cmd
└── pom.xml
```

---

## Parte 3: Errores Detectados en el Código Guía y Mejoras Implementadas

Durante el desarrollo y pruebas de la práctica se identificaron y corrigieron los siguientes problemas del material base:

| Componente | Error / Problema Detectado | Solución Implementada |
| :--- | :--- | :--- |
| **`NominatimClientConfig.java`** | En Spring Boot 4.2.0, inyectar `RestClient.Builder` como parámetro del `@Bean` provoca `UnsatisfiedDependencyException` (*No qualifying bean of type `RestClient$Builder` available*). | Se eliminó la dependencia del parámetro `RestClient.Builder` y se instanció directamente mediante `RestClient.builder()`. |
| **`UbicacionResponseDTO.java`** | La llave de cierre `}()` del `record` aparecía antes de los atributos y el campo `place_id` estaba mal escrito como `placeld` (con `l` minúscula en lugar de `I` mayúscula). | Se colocaron los campos dentro de los paréntesis del `record` y se corrigió el identificador a `placeId` conservando `@JsonProperty("place_id")`. |
| **Identificadores Java** | Nombres de clases, tipos y métodos contenían espacios internos (ej. `Nominatim ClientConfig`, `Response Entity`, `buscar PorDireccion`). | Se normalizaron todos los identificadores siguiendo la convención estándar CamelCase de Java. |
| **`Service` y `Controller`** | Llaves de cierre `}` desbalanceadas dejaban métodos y sentencias `return` fuera del bloque de clase. | Se corrigió la estructura de bloques y llaves para una compilación limpia. |
| **Guía de Pruebas** | En la URL de prueba faltaba el signo `=` en `?direccion` y los JSON de ejemplo contenían comillas y llaves duplicadas. | Se corrigió la URL a `?direccion=Palacio de Bellas Artes Mexico` y se validaron los payloads reales en Postman. |

### Mejoras Adicionales Aplicadas
- **Portabilidad con Maven Wrapper (`mvnw` / `mvnw.cmd`)**: permite compilar y ejecutar el proyecto en cualquier equipo con JDK 17+ sin requerir una instalación global de Maven en el `PATH`.
- **Encabezado `User-Agent` descriptivo**: configurado en `application.properties` con identificación de aplicación y correo de contacto (`GeolocalizacionApp/1.0 (contacto@universidad.edu.mx)`).
- **Inyección por constructor**: aplicada en `GeolocalizacionService` y `GeolocalizacionController` evitando el uso de `@Autowired` sobre atributos.

---

## Parte 4: Configuración y Ejecución Local

### Requisitos
- **Java Development Kit (JDK) 17 o superior** (probado con JDK 17 y JDK 25).
- Acceso a internet para consultar `https://nominatim.openstreetmap.org`.

### Configuración (`src/main/resources/application.properties`)
```properties
spring.application.name=geolocalizacion-api
server.port=8080

nominatim.url=https://nominatim.openstreetmap.org
nominatim.user-agent=GeolocalizacionApp/1.0 (contacto@universidad.edu.mx)
```

### Pasos para ejecutar
```bash
# 1. Clonar el repositorio
git clone https://github.com/Alavazarez2004/geolocalizacion-nominatim-api.git
cd geolocalizacion-nominatim-api

# 2. Ejecutar en Windows (PowerShell / CMD)
.\mvnw.cmd spring-boot:run

# En Linux / macOS
./mvnw spring-boot:run
```
También puedes abrir el proyecto en **VS Code** o **IntelliJ IDEA** y ejecutar directamente la clase `com.universidad.geo.GeoApplication`. La API quedará disponible en `http://localhost:8080`.

---

## Parte 5: Documentación de Endpoints y Pruebas Verificadas

| Método | Endpoint | Parámetros Query | Código Éxito | Descripción |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/geolocalizacion/buscar` | `direccion` (String) | `200 OK` | Geocodificación directa (hasta 5 resultados). |
| `GET` | `/api/v1/geolocalizacion/reversa` | `latitud` (Double), `longitud` (Double) | `200 OK` | Geocodificación inversa a partir de coordenadas. |

### Prueba 1: Geocodificación Directa (`/buscar`)
**Petición:**
```bash
curl -G "http://localhost:8080/api/v1/geolocalizacion/buscar" \
  --data-urlencode "direccion=Palacio de Bellas Artes Mexico"
```

**Respuesta real obtenida (`200 OK`):**
```json
[
  {
    "place_id": 311724493,
    "display_name": "Palacio de Bellas Artes, Avenida Juárez, Centro, Roma, Ciudad de México, Cuauhtémoc, Ciudad de México, 06050, México",
    "lat": "19.4355009",
    "lon": "-99.1412585",
    "type": "theatre",
    "importance": 0.4894896650869414
  }
]
```

### Prueba 2: Geocodificación Inversa (`/reversa`)
**Petición:**
```bash
curl -G "http://localhost:8080/api/v1/geolocalizacion/reversa" \
  --data-urlencode "latitud=19.4352008" \
  --data-urlencode "longitud=-99.1412002"
```

**Respuesta real obtenida (`200 OK`):**
```json
{
  "place_id": 311391993,
  "display_name": "Sala Manuel M. Ponce, Avenida Lázaro Cárdenas, Centro, Ciudad de México, Cuauhtémoc, Ciudad de México, 06000, México",
  "lat": "19.4351447",
  "lon": "-99.1413079",
  "type": "concert_hall",
  "importance": 9.399328603031995E-5
}
```
> *Nota: Al consultar en tiempo real la cartografía viva de OpenStreetMap, esas coordenadas exactas resuelven al nodo de la Sala Manuel M. Ponce, ubicada dentro del mismo complejo cultural del Palacio de Bellas Artes.*
