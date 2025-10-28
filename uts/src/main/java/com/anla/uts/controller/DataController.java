package com.anla.uts.controller;

import com.anla.uts.model.JsonData;
import com.anla.uts.model.JsonDataDto;
import com.anla.uts.service.DataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class DataController {

    @Autowired
    private DataService dataService;

    @PostMapping(value = "/input", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> handleInput(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("{\"error\": \"File is empty\"}");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".xml")) {
            return ResponseEntity.badRequest().body("{\"error\": \"File must be in XML format\"}");
        }

        try {
            JsonData savedData = dataService.processAndSaveData(file);
            JsonDataDto responseDto = new JsonDataDto(savedData.getId(), savedData.getFileName(), savedData.getCreatedAt());
            return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"Failed to process file: " + e.getMessage() + "}");
        }
    }

    @GetMapping("/data")
    public ResponseEntity<List<JsonDataDto>> getAllData(@RequestParam(required = false) String search) {
        List<JsonData> results;
        if (search != null && !search.isEmpty()) {
            results = dataService.search(search);
        } else {
            results = dataService.findAll();
        }

        List<JsonDataDto> dataList = results.stream()
                .map(jsonData -> new JsonDataDto(jsonData.getId(), jsonData.getFileName(), jsonData.getCreatedAt()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(dataList);
    }

    @GetMapping("/data/{id}")
    public ResponseEntity<String> getDataById(@PathVariable Long id) {
        return dataService.findById(id)
                .map(jsonData -> ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(jsonData.getContent()))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping(value = "/data/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JsonDataDto> updateData(@PathVariable Long id, @RequestBody String newJsonContent) {
        return dataService.updateContent(id, newJsonContent)
                .map(savedData -> {
                    JsonDataDto responseDto = new JsonDataDto(savedData.getId(), savedData.getFileName(), savedData.getCreatedAt());
                    return ResponseEntity.ok(responseDto);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/data/{id}")
    public ResponseEntity<Void> deleteData(@PathVariable Long id) {
        if (dataService.deleteById(id)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/data")
    public ResponseEntity<Void> deleteAllData() {
        dataService.deleteAll();
        return ResponseEntity.noContent().build();
    }
}
