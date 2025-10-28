package com.anla.uts.service;

import com.anla.uts.model.JsonData;
import com.anla.uts.repository.JsonDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class DataService {

    @Autowired
    private XmlToJsonService xmlToJsonService;

    @Autowired
    private JsonDataRepository jsonDataRepository;

    @Transactional
    public JsonData processAndSaveData(MultipartFile xmlFile) throws IOException {
        String jsonContent = xmlToJsonService.convertXmlToJson(xmlFile);
        String fileName = xmlFile.getOriginalFilename();

        JsonData jsonData = new JsonData(fileName, jsonContent);
        return jsonDataRepository.save(jsonData);
    }

    @Transactional(readOnly = true)
    public List<JsonData> findAll() {
        return jsonDataRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<JsonData> search(String query) {
        return jsonDataRepository.findByFileNameContainingIgnoreCaseOrContentContainingIgnoreCase(query, query);
    }

    @Transactional(readOnly = true)
    public Optional<JsonData> findById(Long id) {
        return jsonDataRepository.findById(id);
    }

    @Transactional
    public Optional<JsonData> updateContent(Long id, String newContent) {
        return jsonDataRepository.findById(id)
                .map(existingData -> {
                    existingData.setContent(newContent);
                    return jsonDataRepository.save(existingData);
                });
    }

    @Transactional
    public boolean deleteById(Long id) {
        if (jsonDataRepository.existsById(id)) {
            jsonDataRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Transactional
    public void deleteAll() {
        jsonDataRepository.deleteAll();
    }
}