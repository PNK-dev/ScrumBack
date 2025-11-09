# APIs de Consultas RUC y DNI

Este documento describe las nuevas APIs agregadas para consultas de RUC y DNI.

## Endpoints Disponibles

### 1. Consulta de DNI (RENIEC)

- **URL**: `GET /api/reniec/dni/{dni}`
- **Descripción**: Consulta información de una persona por su DNI
- **Parámetros**:
  - `dni`: Número de DNI de 8 dígitos
- **Ejemplo**: `GET /api/reniec/dni/12345678`

### 2. Consulta de RUC (SUNAT)

- **URL**: `GET /api/sunat/ruc/{ruc}`
- **Descripción**: Consulta información de una empresa por su RUC
- **Parámetros**:
  - `ruc`: Número de RUC de 11 dígitos
- **Ejemplo**: `GET /api/sunat/ruc/20131312955`

### 3. Consulta Automática de Documento

- **URL**: `GET /api/consultas/documento/{documento}`
- **Descripción**: Consulta automática que detecta si es DNI (8 dígitos) o RUC (11 dígitos)
- **Parámetros**:
  - `documento`: Número de documento (8 o 11 dígitos)
- **Ejemplo**:
  - `GET /api/consultas/documento/12345678` (DNI)
  - `GET /api/consultas/documento/20131312955` (RUC)

### 4. Health Check

- **URL**: `GET /api/consultas/health`
- **Descripción**: Verifica el estado del servicio y las APIs externas

## Configuración

Las siguientes propiedades deben estar configuradas en `application.properties`:

```properties
# APIs Externas
sunat.api.token=tu_token_aqui
reniec.api.token=tu_token_aqui
```

## Respuestas

### Respuesta DNI (ReniecResponse)

```json
{
  "dni": "12345678",
  "nombres": "JUAN CARLOS",
  "apellidoPaterno": "PEREZ",
  "apellidoMaterno": "GARCIA",
  "codVerifica": "1"
}
```

### Respuesta RUC (SunatResponse)

```json
{
  "ruc": "20131312955",
  "razonSocial": "EMPRESA EJEMPLO S.A.C.",
  "tipoDocumento": "RUC",
  "nombreComercial": "EMPRESA EJEMPLO",
  "estado": "ACTIVO",
  "condicion": "HABIDO",
  "direccion": "AV. EJEMPLO 123",
  "departamento": "LIMA",
  "provincia": "LIMA",
  "distrito": "MIRAFLORES"
}
```

## Códigos de Respuesta

- **200**: Consulta exitosa
- **400**: Documento inválido (formato incorrecto)
- **404**: Documento no encontrado
- **500**: Error interno del servidor
