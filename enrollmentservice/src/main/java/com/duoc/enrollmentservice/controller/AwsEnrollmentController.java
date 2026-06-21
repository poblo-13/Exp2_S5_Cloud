package com.duoc.enrollmentservice.controller;

import com.duoc.enrollmentservice.model.Asset;
import com.duoc.enrollmentservice.service.AwsService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/inscripciones")
public class AwsEnrollmentController {

    private final AwsService awsService;

    // Inyeccion de la capa de servicio de AWS
    public AwsEnrollmentController(AwsService awsService) {
        this.awsService = awsService;
    }

    private final String BUCKET_NAME = "mi-nuevo-bucket-semana2";

    // 1 SUBIR RESUMEN guarda el archivo fisico dentro de la carpeta con el numero del resumen
    @PostMapping("/{numeroResumen}/upload")
    public ResponseEntity<String> uploadResumen(
            @PathVariable String numeroResumen,
            @RequestParam("file") MultipartFile file) {
        try {
            // Se define la jerarquia estricta
            String key = numeroResumen + "/" + file.getOriginalFilename();
            
            awsService.uploadFile(BUCKET_NAME, key, file.getBytes(), file.getContentType());
            return ResponseEntity.ok("Resumen de inscripción guardado exitosamente en la carpeta: " + numeroResumen);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Error al procesar el archivo físico local: " + e.getMessage());
        }
    }

    // 2 DESCARGAR RESUMEN Descarga el archivo respetando la estructura de carpetas de la pauta
    @GetMapping("/{numeroResumen}/download")
    public ResponseEntity<ByteArrayResource> downloadResumen(
            @PathVariable String numeroResumen,
            @RequestParam("filename") String filename) {
        
        String key = numeroResumen + "/" + filename;
        Asset asset = awsService.downloadFile(BUCKET_NAME, key);
        
        ByteArrayResource resource = new ByteArrayResource(asset.getBytes());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + asset.getName() + "\"")
                .contentType(MediaType.parseMediaType(asset.getContentType()))
                .body(resource);
    }

    // 3 MODIFICAR RESUMEN reemplaza o actualiza el archivo en su contenedor virtual
    @PutMapping("/{numeroResumen}/update")
    public ResponseEntity<String> updateResumen(
            @PathVariable String numeroResumen,
            @RequestParam("file") MultipartFile file) {
        try {
            String key = numeroResumen + "/" + file.getOriginalFilename();
            awsService.uploadFile(BUCKET_NAME, key, file.getBytes(), file.getContentType());
            return ResponseEntity.ok("Resumen modificado e inscrito correctamente dentro de la jerarquía: " + numeroResumen);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Error al actualizar: " + e.getMessage());
        }
    }

    // 4 BORRAR RESUMEN elimina el objeto validando su existencia segun la estructura planteada
    @DeleteMapping("/{numeroResumen}/delete")
    public ResponseEntity<String> deleteResumen(
            @PathVariable String numeroResumen,
            @RequestParam("filename") String filename) {
        
        String key = numeroResumen + "/" + filename;
        awsService.deleteFile(BUCKET_NAME, key);
        return ResponseEntity.ok("Archivo " + filename + " eliminado correctamente de la carpeta: " + numeroResumen);
    }

    // endpoint extra para listar todo el contenido del bucket en Postman
    @GetMapping("/list")
    public ResponseEntity<List<String>> listAllFiles() {
        return ResponseEntity.ok(awsService.listFiles(BUCKET_NAME));
    }
}