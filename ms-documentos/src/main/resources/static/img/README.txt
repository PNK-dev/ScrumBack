Coloca aquí las imágenes usadas por la plantilla PDF.

Esperadas por defecto:
- upeu-logo.png
- sello-institucional.png
- firma-director.png (opcional, referencia en variable "firmaImagen")

Rutas en la plantilla:
- /img/upeu-logo.png
- /img/sello-institucional.png
- /img/firma-director.png (si se usa)

Notas:
- La conversión HTML→PDF con iText7 necesita un baseUri para resolver rutas /img/... 
  Asegúrate de configurar ConverterProperties#setBaseUri apuntando a la carpeta estática del classpath.
- Puedes reemplazar los nombres o formatos, pero recuerda actualizar la plantilla o las variables en tu servicio.
